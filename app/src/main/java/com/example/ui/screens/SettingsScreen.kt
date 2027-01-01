package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.data.remote.AppUpdateDownloadState
import com.example.data.remote.AppUpdateUiState
import com.example.model.CountryRegion
import com.example.model.VoiceLanguageSettings
import com.example.ui.components.SettingsPanelContent
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.components.VexoraTopBar
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraViolet

@Composable
fun SettingsScreen(
    userEmail: String?,
    userPhotoUrl: String?,
    keepScreenOn: Boolean,
    christmasModeEnabled: Boolean = false,
    snowfallEnabled: Boolean = true,
    selectedCountry: CountryRegion,
    voiceSettings: VoiceLanguageSettings,
    appUpdateState: AppUpdateUiState,
    appUpdateDownloadState: AppUpdateDownloadState = AppUpdateDownloadState.Idle,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onCountryClick: () -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleChristmasMode: (Boolean) -> Unit = {},
    onToggleSnowfall: (Boolean) -> Unit = {},
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit = {},
    onSaveDownloadedApkToUri: (String, Uri) -> Unit = { _, _ -> },
    onSyncCatalog: () -> Unit,
    onSelectCountry: (CountryRegion) -> Unit,
    onOpenVoiceChanger: () -> Unit,
    onOpenAdminUpdatePrompt: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("settings_screen")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraCyan,
            secondaryGlow = VexoraViolet
        )
        Column(modifier = Modifier.fillMaxSize()) {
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
                christmasModeEnabled = christmasModeEnabled,
                snowfallEnabled = snowfallEnabled,
                selectedCountry = selectedCountry,
                voiceSettings = voiceSettings,
                appUpdateState = appUpdateState,
                appUpdateDownloadState = appUpdateDownloadState,
                onToggleKeepScreenOn = onToggleKeepScreenOn,
                onToggleChristmasMode = onToggleChristmasMode,
                onToggleSnowfall = onToggleSnowfall,
                onCheckForUpdates = onCheckForUpdates,
                onDownloadUpdate = onDownloadUpdate,
                onSaveDownloadedApkToUri = onSaveDownloadedApkToUri,
                onSyncCatalog = onSyncCatalog,
                onSelectCountry = onSelectCountry,
                onOpenVoiceChanger = onOpenVoiceChanger,
                onOpenAdminUpdatePrompt = onOpenAdminUpdatePrompt,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("settings_screen_list")
            )
        }
    }
}
