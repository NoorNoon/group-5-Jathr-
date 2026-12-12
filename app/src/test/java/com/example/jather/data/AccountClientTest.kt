package com.example.jather.data

import com.example.jather.data.model.Client
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountClientTest {

    private val demoClients = listOf(
        Client(1, "لارا الشمراني"),
        Client(2, "نورة القحطاني")
    )

    @Test
    fun accountId_isStableAndOutsideDemoIds() {
        val id = accountClientId("4f6c2a10-user")
        assertEquals(id, accountClientId("4f6c2a10-user"))
        assertTrue(id >= 1000)
    }

    @Test
    fun accountWithDemoName_usesTheDemoClient() {
        assertEquals(1, clientForAccount("abc", "لارا الشمراني", demoClients).id)
    }

    @Test
    fun newAccount_getsItsOwnClient() {
        val client = clientForAccount("abc", "ريم الدوسري", demoClients)
        assertEquals(accountClientId("abc"), client.id)
        assertEquals("ريم الدوسري", client.name)
    }

    @Test
    fun merge_addsNewAccountsWithoutDuplicates() {
        val merged = mergeClients(
            demoClients,
            listOf("abc" to "لارا الشمراني", "xyz" to "ريم الدوسري")
        )
        assertEquals(3, merged.size)
        assertEquals(listOf(1, 2, accountClientId("xyz")), merged.map { it.id })
    }
}
