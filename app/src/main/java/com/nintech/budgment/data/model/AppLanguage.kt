package com.nintech.budgment.data.model

import java.util.Locale

/** Idioma de la app: el del teléfono o uno fijado por el usuario. */
enum class AppLanguage {
    SYSTEM,
    ENGLISH,
    SPANISH;

    /** Español mantiene el formato de México; inglés usa el de EE. UU. */
    fun resolve(systemLocale: Locale): Locale = when (this) {
        SYSTEM -> systemLocale
        ENGLISH -> Locale.US
        SPANISH -> Locale.forLanguageTag("es-MX")
    }

    companion object {
        /** Un valor guardado por una versión anterior se interpreta como «igual que el teléfono». */
        fun fromStored(value: String?): AppLanguage = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}
