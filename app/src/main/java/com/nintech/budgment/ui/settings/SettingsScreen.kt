package com.nintech.budgment.ui.settings

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nintech.budgment.R
import com.nintech.budgment.data.model.AppLanguage
import com.nintech.budgment.data.model.SupportedCurrency
import com.nintech.budgment.data.model.ThemeMode
import com.nintech.budgment.data.session.AppLockConfig
import com.nintech.budgment.ui.lock.PinSetupMode
import com.nintech.budgment.ui.common.SurfaceSystemBars
import com.nintech.budgment.ui.theme.BudgmentTheme

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onPinSetupClick: (PinSetupMode) -> Unit,
    onTermsClick: () -> Unit,
    viewModel: SettingsViewModel? = if (LocalInspectionMode.current) null else hiltViewModel()
) {
    if (viewModel != null) {
        val state by viewModel.state.collectAsState()
        val lockConfig by viewModel.lockConfig.collectAsState()
        val themeMode by viewModel.themeMode.collectAsState()
        val language by viewModel.language.collectAsState()
        SettingsScreenContent(
            state = state,
            onDefaultCurrencyChange = viewModel::onDefaultCurrencyChange,
            onBackClick = onBackClick,
            security = {
                lockConfig?.let { config ->
                    SecuritySection(
                        config = config,
                        onPinSetupClick = onPinSetupClick,
                        onBiometricChange = viewModel::setBiometricEnabled,
                        onTimeoutChange = viewModel::setLockTimeout
                    )
                }
            },
            appearance = { AppearanceSection(themeMode, viewModel::setThemeMode) },
            language = { LanguageSection(language, viewModel::setLanguage) },
            photos = { PhotosSection() },
            backup = { BackupSection() },
            export = { ExportSection() },
            account = { AccountSection() },
            about = { AboutSection(onTermsClick = onTermsClick) }
        )
    } else {
        SettingsScreenContent(
            state = SettingsUiState(isLoading = false),
            onDefaultCurrencyChange = {},
            onBackClick = onBackClick,
            security = {
                SecuritySection(AppLockConfig(), onPinSetupClick, onBiometricChange = {}, onTimeoutChange = {})
            },
            photos = { PhotosSectionContent(PhotosSettingsState(), onRetentionSelected = {}) },
            backup = { BackupSectionContent(busy = false, onCreateClick = {}, onRestoreClick = {}) },
            appearance = { AppearanceSection(ThemeMode.SYSTEM, onThemeModeChange = {}) },
            language = { LanguageSection(AppLanguage.SYSTEM, onLanguageChange = {}) },
            export = { ExportSectionContent(busy = false, onExportClick = {}) },
            account = { AccountSectionContent(onChangePasswordClick = {}, onDeleteUserClick = {}) },
            about = { AboutSection(onTermsClick = {}) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    state: SettingsUiState,
    onDefaultCurrencyChange: (String) -> Unit,
    onBackClick: () -> Unit,
    security: @Composable () -> Unit = {},
    photos: @Composable () -> Unit = {},
    appearance: @Composable () -> Unit = {},
    language: @Composable () -> Unit = {},
    export: @Composable () -> Unit = {},
    account: @Composable () -> Unit = {},
    backup: @Composable () -> Unit = {},
    about: @Composable () -> Unit = {}
) {
    SurfaceSystemBars()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.header_menu_settings)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp)
        ) {
            Column(Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = stringResource(R.string.settings_default_currency_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.settings_default_currency_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))

            if (!state.isLoading) {
                Column(Modifier.selectableGroup()) {
                    SupportedCurrency.ALL.forEach { currency ->
                        val selected = currency.code == state.defaultCurrency
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = { onDefaultCurrencyChange(currency.code) }
                                )
                                .padding(horizontal = 24.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // onClick = null: la fila completa es el control, no solo el círculo.
                            RadioButton(selected = selected, onClick = null)
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = currency.code,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currency.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.settings_currency_budgets_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.settings_currency_rate_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            HorizontalDivider(Modifier.padding(vertical = 24.dp))
            appearance()

            HorizontalDivider(Modifier.padding(vertical = 24.dp))
            language()

            HorizontalDivider(Modifier.padding(vertical = 24.dp))
            security()

            HorizontalDivider(Modifier.padding(vertical = 24.dp))
            photos()

            HorizontalDivider(Modifier.padding(vertical = 24.dp))
            backup()

            HorizontalDivider(Modifier.padding(vertical = 24.dp))
            export()

            HorizontalDivider(Modifier.padding(vertical = 24.dp))
            account()

            HorizontalDivider(Modifier.padding(vertical = 24.dp))
            about()
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenPreview() {
    BudgmentTheme {
        SettingsScreenContent(
            state = SettingsUiState(defaultCurrency = "MXN", isLoading = false),
            onDefaultCurrencyChange = {},
            onBackClick = {},
            security = {
                SecuritySection(AppLockConfig(enabled = true, pinLength = 4), {}, {}, {})
            },
            photos = { PhotosSectionContent(PhotosSettingsState(), onRetentionSelected = {}) },
            backup = { BackupSectionContent(busy = false, onCreateClick = {}, onRestoreClick = {}) },
            appearance = { AppearanceSection(ThemeMode.SYSTEM, onThemeModeChange = {}) },
            language = { LanguageSection(AppLanguage.SYSTEM, onLanguageChange = {}) },
            export = { ExportSectionContent(busy = false, onExportClick = {}) },
            account = { AccountSectionContent(onChangePasswordClick = {}, onDeleteUserClick = {}) },
            about = { AboutSection(onTermsClick = {}) }
        )
    }
}
