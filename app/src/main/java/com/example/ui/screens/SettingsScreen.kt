package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.data.remote.AppUpdateUiState
import com.example.model.CountryRegion
import com.example.model.VoiceLanguageSettings
import com.example.ui.components.SettingsPanelContent
import com.example.ui.components.VexoraTopBar
import com.example.ui.theme.ObsidianBg

@Composable
fun SettingsScreen(
    userEmail: String?,
    userPhotoUrl: String?,
    keepScreenOn: Boolean,
    selectedCountry: CountryRegion,
    voiceSettings: VoiceLanguageSettings,
    appUpdateState: AppUpdateUiState,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onCountryClick: () -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onCheckForUpdates: () -> Unit,
    onSyncCatalog: () -> Unit,
    onSelectCountry: (CountryRegion) -> Unit,
    onOpenVoiceChanger: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("settings_screen")
    ) {
        VexoraTopBar(
            onSearchClick = onSearchClick,
            onAccountClick = onAccountClick,
            userEmail = userEmail,
            userPhotoUrl = userPhotoUrl,
            selectedCountry = selectedCountry,
            onCountryClick = onCountryClick,
            onSettingsClick = null
        )

        SettingsPanelContent(
            keepScreenOn = keepScreenOn,
            selectedCountry = selectedCountry,
            voiceSettings = voiceSettings,
            appUpdateState = appUpdateState,
            onToggleKeepScreenOn = onToggleKeepScreenOn,
            onCheckForUpdates = onCheckForUpdates,
            onSyncCatalog = onSyncCatalog,
            onSelectCountry = onSelectCountry,
            onOpenVoiceChanger = onOpenVoiceChanger,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("settings_screen_list")
        )
    }
}
