package com.example.ui.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.studio.CloudAppRelease
import com.example.studio.CloudStudioAiRepair
import com.example.studio.CloudStudioConfig
import com.example.studio.StudioDiagnosticEvent
import com.example.studio.StudioPromptGenerator
import com.example.studio.StudioValidators
import java.text.SimpleDateFormat
import java.util.Locale

data class ReleasePublishDraft(
    val versionName: String,
    val versionCode: Long,
    val releaseName: String,
    val changelog: String,
    val apkUrl: String,
    val sha256Hash: String,
    val minSdk: Long,
    val compatibilityNote: String,
    val fileSizeLabel: String
)

fun LazyListScope.studioReleasesItems(
    releases: List<CloudAppRelease>,
    studioConfig: CloudStudioConfig? = null,
    diagnosticEvents: List<StudioDiagnosticEvent> = emptyList(),
    aiRepairs: List<CloudStudioAiRepair> = emptyList(),
    onOpenPublishDialog: () -> Unit,
    onDeleteRelease: (String) -> Unit
) {
    item {
        StudioGlassCard(accent = StudioPalette.ElectricBlue) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.NewReleases, contentDescription = null, tint = StudioPalette.ElectricCyan)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Constructor y Servidor de Versiones",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = StudioPalette.TextMain
                        )
                        Text(
                            text = "Instalada: v${BuildConfig.VERSION_NAME} (Comp. ${BuildConfig.VERSION_CODE}) • Historial: ${releases.size} versiones",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioPalette.ElectricCyan
                        )
                    }
                }
                Text(
                    text = "Nota técnica: la compilación y firma criptográfica del APK se generan fuera del dispositivo (Gradle / CI / GitHub Releases). Desde aquí publicas el enlace oficial HTTPS, firma SHA-256 y novedades para que todos los usuarios reciban el botón ACTUALIZAR VEXORA TV.",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioPalette.TextMuted
                )

                Button(
                    onClick = onOpenPublishDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("studio_publish_update_button")
                ) {
                    Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "PUBLICAR ACTUALIZACIÓN",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }

    item {
        StudioUpdatePromptGeneratorCard(
            studioConfig = studioConfig,
            diagnosticEvents = diagnosticEvents,
            aiRepairs = aiRepairs
        )
    }

    if (releases.size >= 2) {
        item {
            val newest = releases[0]
            val previous = releases[1]
            val diffs = remember(newest, previous) { StudioValidators.computeReleaseDiff(previous, newest) }
            StudioGlassCard(accent = StudioPalette.StudioPurple) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, tint = StudioPalette.StudioPurple, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Comparación: v${previous.versionName} → v${newest.versionName}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = StudioPalette.TextMain
                        )
                    }
                    diffs.forEach { d ->
                        Text(
                            text = "• ${d.field}: ${d.before} → ${d.after}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioPalette.TextMuted
                        )
                    }
                }
            }
        }
    }

    if (releases.isEmpty()) {
        item {
            StudioGlassCard {
                Text(
                    text = "Aún no se ha publicado ninguna versión en el servidor de Firestore. Pulsa PUBLICAR ACTUALIZACIÓN para lanzar la primera.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioPalette.TextMuted
                )
            }
        }
    } else {
        items(releases, key = { "rel_${it.id}" }) { release ->
            val dateLabel = release.createdAt?.toDate()?.let {
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it)
            } ?: "Reciente"
            StudioGlassCard(
                accent = if (release.isLatest) StudioPalette.SuccessGreen else StudioPalette.BorderSubtle
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            StudioTagBadge(
                                text = "v${release.versionName} (${release.versionCode})",
                                color = if (release.isLatest) StudioPalette.SuccessGreen else StudioPalette.ElectricCyan
                            )
                            if (release.isLatest) {
                                StudioTagBadge(text = "ÚLTIMA", color = StudioPalette.SuccessGreen)
                            }
                        }
                        IconButton(onClick = { onDeleteRelease(release.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar versión", tint = StudioPalette.DangerRed)
                        }
                    }
                    Text(
                        text = release.releaseName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = StudioPalette.TextMain
                    )
                    Text(
                        text = release.changelog,
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioPalette.TextMuted
                    )
                    Text(
                        text = "APK: ${release.apkUrl}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioPalette.ElectricCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Compatibilidad: ${release.compatibilityNote} (API ${release.minSdk}+) • ${release.fileSizeLabel} • $dateLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioPalette.TextMuted
                    )
                    if (release.sha256Hash.isNotBlank()) {
                        Text(
                            text = "SHA-256: ${release.sha256Hash.take(16)}…",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioPalette.SuccessGreen
                        )
                    }
                    Text(
                        text = "Publicada por: ${release.publishedByEmail}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioPalette.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun PublishReleaseDialog(
    onDismiss: () -> Unit,
    onConfirmPublish: (ReleasePublishDraft) -> Unit
) {
    var versionName by remember { mutableStateOf("2.0.1") }
    var versionCodeStr by remember { mutableStateOf((BuildConfig.VERSION_CODE + 1).toString()) }
    var releaseName by remember { mutableStateOf("") }
    var changelog by remember { mutableStateOf("") }
    var apkUrl by remember { mutableStateOf("") }
    var sha256 by remember { mutableStateOf("") }
    var minSdkStr by remember { mutableStateOf("24") }
    var compatNote by remember { mutableStateOf("Android 7.0+ (Teléfonos, Tabletas y TV)") }
    var sizeLabel by remember { mutableStateOf("APK oficial") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var awaitingFinalConfirm by remember { mutableStateOf(false) }

    if (awaitingFinalConfirm) {
        AlertDialog(
            onDismissRequest = { awaitingFinalConfirm = false },
            containerColor = StudioPalette.SurfaceElevated,
            title = { Text("Confirmar publicación oficial", color = StudioPalette.TextMain) },
            text = {
                Text(
                    text = "¿Publicar Vexora TV v$versionName (Comp. $versionCodeStr) para todos los usuarios? Se notificará en Inicio y en Configuración.",
                    color = StudioPalette.TextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirmPublish(
                            ReleasePublishDraft(
                                versionName = versionName.trim(),
                                versionCode = versionCodeStr.toLongOrNull() ?: (BuildConfig.VERSION_CODE + 1L),
                                releaseName = releaseName.trim().ifBlank { "Vexora TV v${versionName.trim()}" },
                                changelog = changelog.trim().ifBlank { "Mejoras generales y estabilidad." },
                                apkUrl = apkUrl.trim(),
                                sha256Hash = sha256.trim().lowercase(),
                                minSdk = minSdkStr.toLongOrNull() ?: 24L,
                                compatibilityNote = compatNote.trim(),
                                fileSizeLabel = sizeLabel.trim().ifBlank { "APK oficial" }
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.SuccessGreen)
                ) {
                    Text("Sí, publicar", color = StudioPalette.BgObsidian, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { awaitingFinalConfirm = false }) {
                    Text("Revisar", color = StudioPalette.TextMuted)
                }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioPalette.SurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Publish, contentDescription = null, tint = StudioPalette.ElectricCyan)
                Text("PUBLICAR ACTUALIZACIÓN", color = StudioPalette.TextMain, fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = versionName,
                        onValueChange = { versionName = it.take(40) },
                        label = { Text("Versión (ej. 2.1.0)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("studio_release_version_input")
                    )
                    OutlinedTextField(
                        value = versionCodeStr,
                        onValueChange = { versionCodeStr = it.filter(Char::isDigit).take(7) },
                        label = { Text("Comp.") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                OutlinedTextField(
                    value = releaseName,
                    onValueChange = { releaseName = it.take(120) },
                    label = { Text("Nombre de actualización") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("studio_release_name_input")
                )
                OutlinedTextField(
                    value = changelog,
                    onValueChange = { changelog = it.take(2000) },
                    label = { Text("Descripción de novedades") },
                    modifier = Modifier.fillMaxWidth().testTag("studio_release_changelog_input")
                )
                OutlinedTextField(
                    value = apkUrl,
                    onValueChange = { apkUrl = it.take(1000) },
                    label = { Text("URL HTTPS del APK generado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("studio_release_apk_url_input")
                )
                OutlinedTextField(
                    value = sha256,
                    onValueChange = { sha256 = it.take(64) },
                    label = { Text("Firma SHA-256 (64 hex, opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sizeLabel,
                        onValueChange = { sizeLabel = it.take(40) },
                        label = { Text("Tamaño (ej. 48 MB)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minSdkStr,
                        onValueChange = { minSdkStr = it.filter(Char::isDigit).take(2) },
                        label = { Text("Min SDK") },
                        singleLine = true,
                        modifier = Modifier.weight(0.6f)
                    )
                }
                OutlinedTextField(
                    value = compatNote,
                    onValueChange = { compatNote = it.take(300) },
                    label = { Text("Compatibilidad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg.orEmpty(), style = MaterialTheme.typography.labelSmall, color = StudioPalette.DangerRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val code = versionCodeStr.toLongOrNull() ?: 0L
                    when {
                        versionName.isBlank() -> errorMsg = "Ingresa el número de versión."
                        code <= 0L -> errorMsg = "Ingresa un código de compilación válido."
                        changelog.isBlank() -> errorMsg = "Describe las novedades de la actualización."
                        !StudioValidators.isValidHttpsApkUrl(apkUrl) ->
                            errorMsg = "La URL del APK debe iniciar con https:// y no tener espacios."
                        !StudioValidators.isValidOptionalSha256(sha256) ->
                            errorMsg = "El SHA-256 debe tener exactamente 64 caracteres hexadecimales (o vacío)."
                        else -> {
                            errorMsg = null
                            awaitingFinalConfirm = true
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.ElectricBlue)
            ) {
                Text("Continuar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = StudioPalette.TextMuted)
            }
        }
    )
}

@Composable
private fun StudioUpdatePromptGeneratorCard(
    studioConfig: CloudStudioConfig?,
    diagnosticEvents: List<StudioDiagnosticEvent>,
    aiRepairs: List<CloudStudioAiRepair>
) {
    val context = LocalContext.current
    var customNote by remember { mutableStateOf("") }
    var generatedPrompt by remember { mutableStateOf<String?>(null) }

    StudioGlassCard(accent = StudioPalette.ElectricCyan) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = StudioPalette.ElectricCyan
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Generador de Prompt de Actualización",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = StudioPalette.TextMain
                    )
                    Text(
                        text = "Crea un prompt listo para pegar con tus cambios, errores (${diagnosticEvents.size}) y siguiente versión APK.",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioPalette.TextMuted
                    )
                }
            }

            OutlinedTextField(
                value = customNote,
                onValueChange = { customNote = it },
                label = { Text("¿Qué arreglo o mejora quieres agregar?") },
                placeholder = { Text("Ej: mejorar señal de deportes y subir nueva APK") },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_prompt_custom_note_input")
            )

            Button(
                onClick = {
                    val prompt = StudioPromptGenerator.buildUpdateBuildPrompt(
                        currentVersionName = BuildConfig.VERSION_NAME,
                        currentVersionCode = BuildConfig.VERSION_CODE,
                        config = studioConfig,
                        diagnostics = diagnosticEvents,
                        repairs = aiRepairs,
                        customChangesNote = customNote
                    )
                    generatedPrompt = prompt
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.StudioPurple),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("studio_generate_prompt_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "GENERAR PROMPT PARA APK",
                    fontWeight = FontWeight.ExtraBold
                )
            }

            val promptText = generatedPrompt
            if (!promptText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudioPalette.BgObsidian,
                    border = BorderStroke(1.dp, StudioPalette.ElectricCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SelectionContainer {
                        Text(
                            text = promptText,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = StudioPalette.TextMain,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("Vexora Update Prompt", promptText))
                            Toast.makeText(context, "Prompt copiado ✓ Pégalo en AI Studio", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.ElectricCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("studio_copy_prompt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = null,
                            tint = StudioPalette.BgObsidian,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Copiar Prompt", color = StudioPalette.BgObsidian, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Prompt de actualización Vexora TV")
                                putExtra(Intent.EXTRA_TEXT, promptText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Compartir prompt"))
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioPalette.ElectricCyan.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("studio_share_prompt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Compartir prompt",
                            tint = StudioPalette.ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Enviar", color = StudioPalette.ElectricCyan, maxLines = 1)
                    }
                }
            }
        }
    }
}
