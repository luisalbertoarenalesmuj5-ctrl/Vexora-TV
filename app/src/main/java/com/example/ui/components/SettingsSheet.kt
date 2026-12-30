package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.remote.AppUpdateDownloadState
import com.example.data.remote.AppUpdateUiState
import java.util.Locale
import com.example.model.ContinentRegion
import com.example.model.CountryRegion
import com.example.model.VoiceLanguageSettings
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceBright
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet
import com.example.util.DeviceFormFactor
import com.example.util.rememberDeviceAnalysisReport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    keepScreenOn: Boolean,
    christmasModeEnabled: Boolean = false,
    snowfallEnabled: Boolean = true,
    selectedCountry: CountryRegion,
    voiceSettings: VoiceLanguageSettings,
    appUpdateState: AppUpdateUiState,
    appUpdateDownloadState: AppUpdateDownloadState = AppUpdateDownloadState.Idle,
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
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurfaceElevated
    ) {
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
            onSelectCountry = { country ->
                onSelectCountry(country)
                onDismiss()
            },
            onOpenVoiceChanger = onOpenVoiceChanger,
            onOpenAdminUpdatePrompt = onOpenAdminUpdatePrompt,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("settings_sheet")
        )
    }
}

@Composable
fun SettingsPanelContent(
    keepScreenOn: Boolean,
    christmasModeEnabled: Boolean = false,
    snowfallEnabled: Boolean = true,
    selectedCountry: CountryRegion,
    voiceSettings: VoiceLanguageSettings,
    appUpdateState: AppUpdateUiState,
    appUpdateDownloadState: AppUpdateDownloadState = AppUpdateDownloadState.Idle,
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
    var selectedContinent by remember(selectedCountry) {
        mutableStateOf(
            if (selectedCountry == CountryRegion.ALL) ContinentRegion.ALL else selectedCountry.continent
        )
    }

    val visibleCountries = remember(selectedContinent) {
        if (selectedContinent == ContinentRegion.ALL) {
            CountryRegion.entries
        } else {
            listOf(CountryRegion.ALL) + CountryRegion.entries.filter {
                it.continent == selectedContinent
            }
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = VexoraCyan
                )
                Column {
                    Text(
                        text = "Configuración",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Analizador TV/PC/Móvil, actualizaciones, pantalla, regiones y voz",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        // 1. Modo Navideño Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface,
                border = BorderStroke(
                    1.dp,
                    if (christmasModeEnabled) VexoraCyan.copy(alpha = 0.7f) else DividerSubtle
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_christmas_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (christmasModeEnabled) {
                        ChristmasLightsGarlandStrip()
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AcUnit,
                            contentDescription = null,
                            tint = if (christmasModeEnabled) VexoraCyan else TextSecondary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (christmasModeEnabled) "Modo Navideño" else "Estética PRO ULTRA / Navidad",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (christmasModeEnabled) {
                                    "Activo • Estética invernal en oro, pino y luces festivas"
                                } else {
                                    "Modo Profesional PRO ULTRA activo • Toca para activar estética navideña"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = christmasModeEnabled,
                            onCheckedChange = onToggleChristmasMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = VexoraCyan
                            ),
                            modifier = Modifier.testTag("settings_christmas_mode_switch")
                        )
                    }

                    if (christmasModeEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = VexoraAmber
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Nieve animada en pantalla",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Copos sutiles al navegar (se oculta en el reproductor)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = snowfallEnabled,
                                onCheckedChange = onToggleSnowfall,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = VexoraAmber
                                ),
                                modifier = Modifier.testTag("settings_snowfall_switch")
                            )
                        }
                    }
                }
            }
        }

        // 2. In-app Update Verification & Direct Download Card (no external browser redirect)
        item {
            AppUpdateSectionCard(
                updateState = appUpdateState,
                downloadState = appUpdateDownloadState,
                onCheckForUpdates = onCheckForUpdates,
                onDownloadUpdate = onDownloadUpdate,
                onSaveDownloadedApkToUri = onSaveDownloadedApkToUri,
                onSyncCatalog = onSyncCatalog,
                onOpenAdminUpdatePrompt = onOpenAdminUpdatePrompt
            )
        }

        // 3. Analizador Inteligente de Dispositivo (Teléfono / Computadora / Televisor)
        item {
            DeviceAnalyzerSettingsCard()
        }

        // 4. Official Community Showcase (TikTok + WhatsApp)
        item {
            OfficialCommunityShowcaseCard()
        }

            // 1. Keep screen on toggle
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(
                        1.dp,
                        if (keepScreenOn) VexoraCyan.copy(alpha = 0.6f) else DividerSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BrightnessHigh,
                            contentDescription = null,
                            tint = if (keepScreenOn) VexoraCyan else TextSecondary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mantener pantalla encendida",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Evita que el teléfono se apague o suspenda mientras ves TV o películas",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = keepScreenOn,
                            onCheckedChange = onToggleKeepScreenOn,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = VexoraCyan
                            ),
                            modifier = Modifier.testTag("settings_keep_screen_switch")
                        )
                    }
                }
            }

            // 2. Voice changer quick access inside Settings
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = null,
                                tint = VexoraViolet
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Cambiador de Voz e Idioma",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                val activePreset = voiceSettings.activeVoicePreset()
                                Text(
                                    text = "Idioma preferido: ${voiceSettings.selectedLanguage.labelEs} • Voz: ${activePreset.labelEs}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        Button(
                            onClick = onOpenVoiceChanger,
                            colors = ButtonDefaults.buttonColors(containerColor = VexoraViolet),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("settings_open_voice_changer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Abrir Cambiador de Voz", color = TextPrimary)
                        }
                    }
                }
            }

            // 3. Continents & All Countries
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = VexoraCyan
                        )
                        Text(
                            text = "Continentes y Países",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ContinentRegion.entries) { continent ->
                            val active = continent == selectedContinent
                            FilterChip(
                                selected = active,
                                onClick = { selectedContinent = continent },
                                label = { Text(continent.labelEs) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VexoraCyan,
                                    selectedLabelColor = ObsidianBg,
                                    containerColor = ObsidianSurface,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = active,
                                    borderColor = DividerSubtle,
                                    selectedBorderColor = VexoraCyan
                                ),
                                modifier = Modifier.testTag("settings_continent_${continent.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            items(visibleCountries, key = { "set_${it.code}" }) { country ->
                val isSelected = country == selectedCountry
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) VexoraCyan.copy(alpha = 0.14f) else ObsidianSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) VexoraCyan else DividerSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onSelectCountry(country)
                        }
                        .testTag("settings_country_${country.code}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) VexoraCyan.copy(alpha = 0.22f) else VexoraViolet.copy(alpha = 0.18f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = country.badge,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) VexoraCyan else TextPrimary
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = country.labelEs,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) VexoraCyan else TextPrimary
                            )
                            Text(
                                text = "${country.continent.labelEs} • ${country.languageLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Activo",
                                tint = VexoraCyan
                            )
                        }
                    }
                }
            }
        }
}

