package com.example.ui.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studio.CloudStudioAiRepair
import com.example.studio.CloudStudioBackup
import com.example.studio.CloudStudioConfig
import com.example.studio.DiagnosticSeverity
import com.example.studio.StudioDiagnosticEvent
import com.example.studio.StudioThemePreset
import com.example.studio.StudioValidators

fun LazyListScope.studioEditorItems(
    currentConfig: CloudStudioConfig?,
    backups: List<CloudStudioBackup>,
    onSaveConfig: (CloudStudioConfig, String) -> Unit,
    onCreateBackup: (String) -> Unit,
    onRestoreBackup: (CloudStudioBackup) -> Unit,
    onDeleteBackup: (String) -> Unit
) {
    item {
        val base = currentConfig ?: CloudStudioConfig()
        var themePresetId by remember(base.revision, base.themePresetId) { mutableStateOf(base.themePresetId) }
        var heroTitle by remember(base.revision, base.heroTitle) { mutableStateOf(base.heroTitle) }
        var heroSubtitle by remember(base.revision, base.heroSubtitle) { mutableStateOf(base.heroSubtitle) }
        var heroBadge by remember(base.revision, base.heroBadgeText) { mutableStateOf(base.heroBadgeText) }
        var heroCta by remember(base.revision, base.heroCtaLabel) { mutableStateOf(base.heroCtaLabel) }
        var showSports by remember(base.revision, base.showSportsRail) { mutableStateOf(base.showSportsRail) }
        var showMovies by remember(base.revision, base.showMoviesRail) { mutableStateOf(base.showMoviesRail) }
        var showSeries by remember(base.revision, base.showSeriesRail) { mutableStateOf(base.showSeriesRail) }
        var showLiveTv by remember(base.revision, base.showLiveTvRail) { mutableStateOf(base.showLiveTvRail) }
        var maintenanceOn by remember(base.revision, base.maintenanceNoticeEnabled) { mutableStateOf(base.maintenanceNoticeEnabled) }
        var maintenanceText by remember(base.revision, base.maintenanceNoticeText) { mutableStateOf(base.maintenanceNoticeText) }
        var backupLabel by remember { mutableStateOf("") }

        StudioGlassCard(accent = StudioPalette.StudioPurple) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Editor en Vivo de VEXORA TV",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = StudioPalette.TextMain
                    )
                    StudioTagBadge(text = "REV #${base.revision}", color = StudioPalette.ElectricCyan)
                }
                Text(
                    text = "Cada cambio crea automáticamente un respaldo previo en Firestore antes de aplicarse.",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioPalette.TextMuted
                )

                Text("Paleta visual", style = MaterialTheme.typography.labelMedium, color = StudioPalette.ElectricCyan)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StudioThemePreset.entries, key = { it.id }) { preset ->
                        val selected = themePresetId == preset.id
                        FilterChip(
                            selected = selected,
                            onClick = { themePresetId = preset.id },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.primaryHex))
                                )
                            },
                            label = { Text(preset.labelEs) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StudioPalette.StudioPurple,
                                selectedLabelColor = StudioPalette.TextMain,
                                containerColor = StudioPalette.SurfaceDark,
                                labelColor = StudioPalette.TextMuted
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = heroTitle,
                    onValueChange = { heroTitle = it.take(100) },
                    label = { Text("Título principal (Hero)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("studio_editor_hero_title")
                )
                OutlinedTextField(
                    value = heroBadge,
                    onValueChange = { heroBadge = it.take(60) },
                    label = { Text("Etiqueta destacada") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = heroSubtitle,
                    onValueChange = { heroSubtitle = it.take(220) },
                    label = { Text("Subtítulo del banner") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = heroCta,
                    onValueChange = { heroCta = it.take(40) },
                    label = { Text("Texto del botón principal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Secciones visibles en Inicio", style = MaterialTheme.typography.labelMedium, color = StudioPalette.ElectricCyan)
                EditorToggleRow("Películas Recomendadas", showMovies) { showMovies = it }
                EditorToggleRow("Series Populares", showSeries) { showSeries = it }
                EditorToggleRow("Deportes Destacados", showSports) { showSports = it }
                EditorToggleRow("TV en Vivo", showLiveTv) { showLiveTv = it }
                EditorToggleRow("Aviso global de mantenimiento", maintenanceOn) { maintenanceOn = it }
                if (maintenanceOn) {
                    OutlinedTextField(
                        value = maintenanceText,
                        onValueChange = { maintenanceText = it.take(300) },
                        label = { Text("Mensaje visible a todos los usuarios") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = backupLabel,
                    onValueChange = { backupLabel = it.take(120) },
                    label = { Text("Nota de copia de seguridad (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onSaveConfig(
                                base.copy(
                                    themePresetId = themePresetId,
                                    heroTitle = heroTitle,
                                    heroSubtitle = heroSubtitle,
                                    heroBadgeText = heroBadge,
                                    heroCtaLabel = heroCta,
                                    showSportsRail = showSports,
                                    showMoviesRail = showMovies,
                                    showSeriesRail = showSeries,
                                    showLiveTvRail = showLiveTv,
                                    maintenanceNoticeEnabled = maintenanceOn,
                                    maintenanceNoticeText = maintenanceText
                                ),
                                backupLabel.ifBlank { "Respaldo previo a rev #${base.revision + 1}" }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.ElectricBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("studio_editor_save_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar y Publicar")
                    }

                    OutlinedButton(
                        onClick = {
                            onCreateBackup(backupLabel.ifBlank { "Copia manual rev #${base.revision}" })
                            backupLabel = ""
                        },
                        border = BorderStroke(1.dp, StudioPalette.StudioPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("studio_editor_backup_button")
                    ) {
                        Icon(Icons.Filled.Backup, contentDescription = null, tint = StudioPalette.StudioPurple, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Backup", color = StudioPalette.StudioPurple)
                    }
                }
            }
        }
    }

    item {
        Text(
            text = "Copias de Seguridad (${backups.size})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioPalette.ElectricCyan
        )
    }

    if (backups.isEmpty()) {
        item {
            StudioGlassCard {
                Text(
                    text = "Aún no hay respaldos guardados. Pulsa 'Backup' o guarda cambios en el editor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioPalette.TextMuted
                )
            }
        }
    } else {
        items(backups, key = { "bkp_${it.id}" }) { backup ->
            val diffs = remember(currentConfig, backup) {
                if (currentConfig != null) StudioValidators.computeConfigDiff(currentConfig, backup) else emptyList()
            }
            StudioGlassCard(accent = StudioPalette.BorderSubtle) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = backup.label,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = StudioPalette.TextMain,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Rev #${backup.revision} • Tema: ${backup.themePresetId} • Por ${backup.createdByEmail}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioPalette.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onDeleteBackup(backup.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar backup", tint = StudioPalette.DangerRed)
                        }
                    }
                    if (diffs.isNotEmpty()) {
                        Text(
                            text = "Diferencias vs actual: ${diffs.joinToString { it.field }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioPalette.WarnAmber
                        )
                    }
                    OutlinedButton(
                        onClick = { onRestoreBackup(backup) },
                        border = BorderStroke(1.dp, StudioPalette.ElectricCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, tint = StudioPalette.ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restaurar esta copia", color = StudioPalette.ElectricCyan)
                    }
                }
            }
        }
    }
}

fun LazyListScope.studioAiRepairItems(
    diagnosticEvents: List<StudioDiagnosticEvent>,
    savedRepairs: List<CloudStudioAiRepair>,
    isAnalyzing: Boolean,
    lastAiError: String?,
    onAnalyzeIssue: (String) -> Unit,
    onClearDiagnostics: () -> Unit,
    onUpdateRepairStatus: (repairId: String, newStatus: String) -> Unit
) {
    item {
        var problemInput by remember { mutableStateOf("") }

        StudioGlassCard(accent = StudioPalette.ElectricCyan) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = StudioPalette.ElectricCyan)
                    Column {
                        Text(
                            text = "Sistema Reparador con IA (Gemini)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = StudioPalette.TextMain
                        )
                        Text(
                            text = "Analiza errores reales de reproducción, conexión y servidor. Ningún cambio se aplica sin aprobación.",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioPalette.TextMuted
                        )
                    }
                }

                OutlinedTextField(
                    value = problemInput,
                    onValueChange = { problemInput = it.take(1200) },
                    label = { Text("Describe el fallo o función a revisar") },
                    placeholder = { Text("Ej. Un canal tarda en cargar o error de conexión en Deportes") },
                    modifier = Modifier.fillMaxWidth().testTag("studio_ai_problem_input")
                )

                Button(
                    enabled = !isAnalyzing,
                    onClick = {
                        val query = problemInput.ifBlank {
                            "Analiza los registros recientes de Vexora TV y propón reparaciones prioritarias."
                        }
                        onAnalyzeIssue(query)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.StudioPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("studio_ai_analyze_button")
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Analizando con Gemini…")
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Analizar errores y proponer reparación")
                    }
                }

                if (!lastAiError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StudioPalette.DangerRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StudioPalette.DangerRed.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lastAiError,
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioPalette.DangerRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.BugReport, contentDescription = null, tint = StudioPalette.WarnAmber, modifier = Modifier.size(18.dp))
                Text(
                    text = "Registros en Tiempo Real (${diagnosticEvents.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = StudioPalette.TextMain
                )
            }
            if (diagnosticEvents.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearDiagnostics,
                    border = BorderStroke(1.dp, StudioPalette.BorderSubtle),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Limpiar", color = StudioPalette.TextMuted)
                }
            }
        }
    }

    if (diagnosticEvents.isEmpty()) {
        item {
            StudioGlassCard {
                Text(
                    text = "Sin errores capturados en esta sesión. Los fallos de reproducción, red o Firestore aparecerán aquí automáticamente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioPalette.TextMuted
                )
            }
        }
    } else {
        items(diagnosticEvents.take(12), key = { "diag_${it.id}" }) { ev ->
            val sevColor = when (ev.severity) {
                DiagnosticSeverity.CRITICAL, DiagnosticSeverity.ERROR -> StudioPalette.DangerRed
                DiagnosticSeverity.WARN -> StudioPalette.WarnAmber
                DiagnosticSeverity.INFO -> StudioPalette.ElectricCyan
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StudioPalette.SurfaceDark,
                border = BorderStroke(1.dp, sevColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StudioTagBadge(text = ev.category.labelEs, color = sevColor)
                        Text(ev.formattedTime(), style = MaterialTheme.typography.labelSmall, color = StudioPalette.TextMuted)
                        Text(ev.source, style = MaterialTheme.typography.labelSmall, color = StudioPalette.ElectricCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(ev.message, style = MaterialTheme.typography.bodySmall, color = StudioPalette.TextMain, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    item {
        Text(
            text = "Propuestas de Reparación Guardadas (${savedRepairs.size})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StudioPalette.ElectricCyan
        )
    }

    items(savedRepairs, key = { "rep_${it.id}" }) { repair ->
        val context = LocalContext.current
        val statusColor = when (repair.status) {
            "APPROVED", "APPLIED" -> StudioPalette.SuccessGreen
            "REJECTED" -> StudioPalette.DangerRed
            else -> StudioPalette.WarnAmber
        }
        StudioGlassCard(accent = statusColor) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudioTagBadge(text = repair.severity, color = statusColor)
                    StudioTagBadge(text = repair.status, color = StudioPalette.ElectricBlue)
                }
                Text(
                    text = repair.issueSummary,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = StudioPalette.TextMain
                )
                Text("Diagnóstico: ${repair.diagnosis}", style = MaterialTheme.typography.bodySmall, color = StudioPalette.TextMain)
                Text("Solución: ${repair.proposedSolution}", style = MaterialTheme.typography.bodySmall, color = StudioPalette.ElectricCyan)

                if (repair.proposedCodePatch.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StudioPalette.BgObsidian,
                        border = BorderStroke(1.dp, StudioPalette.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = repair.proposedCodePatch,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = StudioPalette.TextMain,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Parche VEXORA IA", repair.proposedCodePatch))
                            Toast.makeText(context, "Parche copiado al portapapeles", Toast.LENGTH_SHORT).show()
                        },
                        border = BorderStroke(1.dp, StudioPalette.BorderSubtle),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioPalette.ElectricCyan)
                        Spacer(Modifier.width(6.dp))
                        Text("Copiar parche", color = StudioPalette.ElectricCyan)
                    }
                }

                if (repair.status == "PENDING") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onUpdateRepairStatus(repair.id, "APPROVED") },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.SuccessGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = StudioPalette.BgObsidian, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Aprobar", color = StudioPalette.BgObsidian)
                        }
                        OutlinedButton(
                            onClick = { onUpdateRepairStatus(repair.id, "REJECTED") },
                            border = BorderStroke(1.dp, StudioPalette.DangerRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = StudioPalette.DangerRed, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Rechazar", color = StudioPalette.DangerRed)
                        }
                    }
                } else if (repair.reviewedByEmail.isNotBlank()) {
                    Text(
                        text = "Revisado por: ${repair.reviewedByEmail}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioPalette.TextMuted
                    )
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun EditorToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = StudioPalette.TextMain)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
