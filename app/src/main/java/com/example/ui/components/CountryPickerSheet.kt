package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
fun CountryPickerSheet(
    selectedCountry: CountryRegion,
    onSelectCountry: (CountryRegion) -> Unit,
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
                .testTag("country_picker_sheet"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = null,
                        tint = VexoraCyan
                    )
                    Column {
                        Text(
                            text = "Continentes y Países",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Elige continente y país para ver sus canales, películas y series",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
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
                            modifier = Modifier.testTag("continent_chip_${continent.name.lowercase()}")
                        )
                    }
                }
            }

            items(visibleCountries, key = { it.code }) { country ->
                val isSelected = country == selectedCountry
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) VexoraCyan.copy(alpha = 0.14f) else ObsidianSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) VexoraCyan else DividerSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onSelectCountry(country)
                            onDismiss()
                        }
                        .testTag("country_option_${country.code}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) VexoraCyan.copy(alpha = 0.22f) else VexoraViolet.copy(alpha = 0.20f),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) VexoraCyan else VexoraViolet.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = country.badge,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) VexoraCyan else TextPrimary
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = country.labelEs,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) VexoraCyan else TextPrimary
                            )
                            Text(
                                text = "${country.continent.labelEs} • ${country.languageLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "País activo",
                                tint = VexoraCyan
                            )
                        }
                    }
                }
            }
        }
    }
}
