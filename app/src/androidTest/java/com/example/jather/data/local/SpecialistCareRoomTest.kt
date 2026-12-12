package com.example.jather.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SpecialistCareRoomTest {
    @Test
    fun migrationAndCareRecordsKeepClientAndReviewerIds() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val testDb = "specialist-care-migration-test.db"
        context.deleteDatabase(testDb)
        try {
            // Recreate the v9 table layout, then let Room validate the migration on reopen.
            val oldDb = Room.databaseBuilder(context, JathrDatabase::class.java, testDb).build()
            try {
                val db = oldDb
                val accounts = db.userAccountDao()
                accounts.insertUser(client("client-one"))
                accounts.insertUser(client("client-two"))
                accounts.insertClientProfile(ClientProfileEntity("client-one", ageYears = 30))
                db.appointmentDao().insertAppointment(appointment("client-one", "specialist-one"))
                db.appointmentDao().insertAppointment(appointment("client-one", "specialist-two"))
                db.appointmentDao().insertAppointment(appointment("client-two", "specialist-two"))
                db.openHelper.writableDatabase.apply {
                    execSQL("DROP TABLE medical_file_review")
                    execSQL("DROP TABLE medical_file")
                    execSQL("DROP TABLE specialist_client_note")
                    version = 9
                }
            } finally {
                oldDb.close()
            }

            val db = Room.databaseBuilder(context, JathrDatabase::class.java, testDb)
                .addMigrations(JathrDatabase.MIGRATION_9_10)
                .build()
            try {
                val dao = db.specialistCareDao()
                assertEquals(listOf("client-one"), dao.observeClients("specialist-one").first().map { it.id })
                assertEquals(30, dao.getClient("specialist-one", "client-one")?.age)
                assertNull(dao.getClient("specialist-one", "client-two"))

                dao.addNote(SpecialistClientNote(
                    specialistId = "specialist-one", clientId = "client-one", note = "ملاحظة"
                ))
                assertEquals("ملاحظة", dao.observeNotes("specialist-one", "client-one").first().single().note)
                assertEquals(emptyList<SpecialistClientNote>(), dao.observeNotes("specialist-two", "client-one").first())

                dao.addFile(MedicalFile("file-one", "client-one", "lab.pdf", "نتائج التحليل",
                    "content://test/lab", "application/pdf"))
                dao.addFile(MedicalFile("file-two", "client-two", "other.pdf", "التقارير",
                    "content://test/other", "application/pdf"))
                assertNull(dao.observeFile("specialist-one", "file-two").first())
                assertEquals("client-one", dao.observeFile("specialist-one", "file-one").first()?.clientId)

                dao.saveReview(MedicalFileReview("file-one", "specialist-one", "يحتاج متابعة", "أولى"))
                dao.saveReview(MedicalFileReview("file-one", "specialist-two", "تمت المراجعة", "مستقلة"))
                dao.saveReview(MedicalFileReview("file-one", "specialist-one", "تمت المراجعة", "محدثة"))
                assertEquals("محدثة", dao.observeReview("file-one", "specialist-one").first()?.note)
                assertEquals("مستقلة", dao.observeReview("file-one", "specialist-two").first()?.note)

                dao.deleteFile("file-one", "client-two")
                assertEquals("file-one", dao.observeFiles("client-one").first().single().id)
                dao.deleteFile("file-one", "client-one")
                assertNull(dao.observeReview("file-one", "specialist-one").first())
                assertNull(dao.observeReview("file-one", "specialist-two").first())
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(testDb)
        }
        Unit
    }

    private fun client(id: String) = UserAccountEntity(
        userId = id, email = "$id@example.test", fullName = id, phone = "",
        role = "CLIENT", passwordHash = "test", passwordSalt = "test"
    )

    private fun appointment(clientId: String, specialistId: String) = AppointmentEntity(
        id = "$clientId-$specialistId", referenceNumber = "test", clientId = clientId,
        specialistId = specialistId, specialistName = specialistId, sessionType = "test",
        appointmentDate = "2026-12-12", appointmentTime = "10:00", notes = "",
        price = 150.0, vat = 22.5, totalPrice = 172.5, paymentStatus = "PAID"
    )
}
