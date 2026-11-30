package com.nintech.budgment.data.session

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import com.nintech.budgment.data.model.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Aplica el idioma elegido en la app a los recursos y al formato de fechas y montos.
 *
 * En Android 13+ se usa el idioma por app del sistema, con lo que también cambian las cadenas
 * de notificaciones y del trabajo en segundo plano. En versiones anteriores se actualiza la
 * configuración de recursos del proceso y MainActivity recrea la actividad al cambiar el idioma.
 */
@Singleton
class LanguageController @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val uiPreferences: UiPreferences
) {

    suspend fun setLanguage(language: AppLanguage) {
        uiPreferences.setLanguage(language)
        apply(language)
    }

    /** Llamar antes de inflar la interfaz para que no aparezca primero el idioma del teléfono. */
    fun apply(language: AppLanguage) {
        currentLanguage = language
        val locale = language.resolve(systemLocaleOf(context))
        Locale.setDefault(locale)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            LocaleList.setDefault(LocaleList(locale))
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val locales = if (language == AppLanguage.SYSTEM) {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(locale.toLanguageTag())
            }
            context.getSystemService(LocaleManager::class.java).applicationLocales = locales
        } else {
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(configurationFor(context, locale), context.resources.displayMetrics)
        }
    }

    companion object {
        /** Se consulta desde attachBaseContext, antes de que Hilt haya inyectado el controlador. */
        @Volatile
        private var currentLanguage: AppLanguage = AppLanguage.SYSTEM

        fun current(): AppLanguage = currentLanguage

        /**
         * Contexto con el idioma elegido ya en su configuración. Es lo que hace que
         * `stringResource` use los textos correctos desde el primer cuadro.
         */
        fun localizedContext(context: Context): Context = localizedContext(context, currentLanguage)

        fun localizedContext(context: Context, language: AppLanguage): Context {
            val locale = language.resolve(systemLocaleOf(context))
            return context.createConfigurationContext(configurationFor(context, locale))
        }

        /** Se lee del sistema, no de los recursos de la app: en 13+ estos ya pueden tener otro idioma. */
        private fun systemLocaleOf(context: Context): Locale =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.getSystemService(LocaleManager::class.java).systemLocales.get(0)
            } else {
                Resources.getSystem().configuration.locales.get(0)
            } ?: Locale.getDefault()

        private fun configurationFor(context: Context, locale: Locale): Configuration {
            val configuration = Configuration(context.resources.configuration)
            configuration.setLocale(locale)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                configuration.setLocales(LocaleList(locale))
            }
            return configuration
        }
    }
}
