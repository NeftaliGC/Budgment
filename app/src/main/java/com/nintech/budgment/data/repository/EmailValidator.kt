package com.nintech.budgment.data.repository

/**
 * Validación de correo para el registro. No intenta cubrir todo el RFC 5322: acepta lo que la
 * gente escribe en la práctica (`nombre.apellido+etiqueta@dominio.com.mx`) y rechaza lo que
 * claramente no es un correo.
 *
 * No se usa `android.util.Patterns.EMAIL_ADDRESS` para poder probarlo en tests de JVM.
 */
object EmailValidator {

    private val EMAIL = Regex(
        "^[A-Za-z0-9!#\$%&'*+/=?^_`{|}~-]+(\\.[A-Za-z0-9!#\$%&'*+/=?^_`{|}~-]+)*" + // parte local
            "@" +
            "([A-Za-z0-9]([A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+" + // subdominios
            "[A-Za-z]{2,63}$" // dominio de primer nivel
    )

    private const val MAX_LENGTH = 254

    fun isValid(email: String): Boolean = email.length <= MAX_LENGTH && EMAIL.matches(email)

    /** Quita espacios y pasa a minúsculas, para guardar y comparar siempre igual. */
    fun normalize(email: String): String = email.trim().lowercase()
}
