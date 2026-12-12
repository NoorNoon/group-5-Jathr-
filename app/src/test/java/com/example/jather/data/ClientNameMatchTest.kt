package com.example.jather.data

import com.example.jather.data.model.Client
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ClientNameMatchTest {

    private val clients = listOf(
        Client(1, "لارا الشمراني"),
        Client(2, "نورة القحطاني"),
        Client(3, "هند الشهري"),
        Client(4, "سارة العنزي")
    )

    @Test
    fun fullName_findsClient() {
        assertEquals(1, findClientByName("لارا الشمراني", clients)?.id)
    }

    @Test
    fun extraSpacesAndLetterForms_stillMatch() {
        assertEquals(2, findClientByName("  نوره   القحطاني ", clients)?.id)
    }

    @Test
    fun firstNameOnly_findsTheOnlyClientWithThatName() {
        assertEquals(3, findClientByName("هند", clients)?.id)
    }

    @Test
    fun unknownOrEmptyName_findsNothing() {
        assertNull(findClientByName("ريم", clients))
        assertNull(findClientByName("", clients))
        assertNull(findClientByName(null, clients))
    }
}
