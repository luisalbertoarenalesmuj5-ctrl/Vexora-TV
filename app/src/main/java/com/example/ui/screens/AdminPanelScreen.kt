package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoSizeSelectActual
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminBootstrapConfig
import com.example.studio.CloudStudioBackup
import com.example.studio.CloudStudioConfig
import com.example.studio.StudioUiState
import com.example.ui.VexoraUiState
import com.example.ui.studio.PublishReleaseDialog
import com.example.ui.studio.ReleasePublishDraft
import com.example.ui.studio.StudioPalette
import com.example.ui.studio.StudioTagBadge
import com.example.ui.studio.studioAiRepairItems
import com.example.ui.studio.studioAuditLogItems
import com.example.ui.studio.studioDashboardItems
import com.example.ui.studio.studioEditorItems
import com.example.ui.studio.studioReleasesItems
import com.example.ui.studio.studioSecurityItems
import java.util.UUID

private enum class StudioTab(
    val labelEs: String,
    val shortLabel: String,
    val icon: ImageVector,
    val itemType: String?,
    val supportsCreateDialog: Boolean
) {
    DASHBOARD("Estadísticas", "Stats", Icons.Filled.Dashboard, null, false),
    EDITOR("Editor TV", "Editor", Icons.Filled.Edit, null, false),
    AI_REPAIR("Reparador IA", "IA", Icons.Filled.AutoAwesome, null, false),
    RELEASES("Versiones", "APK", Icons.Filled.NewReleases, null, false),
    CHANNELS("Canales IPTV", "IPTV", Icons.Filled.LiveTv, "CHANNEL", true),
    MOVIES("Películas", "Cine", Icons.Filled.Movie, "MOVIE", true),
    SERIES("Series / Ep.", "Series", Icons.Filled.Tv, "SERIES", true),
    CATEGORIES("Categorías", "Cat.", Icons.Filled.Category, "CATEGORY", true),
    SPORTS("Deportes", "Sport", Icons.Filled.SportsSoccer, "SPORT", true),
    BANNERS("Banners", "Hero", Icons.Filled.PhotoSizeSelectActual, null, true),
    ANNOUNCEMENTS("Noticias", "Avisos", Icons.Filled.Campaign, null, true),
    USERS("Usuarios", "Users", Icons.Filled.People, null, true),
    ACTIVITY("Actividad", "Logs", Icons.Filled.History, null, false),
    SECURITY("Seguridad", "Shield", Icons.Filled.Security, null, false)
}

