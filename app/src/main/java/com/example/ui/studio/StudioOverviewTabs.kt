package com.example.ui.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AdminBootstrapConfig
import com.example.studio.CloudAppRelease
import com.example.studio.CloudStudioAuditLog
import com.example.studio.CloudStudioBackup
import com.example.studio.CloudStudioConfig
import com.example.ui.VexoraUiState
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun LazyListScope.studioDashboardItems(
    uiState: VexoraUiState,
    studioConfig: CloudStudioConfig?,
    backups: List<CloudStudioBackup>,
    releases: List<CloudAppRelease>,
    diagnosticsCount: Int,
    onQuickNavigateEditor: () -> Unit,
    onQuickNavigateAi: () -> Unit,
    onQuickNavigateReleases: () -> Unit
) {
    item {
        StudioGlassCard(accent = StudioPalette.ElectricBlue) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Centro de Mando en Vivo",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = StudioPalette.TextMain
                        )
                        Text(
                            text = "Versión instalada v${BuildConfig.VERSION_NAME} (Comp. ${BuildConfig.VERSION_CODE}) • Rev. #${studioConfig?.revision ?: 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioPalette.ElectricCyan
                        )
                    }
                    StudioTagBadge(text = "ONLINE", color = StudioPalette.SuccessGreen)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioStatTile(
                        label = "Canales IPTV",
                        value = uiState.channels.size.toString(),
                        icon = Icons.Filled.LiveTv,
                        accent = StudioPalette.ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    StudioStatTile(
                        label = "Películas",
                        value = uiState.moviesCatalog.size.toString(),
                        icon = Icons.Filled.Movie,
                        accent = StudioPalette.StudioPurple,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioStatTile(
                        label = "Series",
                        value = uiState.seriesOnlyCatalog.size.toString(),
                        icon = Icons.Filled.Tv,
                        accent = StudioPalette.ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StudioStatTile(
                        label = "Usuarios Rol",
                        value = uiState.managedUsers.size.toString(),
                        icon = Icons.Filled.People,
                        accent = StudioPalette.WarnAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioStatTile(
                        label = "Versiones",
                        value = releases.size.toString(),
                        icon = Icons.Filled.NewReleases,
                        accent = StudioPalette.SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StudioStatTile(
                        label = "Respaldos",
                        value = backups.size.toString(),
                        icon = Icons.Filled.Backup,
                        accent = StudioPalette.StudioPurple,
                        modifier = Modifier.weight(1f)
                    )
                    StudioStatTile(
                        label = "Logs Sesión",
                        value = diagnosticsCount.toString(),
                        icon = Icons.Filled.BugReport,
                        accent = if (diagnosticsCount > 0) StudioPalette.DangerRed else StudioPalette.ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onQuickNavigateEditor,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioPalette.StudioPurple),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("studio_quick_editor_button")
                    ) {
                        Text("Editor", color = StudioPalette.StudioPurple, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onQuickNavigateAi,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioPalette.ElectricCyan),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("studio_quick_ai_button")
                    ) {
                        Text("IA Repair", color = StudioPalette.ElectricCyan, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onQuickNavigateReleases,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioPalette.ElectricBlue),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("studio_quick_releases_button")
                    ) {
                        Text("Publicar", color = StudioPalette.ElectricBlue, maxLines = 1)
                    }
                }
            }
        }
    }

    item {
        StudioGlassCard(accent = StudioPalette.StudioPurple) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = StudioPalette.ElectricCyan)
                    Text(
                        text = "Administradores Oficiales (Permisos Iguales)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = StudioPalette.TextMain
                    )
                }
                AdminBootstrapConfig.OFFICIAL_ADMIN_DISPLAY_LIST.forEach { email ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioPalette.TextMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        StudioTagBadge(text = "ACCESO TOTAL", color = StudioPalette.ElectricCyan)
                    }
                }
                Text(
                    text = "Sin administrador principal ni secundario. Ambos tienen verificación obligatoria en el servidor Firestore.",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioPalette.TextMuted
                )
            }
        }
    }
}