@Composable
private fun DeviceAnalyzerSettingsCard() {
    var refreshTick by remember { mutableIntStateOf(0) }
    val report = rememberDeviceAnalysisReport(refreshTick = refreshTick)
    val accent = when (report.formFactor) {
        DeviceFormFactor.TV -> VexoraAmber
        DeviceFormFactor.COMPUTER -> VexoraViolet
        DeviceFormFactor.PHONE -> VexoraCyan
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_device_analyzer_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.09f), Color.Transparent)
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        DeviceFormFactorIcon(
                            formFactor = report.formFactor,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Analizador de Dispositivo",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "${report.formFactor.labelEs} • ${report.deviceModelLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = report.formFactor.badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = "PANTALLA",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = report.resolutionSummary,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = "ENTRADA",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = report.formFactor.inputModeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = report.formFactor.optimizationSummaryEs,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            OutlinedButton(
                onClick = { refreshTick++ },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("settings_reanalyze_device_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (refreshTick == 0) {
                        "Re-analizar teléfono / compu / televisor"
                    } else {
                        "Análisis actualizado ✓ (${report.formFactor.labelEs})"
                    },
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AppUpdateSectionCard(
    updateState: AppUpdateUiState,
    downloadState: AppUpdateDownloadState = AppUpdateDownloadState.Idle,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit = {},
    onSaveDownloadedApkToUri: (String, Uri) -> Unit = { _, _ -> },
    onSyncCatalog: () -> Unit,
    onOpenAdminUpdatePrompt: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isAdmin = LocalIsAdminUser.current
    var copiedSha by remember(updateState) { mutableStateOf(false) }
    val saveApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { uri ->
        val localPath = (downloadState as? AppUpdateDownloadState.Downloaded)?.localFilePath
        if (uri != null && !localPath.isNullOrBlank()) {
            onSaveDownloadedApkToUri(localPath, uri)
        }
    }

    val targetAccent = when (updateState) {
        is AppUpdateUiState.Checking -> VexoraCyan
        is AppUpdateUiState.UpToDate -> VexoraCyan
        is AppUpdateUiState.UpdateAvailable -> VexoraAmber
        is AppUpdateUiState.Error -> VexoraLiveRed
        AppUpdateUiState.Idle -> VexoraCyan
    }
    val animatedAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(durationMillis = 280),
        label = "update_card_accent"
    )

    val statusIcon = when (updateState) {
        is AppUpdateUiState.UpToDate -> Icons.Filled.Verified
        is AppUpdateUiState.UpdateAvailable -> Icons.Filled.NewReleases
        is AppUpdateUiState.Error -> Icons.Filled.ErrorOutline
        is AppUpdateUiState.Checking -> Icons.Filled.CloudDone
        else -> Icons.Filled.SystemUpdate
    }

    val statusBadgeText = when (updateState) {
        AppUpdateUiState.Idle -> "OFICIAL"
        AppUpdateUiState.Checking -> "VERIFICANDO"
        is AppUpdateUiState.UpToDate -> "AL DÍA ✓"
        is AppUpdateUiState.UpdateAvailable -> if (updateState.info.isDirectStudioRelease) "STUDIO PRO" else "NUEVA VERSIÓN"
        is AppUpdateUiState.Error -> "SIN CONEXIÓN"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    animatedAccent.copy(alpha = if (updateState is AppUpdateUiState.Idle) 0.48f else 0.85f),
                    VexoraViolet.copy(alpha = 0.55f),
                    animatedAccent.copy(alpha = 0.72f)
                )
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_update_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            animatedAccent.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row with glowing icon tile + live GitHub sync status badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = animatedAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, animatedAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = animatedAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ACTUALIZAR VEXORA TV",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Servidor oficial Studio & GitHub • Verificación SHA-256",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = animatedAccent.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, animatedAccent.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = statusBadgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = animatedAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Dual telemetry pills: Installed vs GitHub Release
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "INSTALADA",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} (Comp. ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val remoteSummary = when (updateState) {
                    is AppUpdateUiState.UpToDate ->
                        "v${updateState.info.remoteVersionName} • ${updateState.info.remoteTag}"
                    is AppUpdateUiState.UpdateAvailable ->
                        "v${updateState.info.remoteVersionName} • ${updateState.info.releaseSizeLabel}"
                    is AppUpdateUiState.Checking -> "Consultando tag…"
                    is AppUpdateUiState.Error -> "Sin respuesta"
                    AppUpdateUiState.Idle -> "Canal oficial listo"
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(1.dp, animatedAccent.copy(alpha = 0.28f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (updateState is AppUpdateUiState.UpdateAvailable && updateState.info.isDirectStudioRelease) {
                                "VEXORA STUDIO"
                            } else {
                                "SERVIDOR / GITHUB"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = remoteSummary,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = animatedAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = updateState,
                label = "app_update_state_transition"
            ) { state ->
                when (state) {
                    AppUpdateUiState.Idle -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianSurfaceElevated.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, DividerSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = VexoraCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Comprueba al instante el último lanzamiento de GitHub y verifica la integridad SHA-256 sin salir de Vexora TV.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    AppUpdateUiState.Checking -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(999.dp)),
                                color = VexoraCyan,
                                trackColor = ObsidianSurfaceElevated
                            )
                            Text(
                                text = "Conectando con GitHub Releases y validando huella SHA-256…",
                                style = MaterialTheme.typography.bodySmall,
                                color = VexoraCyan
                            )
                        }
                    }

                    is AppUpdateUiState.UpToDate -> {
                        val info = state.info
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexoraCyan.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.42f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "Aplicación actualizada • Enlace GitHub verificado",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = VexoraCyan
                                )
                                Text(
                                    text = "Lanzamiento: ${info.releaseTitle} (${info.publishedAtLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Novedades: ${info.changelog}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                val integrityLabel = when {
                                    info.integrityMatched ->
                                        "Firma SHA-256 idéntica al lanzamiento oficial ✓ (${info.localSha256Short})"
                                    info.localIsNewerThanRemote || info.localVersionCode > info.remoteVersionCode ->
                                        "Tu versión v${info.localVersionName} (Comp. ${info.localVersionCode}) es más reciente que ${info.remoteTag}"
                                    info.checksumVerifiedInRepo ->
                                        "Checksum del repositorio validado • Huella local ${info.localSha256Short}"
                                    else ->
                                        "Comprobado a las ${info.checkedAtLabel} • Compilación actual vigente (${info.localSha256Short})"
                                }
                                Text(
                                    text = integrityLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraCyan
                                )

                                val hasApkLink = info.apkDownloadUrl.isNotBlank() ||
                                    info.fallbackApkDownloadUrl.isNotBlank() ||
                                    info.rawRepoApkDownloadUrl.isNotBlank()
                                if (hasApkLink) {
                                    when (downloadState) {
                                        is AppUpdateDownloadState.Downloading -> {
                                            if (downloadState.progressFraction != null) {
                                                LinearProgressIndicator(
                                                    progress = { downloadState.progressFraction },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(999.dp)),
                                                    color = VexoraCyan,
                                                    trackColor = ObsidianSurfaceElevated
                                                )
                                            } else {
                                                LinearProgressIndicator(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(999.dp)),
                                                    color = VexoraCyan,
                                                    trackColor = ObsidianSurfaceElevated
                                                )
                                            }
                                            val pct = downloadState.progressFraction?.let { " ${(it * 100).toInt()}%" }.orEmpty()
                                            Text(
                                                text = "Descargando APK v${downloadState.versionName}$pct…",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VexoraCyan
                                            )
                                        }
                                        is AppUpdateDownloadState.Downloaded -> {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = onDownloadUpdate,
                                                    colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("settings_reinstall_apk_button")
                                                ) {
                                                    Text(
                                                        text = "Instalar APK",
                                                        color = ObsidianBg,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { saveApkLauncher.launch(downloadState.fileName) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.6f)),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("settings_save_current_apk_button")
                                                ) {
                                                    Text(
                                                        text = "Guardar .apk",
                                                        color = VexoraCyan,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                        is AppUpdateDownloadState.Error -> {
                                            Text(
                                                text = downloadState.message,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VexoraLiveRed
                                            )
                                            OutlinedButton(
                                                onClick = onDownloadUpdate,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.7f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("settings_download_current_apk_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Download,
                                                    contentDescription = null,
                                                    tint = VexoraAmber,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Reintentar descarga APK v${info.remoteVersionName}",
                                                    color = VexoraAmber,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        AppUpdateDownloadState.Idle -> {
                                            OutlinedButton(
                                                onClick = onDownloadUpdate,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.55f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("settings_download_current_apk_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Download,
                                                    contentDescription = null,
                                                    tint = VexoraCyan,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Descargar APK oficial (v${info.remoteVersionName})",
                                                    color = VexoraCyan,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is AppUpdateUiState.UpdateAvailable -> {
                        val info = state.info
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexoraAmber.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.50f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = "Nueva compilación en GitHub: ${info.releaseTitle}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = VexoraAmber
                                )
                                Text(
                                    text = "Versión v${info.remoteVersionName} (Comp. ${info.remoteVersionCode}) • ${info.releaseSizeLabel} • ${info.publishedAtLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Cambios: ${info.changelog}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "SHA-256 GitHub: ${info.remoteSha256Short} • Local: ${info.localSha256Short}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )

                                when (downloadState) {
                                    is AppUpdateDownloadState.Downloading -> {
                                        val downloadedMb = String.format(
                                            Locale.US,
                                            "%.1f MB",
                                            downloadState.downloadedBytes / (1024.0 * 1024.0)
                                        )
                                        val totalMb = if (downloadState.totalBytes > 0L) {
                                            " / " + String.format(
                                                Locale.US,
                                                "%.1f MB",
                                                downloadState.totalBytes / (1024.0 * 1024.0)
                                            )
                                        } else {
                                            ""
                                        }
                                        val pctText = downloadState.progressFraction?.let {
                                            " (${(it * 100).toInt()}%)"
                                        }.orEmpty()
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("settings_download_progress_box")
                                        ) {
                                            if (downloadState.progressFraction != null) {
                                                LinearProgressIndicator(
                                                    progress = { downloadState.progressFraction },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(999.dp)),
                                                    color = VexoraCyan,
                                                    trackColor = ObsidianSurfaceElevated
                                                )
                                            } else {
                                                LinearProgressIndicator(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(999.dp)),
                                                    color = VexoraCyan,
                                                    trackColor = ObsidianSurfaceElevated
                                                )
                                            }
                                            Text(
                                                text = "Descargando v${downloadState.versionName} para instalar automáticamente… $downloadedMb$totalMb$pctText",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VexoraCyan
                                            )
                                        }
                                    }

                                    is AppUpdateDownloadState.Downloaded -> {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = VexoraCyan.copy(alpha = 0.14f),
                                            border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("settings_download_complete_box")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.DownloadDone,
                                                        contentDescription = null,
                                                        tint = VexoraCyan,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = "Lista para instalar ✓ • v${downloadState.versionName}",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = VexoraCyan
                                                    )
                                                }
                                                Text(
                                                    text = "Instalación directa dentro de Vexora TV (${downloadState.fileSizeLabel}) • Sin abrir archivos externos",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = if (downloadState.sha256Verified) {
                                                        "Firma SHA-256 verificada ✓ (${downloadState.sha256Short}) • Toca abajo si no se abrió el instalador."
                                                    } else {
                                                        "SHA-256 local: ${downloadState.sha256Short} • Toca abajo para iniciar el instalador."
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                                Button(
                                                    onClick = onDownloadUpdate,
                                                    colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("settings_install_update_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.SystemUpdate,
                                                        contentDescription = null,
                                                        tint = ObsidianBg,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Instalar actualización v${downloadState.versionName} ahora",
                                                        color = ObsidianBg,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { saveApkLauncher.launch(downloadState.fileName) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.55f)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("settings_save_update_apk_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Download,
                                                        contentDescription = null,
                                                        tint = VexoraCyan,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Guardar archivo .apk en el teléfono",
                                                        color = VexoraCyan,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    is AppUpdateDownloadState.Error -> {
                                        Text(
                                            text = downloadState.message,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexoraLiveRed
                                        )
                                        Button(
                                            onClick = onDownloadUpdate,
                                            colors = ButtonDefaults.buttonColors(containerColor = VexoraAmber),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("settings_download_update_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Download,
                                                contentDescription = null,
                                                tint = ObsidianBg,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Reintentar actualizar e instalar v${info.remoteVersionName}",
                                                color = ObsidianBg,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    AppUpdateDownloadState.Idle -> {
                                        Button(
                                            onClick = onDownloadUpdate,
                                            colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("settings_download_update_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.SystemUpdate,
                                                contentDescription = null,
                                                tint = ObsidianBg,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Actualizar e instalar v${info.remoteVersionName} (${info.releaseSizeLabel})",
                                                color = ObsidianBg,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onSyncCatalog,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.72f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("settings_sync_catalog_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = null,
                                            tint = VexoraAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Sincronizar catálogo",
                                            color = VexoraAmber,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(
                                                ClipData.newPlainText(
                                                    "Vexora TV Release Info",
                                                    "${info.remoteTag} | v${info.remoteVersionName} | SHA-256: ${info.remoteSha256Short}"
                                                )
                                            )
                                            copiedSha = true
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, DividerSubtle),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("settings_copy_release_sha_button")
                                    ) {
                                        Icon(
                                            imageVector = if (copiedSha) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                            contentDescription = "Copiar referencia del lanzamiento",
                                            tint = if (copiedSha) VexoraCyan else TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (copiedSha) "Copiado" else "SHA",
                                            color = if (copiedSha) VexoraCyan else TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is AppUpdateUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexoraLiveRed.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = VexoraLiveRed,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Ultra-Pro Sculpted Gradient Action Button
            val isChecking = updateState is AppUpdateUiState.Checking
            val buttonLeadColor = when (updateState) {
                is AppUpdateUiState.UpdateAvailable -> VexoraAmber
                is AppUpdateUiState.Error -> VexoraLiveRed
                else -> VexoraCyan
            }
            val buttonTrailColor = when (updateState) {
                is AppUpdateUiState.UpdateAvailable -> VexoraCyan
                is AppUpdateUiState.Error -> VexoraViolet
                else -> VexoraAmber
            }
            val buttonTitle = when {
                isChecking -> "Verificando versión oficial…"
                isAdmin && onOpenAdminUpdatePrompt != null -> "ACTUALIZAR • GENERAR PROMPT"
                updateState is AppUpdateUiState.UpToDate -> "ACTUALIZAR VEXORA TV"
                updateState is AppUpdateUiState.UpdateAvailable -> "ACTUALIZAR VEXORA TV"
                updateState is AppUpdateUiState.Error -> "Reintentar ACTUALIZAR VEXORA TV"
                else -> "ACTUALIZAR VEXORA TV"
            }
            val buttonSubtitle = when {
                isChecking -> "Validando tag oficial y firma SHA-256"
                isAdmin && onOpenAdminUpdatePrompt != null -> "Crea un prompt con errores/arreglos o busca APK oficial"
                updateState is AppUpdateUiState.UpToDate -> "Última revisión: ${updateState.info.checkedAtLabel} • Sin cambios pendientes"
                updateState is AppUpdateUiState.UpdateAvailable -> if (downloadState is AppUpdateDownloadState.Downloaded) {
                    "v${updateState.info.remoteVersionName} lista para instalar • Comprobar versión más nueva"
                } else {
                    "Actualización lista • ${updateState.info.remoteTag}"
                }
                updateState is AppUpdateUiState.Error -> "Toca para comprobar nuevamente dentro de la app"
                else -> "Comprobación rápida de versión y SHA-256"
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    1.dp,
                    if (isChecking) {
                        VexoraCyan.copy(alpha = 0.55f)
                    } else {
                        Color.White.copy(alpha = 0.24f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        brush = if (isChecking) {
                            Brush.horizontalGradient(
                                listOf(ObsidianSurfaceElevated, ObsidianSurfaceBright)
                            )
                        } else {
                            Brush.horizontalGradient(
                                listOf(buttonLeadColor, buttonTrailColor)
                            )
                        }
                    )
                    .clickable(
                        enabled = !isChecking,
                        role = Role.Button,
                        onClick = {
                            if (isAdmin && onOpenAdminUpdatePrompt != null) {
                                onOpenAdminUpdatePrompt()
                            } else {
                                onCheckForUpdates()
                            }
                        }
                    )
                    .testTag("settings_check_update_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isChecking) VexoraCyan.copy(alpha = 0.16f) else ObsidianBg.copy(alpha = 0.18f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isChecking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = VexoraCyan
                                )
                            } else {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = ObsidianBg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = buttonTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isChecking) TextPrimary else ObsidianBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buttonSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isChecking) TextSecondary else ObsidianBg.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!isChecking) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            tint = ObsidianBg.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

internal const val CREATOR_TIKTOK_URL =
    "https://www.tiktok.com/@luisalbertoarenalesmuj1?_r=1&_t=ZS-9C2oo2MKu4z"

internal const val CREATOR_WHATSAPP_URL =
    "https://chat.whatsapp.com/EQNUA6cvsMd8d8BasBI8pA?s=cl&p=a&iam=2"

@Composable
private fun OfficialCommunityShowcaseCard() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    Color(0xFF25F4EE).copy(alpha = 0.72f),
                    Color(0xFFFE2C55).copy(alpha = 0.72f),
                    Color(0xFF25D366).copy(alpha = 0.80f)
                )
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_community_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            VexoraCyan.copy(alpha = 0.06f),
                            ObsidianSurface,
                            Color(0xFF25D366).copy(alpha = 0.05f)
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VexoraCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = VexoraCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Comunidad Oficial",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Síguenos para estrenos, nuevas APK y soporte directo",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VexoraCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "OFICIAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VexoraCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            TikTokCreatorFollowCard()
            WhatsAppCommunityFollowCard()
        }
    }
}

@Composable
private fun TikTokCreatorFollowCard() {
    val context = LocalContext.current
    var copiedLink by remember { mutableStateOf(false) }

    val tikTokCyan = Color(0xFF25F4EE)
    val tikTokRose = Color(0xFFFE2C55)

    val tikTokTitle = stringResource(R.string.settings_tiktok_title)
    val tikTokSubtitle = stringResource(R.string.settings_tiktok_subtitle)
    val tikTokFollowCta = stringResource(R.string.settings_tiktok_follow_cta)
    val tikTokCopyCta = stringResource(R.string.settings_tiktok_copy_cta)

    fun copyTikTokLink(showToast: Boolean = true) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("TikTok @luisalbertoarenalesmuj1", CREATOR_TIKTOK_URL))
        copiedLink = true
        if (showToast) {
            Toast.makeText(context, "Enlace de TikTok copiado", Toast.LENGTH_SHORT).show()
        }
    }

    fun openTikTokProfile() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CREATOR_TIKTOK_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (!opened) {
            copyTikTokLink(showToast = false)
            Toast.makeText(
                context,
                "Enlace de TikTok copiado al portapapeles",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun shareTikTokProfile() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Sigue al creador de Vexora TV en TikTok (@luisalbertoarenalesmuj1): $CREATOR_TIKTOK_URL"
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(
                Intent.createChooser(shareIntent, "Compartir TikTok")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure {
            copyTikTokLink(showToast = true)
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(
                listOf(tikTokCyan.copy(alpha = 0.85f), tikTokRose.copy(alpha = 0.90f))
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_tiktok_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            tikTokCyan.copy(alpha = 0.10f),
                            ObsidianSurfaceElevated,
                            tikTokRose.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = Color(0xFF0A0D14),
                    border = BorderStroke(
                        1.4.dp,
                        Brush.linearGradient(listOf(tikTokCyan, tikTokRose))
                    ),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_tiktok_logo),
                            contentDescription = "TikTok oficial del creador",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = tikTokTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Cuenta verificada",
                            tint = tikTokCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = tikTokSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = tikTokRose.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, tikTokRose.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "TIKTOK",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = tikTokRose,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CommunityHighlightPill(label = "Creador", accent = tikTokCyan)
                CommunityHighlightPill(label = "Videos", accent = tikTokRose)
                CommunityHighlightPill(label = "Estrenos APK", accent = TextSecondary)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFE11D48), tikTokRose)
                            )
                        )
                        .clickable(role = Role.Button, onClick = ::openTikTokProfile)
                        .testTag("settings_tiktok_follow_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tikTokFollowCta,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = { copyTikTokLink(showToast = true) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (copiedLink) tikTokCyan else DividerSubtle
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_tiktok_copy_button")
                ) {
                    Icon(
                        imageVector = if (copiedLink) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = tikTokCopyCta,
                        tint = if (copiedLink) tikTokCyan else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (copiedLink) "Copiado" else "Copiar",
                        color = if (copiedLink) tikTokCyan else TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = ::shareTikTokProfile)
                        .testTag("settings_tiktok_share_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Compartir perfil de TikTok",
                            tint = tikTokCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatsAppCommunityFollowCard() {
    val context = LocalContext.current
    var copiedLink by remember { mutableStateOf(false) }

    val whatsAppEmerald = Color(0xFF25D366)
    val whatsAppDeepGreen = Color(0xFF128C7E)

    val whatsAppTitle = stringResource(R.string.settings_whatsapp_title)
    val whatsAppSubtitle = stringResource(R.string.settings_whatsapp_subtitle)
    val whatsAppFollowCta = stringResource(R.string.settings_whatsapp_follow_cta)
    val whatsAppCopyCta = stringResource(R.string.settings_whatsapp_copy_cta)

    fun copyWhatsAppLink(showToast: Boolean = true) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("WhatsApp Vexora TV", CREATOR_WHATSAPP_URL))
        copiedLink = true
        if (showToast) {
            Toast.makeText(context, "Enlace de WhatsApp copiado", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsAppGroup() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CREATOR_WHATSAPP_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (!opened) {
            copyWhatsAppLink(showToast = false)
            Toast.makeText(
                context,
                "Enlace de WhatsApp copiado al portapapeles",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun shareWhatsAppGroup() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Únete al grupo oficial de WhatsApp de Vexora TV: $CREATOR_WHATSAPP_URL"
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(
                Intent.createChooser(shareIntent, "Compartir grupo de WhatsApp")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure {
            copyWhatsAppLink(showToast = true)
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(
                listOf(whatsAppEmerald.copy(alpha = 0.88f), whatsAppDeepGreen.copy(alpha = 0.85f))
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_whatsapp_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            whatsAppEmerald.copy(alpha = 0.12f),
                            ObsidianSurfaceElevated,
                            whatsAppDeepGreen.copy(alpha = 0.10f)
                        )
                    )
                )
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = Color(0xFF071A12),
                    border = BorderStroke(
                        1.4.dp,
                        Brush.linearGradient(listOf(whatsAppEmerald, whatsAppDeepGreen))
                    ),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_whatsapp_logo),
                            contentDescription = "Grupo oficial de WhatsApp",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = whatsAppTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Grupo verificado",
                            tint = whatsAppEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = whatsAppSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = whatsAppEmerald.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, whatsAppEmerald.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(whatsAppEmerald)
                        )
                        Text(
                            text = "WHATSAPP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = whatsAppEmerald
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CommunityHighlightPill(label = "Comunidad", accent = whatsAppEmerald)
                CommunityHighlightPill(label = "Canales IPTV", accent = Color(0xFF4ADE80))
                CommunityHighlightPill(label = "Soporte", accent = TextSecondary)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(whatsAppEmerald, Color(0xFF16A34A))
                            )
                        )
                        .clickable(role = Role.Button, onClick = ::openWhatsAppGroup)
                        .testTag("settings_whatsapp_follow_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = Color(0xFF032212),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = whatsAppFollowCta,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF032212),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = { copyWhatsAppLink(showToast = true) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (copiedLink) whatsAppEmerald else DividerSubtle
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_whatsapp_copy_button")
                ) {
                    Icon(
                        imageVector = if (copiedLink) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = whatsAppCopyCta,
                        tint = if (copiedLink) whatsAppEmerald else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (copiedLink) "Copiado" else "Copiar",
                        color = if (copiedLink) whatsAppEmerald else TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = ::shareWhatsAppGroup)
                        .testTag("settings_whatsapp_share_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Compartir grupo de WhatsApp",
                            tint = whatsAppEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityHighlightPill(
    label: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}



