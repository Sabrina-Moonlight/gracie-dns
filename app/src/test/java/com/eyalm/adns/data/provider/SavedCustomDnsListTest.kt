package com.eyalm.adns.data.provider

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavedCustomDnsListTest {
    @Test
    fun `add keeps order and ignores duplicates`() {
        val list = SavedCustomDnsList().add("a.example").add("b.example").add("a.example")

        assertEquals(listOf("a.example", "b.example"), list.hostnames)
    }

    @Test
    fun `add stores a trimmed name and a blank name keeps the old one`() {
        val named = SavedCustomDnsList().add("a.example", "  Phone  ")
        val blank = named.add("a.example", "   ")
        val renamed = blank.add("a.example", "Tablet")

        assertEquals("Phone", named.names["a.example"])
        assertEquals("Phone", blank.names["a.example"])
        assertEquals("Tablet", renamed.names["a.example"])
        assertEquals(listOf("a.example"), renamed.hostnames)
    }

    @Test
    fun `remove deletes the host and its name`() {
        val list = SavedCustomDnsList().add("a.example", "Phone").add("b.example").remove("a.example")

        assertEquals(listOf("b.example"), list.hostnames)
        assertNull(list.names["a.example"])
    }

    @Test
    fun `remove of an unknown host changes nothing`() {
        val list = SavedCustomDnsList().add("a.example", "Phone")

        assertEquals(list, list.remove("missing.example"))
    }

    @Test
    fun `entries pair each host with its name`() {
        val list = SavedCustomDnsList().add("a.example", "Phone").add("b.example")

        assertEquals(
            listOf(SavedCustomDns("a.example", "Phone"), SavedCustomDns("b.example", null)),
            list.entries(),
        )
    }
}