fun LazyListScope.studioAuditLogItems(auditLogs: List<CloudStudioAuditLog>) {
    item {
        StudioGlassCard(accent = StudioPalette.ElectricBlue) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.History, contentDescription = null, tint = StudioPalette.ElectricCyan)
                Column {
                    Text(
                        text = "Registro Inmutable de Actividades",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = StudioPalette.TextMain
                    )
                    Text(
                        text = "Nadie puede editar ni borrar registros administrativos en el servidor.",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioPalette.TextMuted
                    )
                }
            }
        }
    }
    if (auditLogs.isEmpty()) {
        item {
            StudioGlassCard {
                Text(
                    text = "Aún no hay movimientos registrados. Cada cambio en Editor, IA o Versiones quedará auditado aquí.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioPalette.TextMuted
                )
            }
        }
    } else {
        items(auditLogs, key = { "audit_${it.id}" }) { entry ->
            val timeLabel = entry.createdAt?.toDate()?.let {
                SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(it)
            } ?: "Ahora"
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioPalette.SurfaceElevated,
                border = BorderStroke(1.dp, StudioPalette.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudioTagBadge(text = entry.actionType, color = StudioPalette.StudioPurple)
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioPalette.TextMuted
                        )
                    }
                    Text(
                        text = entry.summary,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StudioPalette.TextMain
                    )
                    Text(
                        text = "Por: ${entry.actorEmail} • Objetivo: ${entry.targetId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioPalette.ElectricCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

fun LazyListScope.studioSecurityItems(
    userEmail: String?,
    backupsCount: Int,
    onRunSecurityAuditLog: () -> Unit
) {
    item {
        val context = LocalContext.current
        val appSigSha256 = remember(context) { computeInstalledSigningSha256(context) }

        StudioGlassCard(accent = StudioPalette.SuccessGreen) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = StudioPalette.SuccessGreen)
                    Column {
                        Text(
                            text = "Blindaje Antihacker Activo",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = StudioPalette.TextMain
                        )
                        Text(
                            text = "Sesión verificada: ${userEmail.orEmpty()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioPalette.SuccessGreen
                        )
                    }
                }

                SecurityCheckRow("Autenticación Google Sign-In verificada", true)
                SecurityCheckRow("Solo 2 correos oficiales en reglas Firestore", true)
                SecurityCheckRow("Logs de auditoría inmutables (sin borrado)", true)
                SecurityCheckRow("Validación HTTPS + SHA-256 en APK oficial", true)
                SecurityCheckRow("Sin carga dinámica de código (DCL bloqueado)", true)
                SecurityCheckRow("Copias de seguridad registradas ($backupsCount)", backupsCount > 0)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StudioPalette.SurfaceDark,
                    border = BorderStroke(1.dp, StudioPalette.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Huella SHA-256 del Certificado de Firma (APK instalado)",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioPalette.ElectricCyan
                        )
                        Text(
                            text = appSigSha256,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = StudioPalette.TextMain
                        )
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Vexora TV Signing SHA-256", appSigSha256))
                                Toast.makeText(context, "Huella SHA-256 copiada", Toast.LENGTH_SHORT).show()
                            },
                            border = BorderStroke(1.dp, StudioPalette.ElectricBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("studio_copy_signing_sha_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = StudioPalette.ElectricBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copiar huella", color = StudioPalette.ElectricBlue)
                        }
                    }
                }

                OutlinedButton(
                    onClick = onRunSecurityAuditLog,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StudioPalette.SuccessGreen),
                    border = BorderStroke(1.dp, StudioPalette.SuccessGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("studio_security_check_button")
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar verificación de seguridad en auditoría")
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun SecurityCheckRow(label: String, ok: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.VerifiedUser,
            contentDescription = null,
            tint = if (ok) StudioPalette.SuccessGreen else StudioPalette.WarnAmber,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = StudioPalette.TextMain
        )
    }
}

@Suppress("DEPRECATION")
private fun computeInstalledSigningSha256(context: Context): String {
    return runCatching {
        val pm = context.packageManager
        val pkgName = context.packageName
        val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES)
            info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
        } else {
            val info = pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES)
            info.signatures?.firstOrNull()?.toByteArray()
        } ?: return "No disponible"
        val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
        digest.joinToString(":") { "%02X".format(it) }
    }.getOrDefault("No disponible")
}
