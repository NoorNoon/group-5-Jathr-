package com.example.jather.data

import com.example.jather.data.local.UserDetailsEntity

/** Demo Mode only: the person's name and her profile details, saved once in Room when Demo Mode starts. */
fun demoProfileName(isSpecialist: Boolean): String =
    if (isSpecialist) DemoData.SPECIALIST_NAME else DemoData.currentClientName

fun demoProfileDetails(isSpecialist: Boolean, uid: String): UserDetailsEntity =
    if (isSpecialist) {
        UserDetailsEntity(
            uid = uid,
            phone = "0559876543",
            gender = "أنثى",
            specialization = "تغذية علاجية",
            qualification = "بكالوريوس علوم التغذية",
            certificates = "شهادة هيئة التخصصات الصحية",
            yearsOfExperience = "5",
            workplace = "مستشفى الملك فيصل"
        )
    } else {
        UserDetailsEntity(
            uid = uid,
            phone = "0512345678",
            gender = "أنثى",
            birthDate = "1997/04/12",
            heightCm = "162",
            weightKg = "70.2",
            goal = DemoData.client(DemoData.CURRENT_CLIENT_ID)?.goal.orEmpty(),
            chronicConditions = "ضغط الدم",
            allergies = "الفول السوداني"
        )
    }
