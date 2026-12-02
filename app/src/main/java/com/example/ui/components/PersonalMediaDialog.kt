package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.SeriesGenre
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraCyan

@Composable
fun AddPersonalMediaDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, genre: SeriesGenre, mediaUrl: String, notes: String) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf(SeriesGenre.MOVIES) }

    val availableGenres = remember {
        listOf(
            SeriesGenre.MOVIES,
            SeriesGenre.HORROR,
            SeriesGenre.COMEDY,
            SeriesGenre.ACTION,
            SeriesGenre.SCI_FI,
            SeriesGenre.DOCUMENTARY
        )
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Temporary read permission remains active for the selected item
            }
            mediaUrl = uri.toString()
            if (title.isBlank()) {
                val segment = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')
                if (!segment.isNullOrBlank()) {
                    title = segment.replace('_', ' ').replace('-', ' ')
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceElevated,
        title = {
            Text(
                text = "Agregar copia o película propia",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Elige un video guardado en tu dispositivo o pega tu enlace personal (.mp4 / .m3u8) para verlo en Vexora TV.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                OutlinedButton(
                    onClick = {
                        videoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    border = BorderStroke(1.dp, VexoraCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("pick_local_video_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideoFile,
                        contentDescription = null,
                        tint = VexoraCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (mediaUrl.startsWith("content://")) {
                            "Video propio seleccionado ✓"
                        } else {
                            "Elegir video desde mi teléfono"
                        },
                        color = VexoraCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título de tu película o video") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_media_title_input")
                )

                OutlinedTextField(
                    value = mediaUrl,
                    onValueChange = { mediaUrl = it },
                    label = { Text("Archivo elegido o enlace URL") },
                    placeholder = { Text("https://.../mi-video.mp4") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_media_url_input")
                )

                Text(
                    text = "Categoría:",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )

                LazyRow(
                    contentPadding = PaddingValues(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(availableGenres) { genre ->
                        val selected = selectedGenre == genre
                        FilterChip(
                            selected = selected,
                            onClick = { selectedGenre = genre },
                            label = { Text(genre.labelEs) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VexoraCyan,
                                selectedLabelColor = ObsidianBg,
                                containerColor = ObsidianSurface,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = DividerSubtle,
                                selectedBorderColor = VexoraCyan
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Nota opcional (ej. Copia familiar HD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, selectedGenre, mediaUrl, notes) },
                enabled = title.isNotBlank() && mediaUrl.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                modifier = Modifier.testTag("personal_media_save_button")
            ) {
                Text("Guardar en Propia", color = ObsidianBg)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("personal_media_cancel_button")
            ) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}
