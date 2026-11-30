package com.nintech.budgment.data.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class AppLanguageTest {

    @Test
    fun `un idioma guardado se recupera por su nombre`() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored("SYSTEM"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromStored("ENGLISH"))
        assertEquals(AppLanguage.SPANISH, AppLanguage.fromStored("SPANISH"))
    }

    @Test
    fun `un valor ausente o desconocido sigue al telefono`() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored("FRENCH"))
    }

    @Test
    fun `seguir al telefono conserva su idioma`() {
        val system = Locale.forLanguageTag("fr-CA")
        assertEquals(system, AppLanguage.SYSTEM.resolve(system))
    }

    @Test
    fun `ingles y espanol ignoran el idioma del telefono`() {
        val system = Locale.forLanguageTag("fr-CA")
        assertEquals(Locale.US, AppLanguage.ENGLISH.resolve(system))
        assertEquals(Locale.forLanguageTag("es-MX"), AppLanguage.SPANISH.resolve(system))
    }
}
