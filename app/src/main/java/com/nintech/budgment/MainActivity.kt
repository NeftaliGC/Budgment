package com.nintech.budgment

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import com.nintech.budgment.data.model.AppLanguage
import com.nintech.budgment.data.model.ThemeMode
import com.nintech.budgment.data.session.LanguageController
import com.nintech.budgment.data.session.UiPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.nintech.budgment.security.AppLockManager
import com.nintech.budgment.ui.BudgmentRoot
import com.nintech.budgment.ui.theme.BudgmentTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

// FragmentActivity (y no solo ComponentActivity): el diálogo de huella o rostro lo necesita.
@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject lateinit var appLock: AppLockManager
    @Inject lateinit var uiPreferences: UiPreferences
    @Inject lateinit var languageController: LanguageController

    /** Último idioma aplicado, para no volver a recrear la actividad al volver a primer plano. */
    private var appliedLanguage: AppLanguage? = null

    override fun attachBaseContext(newBase: Context) {
        // Los textos de Compose se resuelven con este contexto, no con Locale.getDefault().
        super.attachBaseContext(LanguageController.localizedContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        hideFromRecentsWhenLocked()
        // Se lee antes del primer cuadro para que la app no parpadee con el tema o el idioma del teléfono.
        val initialTheme = runBlocking { uiPreferences.themeMode.first() }
        val initialLanguage = runBlocking { uiPreferences.language.first() }
        appliedLanguage = initialLanguage
        languageController.apply(initialLanguage)
        observeLanguageChanges()
        setContent {
            val themeMode by uiPreferences.themeMode.collectAsState(initial = initialTheme)
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            BudgmentTheme(darkTheme = darkTheme) {
                BudgmentRoot()
            }
        }
    }

    /** Recrea la actividad para que Compose vuelva a resolver los textos con el nuevo idioma. */
    private fun observeLanguageChanges() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                uiPreferences.language.collect { language ->
                    if (language == appliedLanguage) return@collect
                    appliedLanguage = language
                    languageController.apply(language)
                    // En 13+ el sistema también puede recrearla; hacerlo aquí lo garantiza.
                    recreate()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        appLock.onAppForeground()
    }

    override fun onStop() {
        super.onStop()
        // Girar la pantalla también detiene la actividad: eso no cuenta como salir de la app.
        if (!isChangingConfigurations) appLock.onAppBackground()
    }

    /**
     * Con el bloqueo activo, la vista de apps recientes no muestra saldos (Android 13+). No usa
     * FLAG_SECURE para no impedir las capturas de pantalla.
     */
    private fun hideFromRecentsWhenLocked() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                appLock.config.filterNotNull().map { it.enabled }.distinctUntilChanged().collect { enabled ->
                    setRecentsScreenshotEnabled(!enabled)
                }
            }
        }
    }
}
