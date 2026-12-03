package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.remote.AppUpdateUiState
import com.example.model.ContinentRegion
import com.example.model.CountryRegion
import com.example.model.VoiceLanguageSettings
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    keepScreenOn: Boolean,
    christmasModeEnabled: Boolean = true,
    snowfallEnabled: Boolean = true,
    selectedCountry: CountryRegion,
    voiceSettings: VoiceLanguageSettings,
    appUpdateState: AppUpdateUiState,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleChristmasMode: (Boolean) -> Unit = {},
    onToggleSnowfall: (Boolean) -> Unit = {},
    onCheckForUpdates: () -> Unit,
    onSyncCatalog: () -> Unit,
    onSelectCountry: (CountryRegion) -> Unit,
    onOpenVoiceChanger: () -> Unit,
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
            onToggleKeepScreenOn = onToggleKeepScreenOn,
            onToggleChristmasMode = onToggleChristmasMode,
            onToggleSnowfall = onToggleSnowfall,
            onCheckForUpdates = onCheckForUpdates,
            onSyncCatalog = onSyncCatalog,
            onSelectCountry = { country ->
                onSelectCountry(country)
                onDismiss()
            },
            onOpenVoiceChanger = onOpenVoiceChanger,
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
    christmasModeEnabled: Boolean = true,
    snowfallEnabled: Boolean = true,
    selectedCountry: CountryRegion,
    voiceSettings: VoiceLanguageSettings,
    appUpdateState: AppUpdateUiState,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleChristmasMode: (Boolean) -> Unit = {},
    onToggleSnowfall: (Boolean) -> Unit = {},
    onCheckForUpdates: () -> Unit,
    onSyncCatalog: () -> Unit,
    onSelectCountry: (CountryRegion) -> Unit,
    onOpenVoiceChanger: () -> Unit,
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
                        text = "Actualizaciones, pantalla activa, regiones y voz",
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
                                text = "Modo Navideño",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (christmasModeEnabled) {
                                    "Activo • Estética invernal en oro, pino y luces festivas"
                                } else {
                                    "Activa los colores festivos y detalles de Navidad"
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

        // 2. In-app Update Verification Card (no external browser redirect)
        item {
            AppUpdateSectionCard(
                updateState = appUpdateState,
                onCheckForUpdates = onCheckForUpdates,
                onSyncCatalog = onSyncCatalog
            )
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
private fun AppUpdateSectionCard(
    updateState: AppUpdateUiState,
    onCheckForUpdates: () -> Unit,
    onSyncCatalog: () -> Unit
) {
    val borderColor = when (updateState) {
        is AppUpdateUiState.Checking -> VexoraCyan.copy(alpha = 0.7f)
        is AppUpdateUiState.UpToDate -> VexoraCyan.copy(alpha = 0.65f)
        is AppUpdateUiState.UpdateAvailable -> VexoraAmber.copy(alpha = 0.75f)
        is AppUpdateUiState.Error -> VexoraLiveRed.copy(alpha = 0.65f)
        AppUpdateUiState.Idle -> DividerSubtle
    }

    val statusIcon = when (updateState) {
        is AppUpdateUiState.UpToDate -> Icons.Filled.Verified
        is AppUpdateUiState.UpdateAvailable -> Icons.Filled.NewReleases
        is AppUpdateUiState.Error -> Icons.Filled.ErrorOutline
        else -> Icons.Filled.SystemUpdate
    }

    val iconTint = when (updateState) {
        is AppUpdateUiState.UpdateAvailable -> VexoraAmber
        is AppUpdateUiState.Error -> VexoraLiveRed
        else -> VexoraCyan
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_update_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = iconTint.copy(alpha = 0.14f),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Actualización de Vexora TV",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Versión instalada: v${BuildConfig.VERSION_NAME} (Comp. ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            AnimatedContent(
                targetState = updateState,
                label = "app_update_state_transition"
            ) { state ->
                when (state) {
                    AppUpdateUiState.Idle -> {
                        Text(
                            text = "Comprueba directamente desde la app si hay una nueva compilación publicada en el repositorio oficial.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    AppUpdateUiState.Checking -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = VexoraCyan,
                                trackColor = ObsidianSurfaceElevated
                            )
                            Text(
                                text = "Buscando actualización dentro de la aplicación…",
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
                            border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Aplicación actualizada • Tu versión está al día",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VexoraCyan
                                )
                                Text(
                                    text = "Último lanzamiento: ${info.releaseTitle} (${info.publishedAtLabel})",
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
                                        "Integridad SHA-256 verificada ✓ (${info.localSha256Short})"
                                    info.localVersionCode > info.remoteVersionCode ->
                                        "Tu versión v${info.localVersionName} (Comp. ${info.localVersionCode}) es más reciente que ${info.remoteTag}"
                                    else ->
                                        "Comprobado a las ${info.checkedAtLabel} • Compilación actual vigente (${info.localSha256Short})"
                                }
                                Text(
                                    text = integrityLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraCyan
                                )
                            }
                        }
                    }

                    is AppUpdateUiState.UpdateAvailable -> {
                        val info = state.info
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexoraAmber.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Nueva actualización disponible: ${info.remoteTag}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VexoraAmber
                                )
                                Text(
                                    text = "Versión remota v${info.remoteVersionName} (${info.remoteVersionCode}) • ${info.releaseSizeLabel} • ${info.publishedAtLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Cambios: ${info.changelog}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "Huella remota: ${info.remoteSha256Short} • Tu compilación: ${info.localSha256Short}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                OutlinedButton(
                                    onClick = onSyncCatalog,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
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
                                    Text("Sincronizar catálogo en la app", color = VexoraAmber)
                                }
                            }
                        }
                    }

                    is AppUpdateUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexoraLiveRed.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.4f)),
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

            Button(
                onClick = onCheckForUpdates,
                enabled = updateState !is AppUpdateUiState.Checking,
                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("settings_check_update_button")
            ) {
                if (updateState is AppUpdateUiState.Checking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = ObsidianBg
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buscando actualización…", color = ObsidianBg)
                } else {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdate,
                        contentDescription = null,
                        tint = ObsidianBg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val buttonLabel = when (updateState) {
                        is AppUpdateUiState.UpToDate, is AppUpdateUiState.UpdateAvailable ->
                            "Buscar actualización de nuevo"
                        is AppUpdateUiState.Error -> "Reintentar búsqueda"
                        else -> "Buscar actualización"
                    }
                    Text(buttonLabel, color = ObsidianBg)
                }
            }
        }
    }
}