@Composable
fun AdminPanelScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    isGuestMode: Boolean,
    studioState: StudioUiState = StudioUiState(),
    onBackClick: () -> Unit,
    onConnectGoogle: () -> Unit,
    onSaveCatalogItem: (
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        categoryOrGenre: String,
        streamUrl: String,
        imageUrl: String,
        seasonNumber: Long,
        episodeNumber: Long,
        parentSeriesId: String,
        competitionOrCountry: String,
        scheduleLabel: String
    ) -> Unit,
    onDeleteCatalogItem: (String) -> Unit,
    onSaveBanner: (id: String, title: String, subtitle: String, badge: String, cta: String, targetType: String, imageUrl: String) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveAnnouncement: (id: String, title: String, body: String, category: String, pinned: Boolean) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onSaveUserRole: (uid: String, email: String, name: String, role: String, canCatalog: Boolean, canSports: Boolean, suspended: Boolean) -> Unit,
    onDeleteUserRole: (String) -> Unit,
    onSaveStudioConfig: (CloudStudioConfig, String) -> Unit = { _, _ -> },
    onCreateStudioBackup: (String) -> Unit = {},
    onRestoreStudioBackup: (CloudStudioBackup) -> Unit = {},
    onDeleteStudioBackup: (String) -> Unit = {},
    onAnalyzeWithAi: (String) -> Unit = {},
    onClearDiagnostics: () -> Unit = {},
    onUpdateAiRepairStatus: (String, String) -> Unit = { _, _ -> },
    onPublishRelease: (ReleasePublishDraft) -> Unit = {},
    onDeleteRelease: (String) -> Unit = {},
    onRunSecurityAuditLog: () -> Unit = {},
    onDismissStudioStatus: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(StudioTab.DASHBOARD) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showPublishReleaseDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(StudioPalette.BgObsidian)
            .testTag("admin_panel_screen")
    ) {
        val isWideScreen = maxWidth >= 700.dp

        // Obsidian + Purple + Electric Blue ambient glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            StudioPalette.StudioPurple.copy(alpha = 0.22f),
                            StudioPalette.ElectricBlue.copy(alpha = 0.12f),
                            StudioPalette.BgObsidian
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Header
            Surface(
                color = StudioPalette.SurfaceDark.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, StudioPalette.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = StudioPalette.SurfaceElevated,
                        border = BorderStroke(1.dp, StudioPalette.BorderSubtle)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("admin_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = StudioPalette.TextMain
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "VEXORA TV STUDIO",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = StudioPalette.TextMain,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (uiState.isAdmin) {
                                StudioTagBadge(text = "PRO", color = StudioPalette.ElectricCyan)
                            }
                        }
                        Text(
                            text = if (uiState.isAdmin) {
                                "Acceso total igualitario • ${userEmail.orEmpty()}"
                            } else {
                                "Área privada • Exclusivo 2 administradores oficiales"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.isAdmin) StudioPalette.ElectricCyan else StudioPalette.DangerRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (uiState.isAdmin) {
                        when {
                            selectedTab == StudioTab.RELEASES -> {
                                Button(
                                    onClick = { showPublishReleaseDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.ElectricBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_add_item_button")
                                ) {
                                    Icon(Icons.Filled.NewReleases, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Publicar", maxLines = 1)
                                }
                            }
                            selectedTab.supportsCreateDialog -> {
                                Button(
                                    onClick = { showCreateDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.StudioPurple),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_add_item_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Nuevo", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Status toast strip
            if (!studioState.statusMessage.isNullOrBlank()) {
                Surface(
                    color = StudioPalette.ElectricBlue.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, StudioPalette.ElectricCyan.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = studioState.statusMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioPalette.TextMain,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissStudioStatus) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Cerrar aviso",
                                tint = StudioPalette.ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (!uiState.isAdmin) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StudioPalette.SurfaceElevated,
                        border = BorderStroke(1.4.dp, StudioPalette.DangerRed.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_access_denied_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = StudioPalette.DangerRed.copy(alpha = 0.16f),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = StudioPalette.DangerRed,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Acceso Restringido",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                color = StudioPalette.TextMain
                            )
                            Text(
                                text = "VEXORA TV STUDIO es exclusivo para los dos administradores oficiales con permisos iguales:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StudioPalette.TextMuted,
                                textAlign = TextAlign.Center
                            )
                            AdminBootstrapConfig.OFFICIAL_ADMIN_DISPLAY_LIST.forEach { email ->
                                StudioTagBadge(text = email, color = StudioPalette.ElectricCyan)
                            }
                            Text(
                                text = "La verificación es obligatoria mediante Google Sign-In y reglas del servidor Firestore.",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioPalette.TextMuted,
                                textAlign = TextAlign.Center
                            )
                            if (isGuestMode) {
                                Button(
                                    onClick = onConnectGoogle,
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.ElectricBlue),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Iniciar sesión con Google", color = Color.White)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onBackClick,
                                    border = BorderStroke(1.dp, StudioPalette.BorderSubtle),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Volver a Vexora TV", color = StudioPalette.TextMain)
                                }
                            }
                        }
                    }
                }
            } else {
                val contentList: @Composable (Modifier) -> Unit = { listMod ->
                    LazyColumn(
                        modifier = listMod,
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (selectedTab) {
                            StudioTab.DASHBOARD -> studioDashboardItems(
                                uiState = uiState,
                                studioConfig = studioState.config,
                                backups = studioState.backups,
                                releases = studioState.appReleases,
                                diagnosticsCount = studioState.diagnosticEvents.size,
                                onQuickNavigateEditor = { selectedTab = StudioTab.EDITOR },
                                onQuickNavigateAi = { selectedTab = StudioTab.AI_REPAIR },
                                onQuickNavigateReleases = { selectedTab = StudioTab.RELEASES }
                            )
                            StudioTab.EDITOR -> studioEditorItems(
                                currentConfig = studioState.config,
                                backups = studioState.backups,
                                onSaveConfig = onSaveStudioConfig,
                                onCreateBackup = onCreateStudioBackup,
                                onRestoreBackup = onRestoreStudioBackup,
                                onDeleteBackup = onDeleteStudioBackup
                            )
                            StudioTab.AI_REPAIR -> studioAiRepairItems(
                                diagnosticEvents = studioState.diagnosticEvents,
                                savedRepairs = studioState.aiRepairs,
                                isAnalyzing = studioState.isAnalyzingAi,
                                lastAiError = studioState.lastAiError,
                                onAnalyzeIssue = onAnalyzeWithAi,
                                onClearDiagnostics = onClearDiagnostics,
                                onUpdateRepairStatus = onUpdateAiRepairStatus
                            )
                            StudioTab.RELEASES -> studioReleasesItems(
                                releases = studioState.appReleases,
                                studioConfig = studioState.config,
                                diagnosticEvents = studioState.diagnosticEvents,
                                aiRepairs = studioState.aiRepairs,
                                onOpenPublishDialog = { showPublishReleaseDialog = true },
                                onDeleteRelease = onDeleteRelease
                            )
                            StudioTab.ACTIVITY -> studioAuditLogItems(auditLogs = studioState.auditLogs)
                            StudioTab.SECURITY -> studioSecurityItems(
                                userEmail = userEmail,
                                backupsCount = studioState.backups.size,
                                onRunSecurityAuditLog = onRunSecurityAuditLog
                            )
                            StudioTab.BANNERS -> {
                                if (uiState.banners.isEmpty()) {
                                    item { StudioEmptyHint("Sin banners personalizados. Pulsa 'Nuevo' para publicar.") }
                                } else {
                                    items(uiState.banners, key = { "adm_b_${it.id}" }) { banner ->
                                        StudioRowCard(
                                            title = banner.title,
                                            subtitle = "${banner.badgeText} • ${banner.subtitle}",
                                            tag = banner.targetType,
                                            onDelete = { onDeleteBanner(banner.id) }
                                        )
                                    }
                                }
                            }
                            StudioTab.ANNOUNCEMENTS -> {
                                if (uiState.announcements.isEmpty()) {
                                    item { StudioEmptyHint("Sin noticias publicadas. Pulsa 'Nuevo' para publicar un aviso.") }
                                } else {
                                    items(uiState.announcements, key = { "adm_a_${it.id}" }) { ann ->
                                        StudioRowCard(
                                            title = ann.title,
                                            subtitle = ann.body,
                                            tag = if (ann.pinned) "${ann.category} • FIJADO" else ann.category,
                                            onDelete = { onDeleteAnnouncement(ann.id) }
                                        )
                                    }
                                }
                            }
                            StudioTab.USERS -> {
                                if (uiState.managedUsers.isEmpty()) {
                                    item { StudioEmptyHint("No hay roles adicionales registrados. Pulsa 'Nuevo' para asignar permisos.") }
                                } else {
                                    items(uiState.managedUsers, key = { "adm_u_${it.userId}" }) { user ->
                                        StudioRowCard(
                                            title = "${user.displayName.ifBlank { user.email }} (${user.role})",
                                            subtitle = "Catálogo=${user.canManageCatalog} • Deportes=${user.canManageSports} • Suspendido=${user.suspended}",
                                            tag = user.userId.take(10),
                                            onDelete = { onDeleteUserRole(user.userId) }
                                        )
                                    }
                                }
                            }
                            else -> {
                                val matchingItems = uiState.adminCatalogItems.filter { item ->
                                    when (selectedTab) {
                                        StudioTab.SERIES -> item.itemType == "SERIES" || item.itemType == "EPISODE"
                                        else -> item.itemType == selectedTab.itemType
                                    }
                                }
                                if (matchingItems.isEmpty()) {
                                    item {
                                        StudioEmptyHint("Sin elementos publicados en ${selectedTab.labelEs}. Pulsa 'Nuevo' para agregar contenido autorizado en tiempo real.")
                                    }
                                } else {
                                    items(matchingItems, key = { "adm_c_${it.id}" }) { item ->
                                        StudioRowCard(
                                            title = item.title,
                                            subtitle = "${item.categoryOrGenre} • ${item.streamUrl}",
                                            tag = item.itemType,
                                            onDelete = { onDeleteCatalogItem(item.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isWideScreen) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = StudioPalette.SurfaceDark,
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                        ) {
                            StudioTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { selectedTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tab.labelEs) },
                                    label = { Text(tab.shortLabel, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = StudioPalette.ElectricCyan,
                                        selectedTextColor = StudioPalette.ElectricCyan,
                                        indicatorColor = StudioPalette.StudioPurple.copy(alpha = 0.35f),
                                        unselectedIconColor = StudioPalette.TextMuted,
                                        unselectedTextColor = StudioPalette.TextMuted
                                    ),
                                    modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                        contentList(Modifier.weight(1f).fillMaxHeight())
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(StudioTab.entries, key = { it.name }) { tab ->
                            val selected = selectedTab == tab
                            FilterChip(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                leadingIcon = {
                                    Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(tab.labelEs) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioPalette.StudioPurple,
                                    selectedLabelColor = StudioPalette.TextMain,
                                    selectedLeadingIconColor = StudioPalette.ElectricCyan,
                                    containerColor = StudioPalette.SurfaceElevated,
                                    labelColor = StudioPalette.TextMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = StudioPalette.BorderSubtle,
                                    selectedBorderColor = StudioPalette.ElectricCyan
                                ),
                                modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                    contentList(Modifier.weight(1f).fillMaxWidth())
                }
            }
        }
    }

    if (showPublishReleaseDialog && uiState.isAdmin) {
        PublishReleaseDialog(
            onDismiss = { showPublishReleaseDialog = false },
            onConfirmPublish = { draft ->
                onPublishRelease(draft)
                showPublishReleaseDialog = false
            }
        )
    }

    if (showCreateDialog && uiState.isAdmin && selectedTab.supportsCreateDialog) {
        StudioCatalogCreateDialog(
            tab = selectedTab,
            onDismiss = { showCreateDialog = false },
            onSubmitCatalog = { itemType, title, subtitle, category, streamUrl, imageUrl, season, episode, parentId, comp, sched ->
                val id = "${itemType.lowercase()}_${UUID.randomUUID().toString().take(8)}"
                onSaveCatalogItem(id, itemType, title, subtitle, category, streamUrl, imageUrl, season, episode, parentId, comp, sched)
                showCreateDialog = false
            },
            onSubmitBanner = { title, subtitle, badge, cta, targetType, imageUrl ->
                val id = "banner_${UUID.randomUUID().toString().take(8)}"
                onSaveBanner(id, title, subtitle, badge, cta, targetType, imageUrl)
                showCreateDialog = false
            },
            onSubmitAnnouncement = { title, body, category, pinned ->
                val id = "ann_${UUID.randomUUID().toString().take(8)}"
                onSaveAnnouncement(id, title, body, category, pinned)
                showCreateDialog = false
            },
            onSubmitUserRole = { uid, email, name, role, canCatalog, canSports, suspended ->
                onSaveUserRole(uid, email, name, role, canCatalog, canSports, suspended)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun StudioRowCard(
    title: String,
    subtitle: String,
    tag: String,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioPalette.SurfaceElevated,
        border = BorderStroke(1.dp, StudioPalette.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StudioTagBadge(text = tag, color = StudioPalette.ElectricCyan)
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = StudioPalette.TextMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioPalette.TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = StudioPalette.DangerRed)
            }
        }
    }
}

@Composable
private fun StudioEmptyHint(text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioPalette.SurfaceElevated,
        border = BorderStroke(1.dp, StudioPalette.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = StudioPalette.TextMuted,
            modifier = Modifier.padding(18.dp)
        )
    }
}

@Composable
private fun StudioCatalogCreateDialog(
    tab: StudioTab,
    onDismiss: () -> Unit,
    onSubmitCatalog: (String, String, String, String, String, String, Long, Long, String, String, String) -> Unit,
    onSubmitBanner: (String, String, String, String, String, String) -> Unit,
    onSubmitAnnouncement: (String, String, String, Boolean) -> Unit,
    onSubmitUserRole: (String, String, String, String, Boolean, Boolean, Boolean) -> Unit
) {
    var field1 by remember { mutableStateOf("") }
    var field2 by remember { mutableStateOf("") }
    var field3 by remember { mutableStateOf(if (tab == StudioTab.SPORTS) "LALIGA" else if (tab == StudioTab.MOVIES) "MOVIES" else "ENTERTAINMENT") }
    var field4 by remember { mutableStateOf("") }
    var field5 by remember { mutableStateOf("") }
    var seasonStr by remember { mutableStateOf("1") }
    var episodeStr by remember { mutableStateOf("1") }
    var parentSeriesId by remember { mutableStateOf("") }
    var isEpisodeMode by remember { mutableStateOf(false) }
    var boolFlag1 by remember { mutableStateOf(true) }
    var boolFlag2 by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioPalette.SurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = StudioPalette.ElectricCyan)
                Text("Publicar en ${tab.labelEs}", color = StudioPalette.TextMain)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (tab) {
                    StudioTab.BANNERS -> {
                        OutlinedTextField(value = field1, onValueChange = { field1 = it }, label = { Text("Título del banner") }, singleLine = true)
                        OutlinedTextField(value = field2, onValueChange = { field2 = it }, label = { Text("Subtítulo") }, singleLine = true)
                        OutlinedTextField(value = field3, onValueChange = { field3 = it }, label = { Text("Etiqueta (ej. ULTRA PRO)") }, singleLine = true)
                        OutlinedTextField(value = field4, onValueChange = { field4 = it }, label = { Text("URL de imagen (https://...)") }, singleLine = true)
                    }
                    StudioTab.ANNOUNCEMENTS -> {
                        OutlinedTextField(value = field1, onValueChange = { field1 = it }, label = { Text("Título del anuncio") }, singleLine = true)
                        OutlinedTextField(value = field2, onValueChange = { field2 = it }, label = { Text("Mensaje") })
                        OutlinedTextField(value = field3, onValueChange = { field3 = it }, label = { Text("Categoría (NOVEDAD/DEPORTES)") }, singleLine = true)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Fijar en Inicio", color = StudioPalette.TextMain)
                            Switch(checked = boolFlag1, onCheckedChange = { boolFlag1 = it })
                        }
                    }
                    StudioTab.USERS -> {
                        OutlinedTextField(value = field1, onValueChange = { field1 = it }, label = { Text("UID de Firebase Auth") }, singleLine = true)
                        OutlinedTextField(value = field2, onValueChange = { field2 = it }, label = { Text("Correo electrónico") }, singleLine = true)
                        OutlinedTextField(value = field3, onValueChange = { field3 = it }, label = { Text("Rol (USER / MODERATOR / ADMIN)") }, singleLine = true)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Gestionar catálogo", color = StudioPalette.TextMain)
                            Switch(checked = boolFlag1, onCheckedChange = { boolFlag1 = it })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Suspendido", color = StudioPalette.DangerRed)
                            Switch(checked = boolFlag2, onCheckedChange = { boolFlag2 = it })
                        }
                    }
                    else -> {
                        if (tab == StudioTab.SERIES) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("¿Agregar Episodio a serie existente?", color = StudioPalette.TextMain, style = MaterialTheme.typography.labelMedium)
                                Switch(checked = isEpisodeMode, onCheckedChange = { isEpisodeMode = it })
                            }
                        }
                        OutlinedTextField(value = field1, onValueChange = { field1 = it }, label = { Text("Título") }, singleLine = true)
                        OutlinedTextField(value = field2, onValueChange = { field2 = it }, label = { Text("Descripción / Sinopsis") }, singleLine = true)
                        OutlinedTextField(value = field3, onValueChange = { field3 = it }, label = { Text("Categoría / Género / Liga") }, singleLine = true)
                        if (tab != StudioTab.CATEGORIES) {
                            OutlinedTextField(value = field4, onValueChange = { field4 = it }, label = { Text("URL autorizada (https://...)") }, singleLine = true)
                        }
                        OutlinedTextField(value = field5, onValueChange = { field5 = it }, label = { Text(if (tab == StudioTab.SPORTS) "Horario (ej. Hoy 14:00)" else "URL portada/logo (opcional)") }, singleLine = true)
                        if (tab == StudioTab.SERIES && isEpisodeMode) {
                            OutlinedTextField(value = parentSeriesId, onValueChange = { parentSeriesId = it }, label = { Text("ID Serie Padre (ej. ser_...)") }, singleLine = true)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = seasonStr, onValueChange = { seasonStr = it }, label = { Text("Temp.") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = episodeStr, onValueChange = { episodeStr = it }, label = { Text("Ep.") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                        }
                    }
                }
                if (validationError != null) {
                    Text(validationError.orEmpty(), color = StudioPalette.DangerRed, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (field1.isBlank()) {
                        validationError = "Ingresa un título o identificador válido."
                        return@Button
                    }
                    when (tab) {
                        StudioTab.BANNERS -> onSubmitBanner(field1.trim(), field2.trim(), field3.trim().ifBlank { "VIP" }, "Ver Ahora", "SERIES", field4.trim())
                        StudioTab.ANNOUNCEMENTS -> onSubmitAnnouncement(field1.trim(), field2.trim().ifBlank { field1.trim() }, field3.trim().ifBlank { "NOVEDAD" }, boolFlag1)
                        StudioTab.USERS -> {
                            if (field2.isBlank()) {
                                validationError = "Ingresa el correo del usuario."
                                return@Button
                            }
                            onSubmitUserRole(field1.trim(), field2.trim(), field2.trim().substringBefore("@"), field3.trim().ifBlank { "USER" }, boolFlag1, boolFlag1, boolFlag2)
                        }
                        else -> {
                            val type = if (tab == StudioTab.SERIES && isEpisodeMode) "EPISODE" else (tab.itemType ?: "CHANNEL")
                            val urlClean = field4.trim()
                            if (type != "CATEGORY" && type != "SPORT" && !urlClean.startsWith("http://") && !urlClean.startsWith("https://")) {
                                validationError = "Usa una URL de transmisión autorizada (http:// o https://)."
                                return@Button
                            }
                            onSubmitCatalog(
                                type,
                                field1.trim(),
                                field2.trim().ifBlank { field1.trim() },
                                field3.trim(),
                                urlClean,
                                if (tab == StudioTab.SPORTS) "" else field5.trim(),
                                seasonStr.toLongOrNull() ?: 1L,
                                episodeStr.toLongOrNull() ?: 1L,
                                parentSeriesId.trim(),
                                "Vexora",
                                if (tab == StudioTab.SPORTS) field5.trim() else ""
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioPalette.ElectricBlue)
            ) {
                Text("Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = StudioPalette.TextMuted)
            }
        }
    )
}
