package com.example.ui.components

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
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.model.ContinentRegion
import com.example.model.CountryRegion
import com.example.model.VoiceLanguageSettings
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraViolet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    keepScreenOn: Boolean,
    selectedCountry: CountryRegion,
    voiceSettings: VoiceLanguageSettings,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onSelectCountry: (CountryRegion) -> Unit,
    onOpenVoiceChanger: () -> Unit,
    onDismiss: () -> Unit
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceElevated
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("settings_sheet"),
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
                            text = "Pantalla activa, continentes, países y cambiador de voz",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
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
                            onDismiss()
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
}
