package com.example.ui.components

import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AudioLanguageOption
import com.example.model.AudioTrackOption
import com.example.model.VoiceLanguageSettings
import com.example.model.VoicePreset
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraViolet
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceLanguageSheet(
    videoTitle: String,
    videoSubtitle: String,
    audioTracks: List<AudioTrackOption>,
    settings: VoiceLanguageSettings,
    onDismiss: () -> Unit,
    onSelectLanguage: (AudioLanguageOption) -> Unit,
    onSelectVoicePreset: (AudioLanguageOption, VoicePreset) -> Unit,
    onSelectTtsVoice: (AudioLanguageOption, String) -> Unit,
    onSelectAudioTrack: (AudioTrackOption) -> Unit,
    onResetAll: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    var ttsReady by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    var availableTtsVoices by remember { mutableStateOf<List<Voice>>(emptyList()) }

    DisposableEffect(context) {
        var disposed = false
        var engineRef: TextToSpeech? = null
        engineRef = runCatching {
            TextToSpeech(context) { status ->
                if (!disposed && status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    availableTtsVoices = runCatching {
                        engineRef?.voices?.toList().orEmpty()
                    }.getOrDefault(emptyList())
                }
            }
        }.getOrNull()
        ttsEngine = engineRef
        onDispose {
            disposed = true
            runCatching { engineRef?.stop() }
            runCatching { engineRef?.shutdown() }
            ttsEngine = null
        }
    }

    val selectedLang = settings.selectedLanguage
    val activePreset = settings.activeVoicePreset(selectedLang)
    val matchingTtsVoices = remember(availableTtsVoices, selectedLang) {
        availableTtsVoices
            .filter { it.locale.language.equals(selectedLang.code, ignoreCase = true) }
            .sortedBy { it.name }
            .take(6)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceElevated
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("voice_language_sheet"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = null,
                            tint = VexoraCyan
                        )
                        Column {
                            Text(
                                text = "Cambiador de Voz por Idioma",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Ajusta la voz para cada idioma y pistas de audio",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onResetAll,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DividerSubtle),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("voice_reset_button")
                    ) {
                        Text("Original", color = TextPrimary)
                    }
                }
            }

            item {
                val hasMatchingTrack = audioTracks.any {
                    it.languageCode?.lowercase()?.startsWith(selectedLang.code) == true
                }
                val detectedSummary = audioTracks
                    .map { it.label }
                    .distinct()
                    .take(2)
                    .joinToString(", ")
                    .ifBlank { "Única pista original" }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (hasMatchingTrack) {
                        VexoraCyan.copy(alpha = 0.14f)
                    } else {
                        VexoraAmber.copy(alpha = 0.12f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (hasMatchingTrack) VexoraCyan.copy(alpha = 0.6f) else VexoraAmber.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (hasMatchingTrack) {
                            "Pista en ${selectedLang.labelEs} detectada y priorizada automáticamente ✓"
                        } else {
                            "Audio del archivo: $detectedSummary. El cambiador modifica el tono de voz (${activePreset.labelEs}) y prioriza subtítulos en ${selectedLang.labelEs} si el video los incluye."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // 1. Language selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = null,
                            tint = VexoraCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "1. Elige el idioma a configurar",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AudioLanguageOption.entries) { lang ->
                            val isSelected = lang == selectedLang
                            val presetForLang = settings.activeVoicePreset(lang)
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectLanguage(lang) },
                                label = {
                                    Text(
                                        if (presetForLang == VoicePreset.ORIGINAL) {
                                            "${lang.shortBadge} • ${lang.labelEs}"
                                        } else {
                                            "${lang.shortBadge} • ${lang.labelEs} (${presetForLang.labelEs})"
                                        }
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurface,
                                    selectedContainerColor = VexoraCyan.copy(alpha = 0.22f),
                                    labelColor = TextPrimary,
                                    selectedLabelColor = VexoraCyan
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = DividerSubtle,
                                    selectedBorderColor = VexoraCyan
                                ),
                                modifier = Modifier.testTag("voice_lang_chip_${lang.code}")
                            )
                        }
                    }
                }
            }

            // 2. Voice pitch / timbre preset for the chosen language
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = VexoraViolet,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "2. Tipo de voz para ${selectedLang.labelEs}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }

                    VoicePreset.entries.forEach { preset ->
                        val selected = preset == activePreset
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) VexoraCyan.copy(alpha = 0.14f) else ObsidianSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) VexoraCyan else DividerSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectVoicePreset(selectedLang, preset) }
                                .testTag("voice_preset_${preset.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = preset.labelEs,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) VexoraCyan else TextPrimary
                                    )
                                    Text(
                                        text = preset.descriptionEs,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Seleccionado",
                                        tint = VexoraCyan
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            // 3. System voice selection & test per language (Android TextToSpeech)
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Voz del sistema en ${selectedLang.labelEs}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        if (matchingTtsVoices.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(matchingTtsVoices.indices.toList()) { idx ->
                                    val voice = matchingTtsVoices[idx]
                                    val activeVoiceName = settings.activeTtsVoiceName(selectedLang)
                                    val isSelected = activeVoiceName == voice.name ||
                                        (activeVoiceName == null && idx == 0)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onSelectTtsVoice(selectedLang, voice.name) },
                                        label = { Text("Voz ${idx + 1} (${voice.locale.country.ifBlank { selectedLang.shortBadge }})") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = ObsidianSurfaceElevated,
                                            selectedContainerColor = VexoraViolet.copy(alpha = 0.25f),
                                            labelColor = TextPrimary,
                                            selectedLabelColor = ColorTextAccent()
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = DividerSubtle,
                                            selectedBorderColor = VexoraViolet
                                        ),
                                        modifier = Modifier.testTag("tts_voice_chip_${selectedLang.code}_$idx")
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Se usará la voz predeterminada de tu dispositivo para ${selectedLang.labelEs}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        Button(
                            onClick = {
                                val engine = ttsEngine ?: return@Button
                                if (!ttsReady) return@Button
                                runCatching {
                                    val locale = Locale.forLanguageTag(selectedLang.localeTag)
                                    engine.language = locale
                                    val chosenVoiceName = settings.activeTtsVoiceName(selectedLang)
                                    if (chosenVoiceName != null) {
                                        matchingTtsVoices.find { it.name == chosenVoiceName }?.let {
                                            engine.voice = it
                                        }
                                    }
                                    engine.setPitch(activePreset.pitch.coerceIn(0.5f, 2.0f))
                                    engine.setSpeechRate(1.0f)
                                    val sampleText = buildSampleSpeech(
                                        lang = selectedLang,
                                        title = videoTitle,
                                        subtitle = videoSubtitle
                                    )
                                    engine.speak(sampleText, TextToSpeech.QUEUE_FLUSH, null, "vexora_voice_preview")
                                }
                            },
                            enabled = ttsReady,
                            colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("voice_preview_tts_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = ObsidianBg
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Escuchar narración en ${selectedLang.labelEs} (${activePreset.labelEs})",
                                color = ObsidianBg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 4. Embedded Media3 Audio Tracks detected in the stream
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pistas de audio integradas en este video",
                        style = MaterialTheme.typography.titleSmall,
                        color = VexoraAmber
                    )
                    if (audioTracks.isEmpty()) {
                        Text(
                            text = "Pista principal estándar detectada. El cambio de tono de voz se aplica en tiempo real al audio actual.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    } else {
                        audioTracks.forEach { track ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (track.isSelected) VexoraCyan.copy(alpha = 0.14f) else ObsidianSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (track.isSelected) VexoraCyan else DividerSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectAudioTrack(track) }
                                    .testTag("audio_track_${track.groupIndex}_${track.trackIndex}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = track.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (track.isSelected) VexoraCyan else TextPrimary
                                    )
                                    if (track.isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Pista activa",
                                            tint = VexoraCyan
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorTextAccent() = VexoraCyan

private fun buildSampleSpeech(
    lang: AudioLanguageOption,
    title: String,
    subtitle: String
): String = when (lang) {
    AudioLanguageOption.SPANISH -> "Vexora TV. Reproduciendo $title. $subtitle"
    AudioLanguageOption.ENGLISH -> "Vexora TV. Now playing $title."
    AudioLanguageOption.PORTUGUESE -> "Vexora TV. Reproduzindo $title."
    AudioLanguageOption.FRENCH -> "Vexora TV. Lecture de $title."
    AudioLanguageOption.ITALIAN -> "Vexora TV. Riproduzione di $title."
    AudioLanguageOption.GERMAN -> "Vexora TV. Wiedergabe von $title."
}
