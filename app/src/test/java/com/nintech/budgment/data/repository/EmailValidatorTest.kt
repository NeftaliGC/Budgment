package com.nintech.budgment.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailValidatorTest {

    @Test
    fun `acepta correos habituales`() {
        listOf(
            "ana@gmail.com",
            "ana.lopez@empresa.com.mx",
            "ana+budgment@outlook.com",
            "a_b-c@sub.dominio.org",
            "x1@d1.io"
        ).forEach { assertTrue(it, EmailValidator.isValid(it)) }
    }

    @Test
    fun `rechaza lo que no es un correo`() {
        listOf(
            "",
            "ana",
            "ana@",
            "@gmail.com",
            "ana@gmail",
            "ana@gmail.",
            "ana@.com",
            "ana@@gmail.com",
            "ana gomez@gmail.com",
            "ana.@gmail.com",
            ".ana@gmail.com",
            "ana..lopez@gmail.com",
            "ana@-gmail.com",
            "ana@gmail.c",
            "ana@gmail.c0m"
        ).forEach { assertFalse(it, EmailValidator.isValid(it)) }
    }

    @Test
    fun `rechaza correos demasiado largos`() {
        val local = "a".repeat(64)
        val domain = (1..4).joinToString(".") { "b".repeat(60) } + ".com"
        assertFalse(EmailValidator.isValid("$local@$domain"))
    }

    @Test
    fun `normaliza espacios y mayúsculas`() {
        assertEquals("ana@gmail.com", EmailValidator.normalize("  Ana@Gmail.COM "))
    }
}
