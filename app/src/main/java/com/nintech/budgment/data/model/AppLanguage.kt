package com.nintech.budgment.data.model

import androidx.annotation.StringRes
import com.nintech.budgment.R
import java.util.Locale

/** Idioma de la app: el del teléfono o uno fijado por el usuario. */
enum class AppLanguage(@StringRes val labelRes: Int) {
    SYSTEM(R.string.settings_language_system),
    ENGLISH(R.string.settings_language_english),
    SPANISH(R.string.settings_language_spanish),
    GERMAN(R.string.settings_language_german),
    FRENCH(R.string.settings_language_french);

    /** Español mantiene el formato de México; inglés usa el de EE. UU. */
    fun resolve(systemLocale: Locale): Locale = when (this) {
        SYSTEM -> systemLocale
        ENGLISH -> Locale.US
        SPANISH -> Locale.forLanguageTag("es-MX")
        GERMAN -> Locale.GERMANY
        FRENCH -> Locale.FRANCE
    }

    companion object {
        /** Un valor guardado por una versión anterior se interpreta como «igual que el teléfono». */
        fun fromStored(value: String?): AppLanguage = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}
