package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoSizeSelectActual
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.VexoraUiState
import com.example.ui.components.VexoraAmbientGlowBackdrop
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
import java.util.UUID

private enum class AdminSectionTab(val labelEs: String, val icon: ImageVector, val itemType: String?) {
    CHANNELS("Canales", Icons.Filled.LiveTv, "CHANNEL"),
    CATEGORIES("Categorías", Icons.Filled.Category, "CATEGORY"),
    MOVIES("Películas", Icons.Filled.Movie, "MOVIE"),
    SERIES("Series / Ep.", Icons.Filled.Tv, "SERIES"),
    SPORTS("Deportes", Icons.Filled.SportsSoccer, "SPORT"),
    BANNERS("Banners", Icons.Filled.PhotoSizeSelectActual, null),
    ANNOUNCEMENTS("Noticias", Icons.Filled.Campaign, null),
    USERS("Usuarios", Icons.Filled.People, null)
}

@Composable
fun AdminPanelScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    isGuestMode: Boolean,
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
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(AdminSectionTab.CHANNELS) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("admin_panel_screen")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraViolet,
            secondaryGlow = VexoraCyan
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(1.dp, DividerSubtle)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextPrimary)
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Panel de Administrador",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                    Text(
                        text = if (uiState.isAdmin) {
                            "Autorizado • ${userEmail.orEmpty()}"
                        } else {
                            "Acceso protegido • Solo administradores"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.isAdmin) VexoraAmber else VexoraLiveRed,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (uiState.isAdmin) {
                    Button(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_add_item_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Publicar", color = ObsidianBg)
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
                        shape = RoundedCornerShape(20.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(1.2.dp, VexoraLiveRed.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_access_denied_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = VexoraLiveRed,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Acceso Restringido",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Solo las cuentas autorizadas de administrador pueden publicar, editar o eliminar canales, películas, series, deportes, banners, anuncios o permisos en Vexora TV.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            if (isGuestMode) {
                                Button(
                                    onClick = onConnectGoogle,
                                    colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan)
                                ) {
                                    Text("Iniciar sesión con Google", color = ObsidianBg)
                                }
                            } else {
                                OutlinedButton(onClick = onBackClick, border = BorderStroke(1.dp, DividerSubtle)) {
                                    Text("Volver a la app", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AdminSectionTab.entries, key = { it.name }) { tab ->
                        val selected = selectedTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTab = tab },
                            leadingIcon = {
                                Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(tab.labelEs) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VexoraViolet,
                                selectedLabelColor = TextPrimary,
                                selectedLeadingIconColor = VexoraCyan,
                                containerColor = ObsidianSurfaceElevated,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        AdminSectionTab.BANNERS -> {
                            items(uiState.banners, key = { "adm_b_${it.id}" }) { banner ->
                                AdminRowCard(
                                    title = banner.title,
                                    subtitle = "${banner.badgeText} • ${banner.subtitle}",
                                    tag = banner.targetType,
                                    onDelete = { onDeleteBanner(banner.id) }
                                )
                            }
                        }
                        AdminSectionTab.ANNOUNCEMENTS -> {
                            items(uiState.announcements, key = { "adm_a_${it.id}" }) { ann ->
                                AdminRowCard(
                                    title = ann.title,
                                    subtitle = ann.body,
                                    tag = if (ann.pinned) "${ann.category} • FIJADO" else ann.category,
                                    onDelete = { onDeleteAnnouncement(ann.id) }
                                )
                            }
                        }
                        AdminSectionTab.USERS -> {
                            if (uiState.managedUsers.isEmpty()) {
                                item {
                                    AdminEmptyHint("No hay roles adicionales registrados. Usa 'Publicar' para asignar permisos.")
                                }
                            } else {
                                items(uiState.managedUsers, key = { "adm_u_${it.userId}" }) { user ->
                                    AdminRowCard(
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
                                    AdminSectionTab.SERIES -> item.itemType == "SERIES" || item.itemType == "EPISODE"
                                    else -> item.itemType == selectedTab.itemType
                                }
                            }
                            if (matchingItems.isEmpty()) {
                                item {
                                    AdminEmptyHint("Sin elementos publicados en ${selectedTab.labelEs}. Pulsa 'Publicar' para agregar contenido autorizado en tiempo real.")
                                }
                            } else {
                                items(matchingItems, key = { "adm_c_${it.id}" }) { item ->
                                    AdminRowCard(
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
        }
    }

    if (showCreateDialog && uiState.isAdmin) {
        AdminCreateDialog(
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
private fun AdminRowCard(
    title: String,
    subtitle: String,
    tag: String,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(1.dp, DividerSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(6.dp), color = VexoraViolet.copy(alpha = 0.25f)) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = VexoraLiveRed)
            }
        }
    }
}

@Composable
private fun AdminEmptyHint(text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(1.dp, DividerSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(18.dp)
        )
    }
}

@Composable
private fun AdminCreateDialog(
    tab: AdminSectionTab,
    onDismiss: () -> Unit,
    onSubmitCatalog: (String, String, String, String, String, String, Long, Long, String, String, String) -> Unit,
    onSubmitBanner: (String, String, String, String, String, String) -> Unit,
    onSubmitAnnouncement: (String, String, String, Boolean) -> Unit,
    onSubmitUserRole: (String, String, String, String, Boolean, Boolean, Boolean) -> Unit
) {
    var field1 by remember { mutableStateOf("") }
    var field2 by remember { mutableStateOf("") }
    var field3 by remember { mutableStateOf(if (tab == AdminSectionTab.SPORTS) "LALIGA" else if (tab == AdminSectionTab.MOVIES) "MOVIES" else "ENTERTAINMENT") }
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
        containerColor = ObsidianSurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = VexoraCyan)
                Text("Publicar en ${tab.labelEs}", color = TextPrimary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (tab) {
                    AdminSectionTab.BANNERS -> {
                        OutlinedTextField(value = field1, onValueChange = { field1 = it }, label = { Text("Título del banner") }, singleLine = true)
                        OutlinedTextField(value = field2, onValueChange = { field2 = it }, label = { Text("Subtítulo") }, singleLine = true)
                        OutlinedTextField(value = field3, onValueChange = { field3 = it }, label = { Text("Etiqueta (ej. ULTRA PRO)") }, singleLine = true)
                        OutlinedTextField(value = field4, onValueChange = { field4 = it }, label = { Text("URL de imagen (https://...)") }, singleLine = true)
                    }
                    AdminSectionTab.ANNOUNCEMENTS -> {
                        OutlinedTextField(value = field1, onValueChange = { field1 = it }, label = { Text("Título del anuncio") }, singleLine = true)
                        OutlinedTextField(value = field2, onValueChange = { field2 = it }, label = { Text("Mensaje") })
                        OutlinedTextField(value = field3, onValueChange = { field3 = it }, label = { Text("Categoría (NOVEDAD/DEPORTES)") }, singleLine = true)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Fijar en Inicio", color = TextPrimary)
                            Switch(checked = boolFlag1, onCheckedChange = { boolFlag1 = it })
                        }
                    }
                    AdminSectionTab.USERS -> {
                        OutlinedTextField(value = field1, onValueChange = { field1 = it }, label = { Text("UID de Firebase Auth") }, singleLine = true)
                        OutlinedTextField(value = field2, onValueChange = { field2 = it }, label = { Text("Correo electrónico") }, singleLine = true)
                        OutlinedTextField(value = field3, onValueChange = { field3 = it }, label = { Text("Rol (USER / MODERATOR / ADMIN)") }, singleLine = true)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Gestionar catálogo", color = TextPrimary)
                            Switch(checked = boolFlag1, onCheckedChange = { boolFlag1 = it })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Suspendido", color = VexoraLiveRed)
                            Switch(checked = boolFlag2, onCheckedChange = { boolFlag2 = it })
                        }
                    }
                    else -> {
                        if (tab == AdminSectionTab.SERIES) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("¿Agregar Episodio a serie existente?", color = TextPrimary, style = MaterialTheme.typography.labelMedium)
                                Switch(checked = isEpisodeMode, onCheckedChange = { isEpisodeMode = it })
                            }
                        }
                        OutlinedTextField(value = field1, onValueChange = { field1 = it }, label = { Text("Título") }, singleLine = true)
                        OutlinedTextField(value = field2, onValueChange = { field2 = it }, label = { Text("Descripción / Sinopsis") }, singleLine = true)
                        OutlinedTextField(value = field3, onValueChange = { field3 = it }, label = { Text("Categoría / Género / Liga") }, singleLine = true)
                        if (tab != AdminSectionTab.CATEGORIES) {
                            OutlinedTextField(value = field4, onValueChange = { field4 = it }, label = { Text("URL autorizada (https://...)") }, singleLine = true)
                        }
                        OutlinedTextField(value = field5, onValueChange = { field5 = it }, label = { Text(if (tab == AdminSectionTab.SPORTS) "Horario (ej. Hoy 14:00)" else "URL portada/logo (opcional)") }, singleLine = true)
                        if (tab == AdminSectionTab.SERIES && isEpisodeMode) {
                            OutlinedTextField(value = parentSeriesId, onValueChange = { parentSeriesId = it }, label = { Text("ID Serie Padre (ej. ser_...)") }, singleLine = true)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = seasonStr, onValueChange = { seasonStr = it }, label = { Text("Temp.") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = episodeStr, onValueChange = { episodeStr = it }, label = { Text("Ep.") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                        }
                    }
                }
                if (validationError != null) {
                    Text(validationError ?: "", color = VexoraLiveRed, style = MaterialTheme.typography.labelSmall)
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
                        AdminSectionTab.BANNERS -> onSubmitBanner(field1.trim(), field2.trim(), field3.trim().ifBlank { "VIP" }, "Ver Ahora", "SERIES", field4.trim())
                        AdminSectionTab.ANNOUNCEMENTS -> onSubmitAnnouncement(field1.trim(), field2.trim().ifBlank { field1.trim() }, field3.trim().ifBlank { "NOVEDAD" }, boolFlag1)
                        AdminSectionTab.USERS -> {
                            if (field2.isBlank()) {
                                validationError = "Ingresa el correo del usuario."
                                return@Button
                            }
                            onSubmitUserRole(field1.trim(), field2.trim(), field2.trim().substringBefore("@"), field3.trim().ifBlank { "USER" }, boolFlag1, boolFlag1, boolFlag2)
                        }
                        else -> {
                            val type = if (tab == AdminSectionTab.SERIES && isEpisodeMode) "EPISODE" else (tab.itemType ?: "CHANNEL")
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
                                if (tab == AdminSectionTab.SPORTS) "" else field5.trim(),
                                seasonStr.toLongOrNull() ?: 1L,
                                episodeStr.toLongOrNull() ?: 1L,
                                parentSeriesId.trim(),
                                "Vexora",
                                if (tab == AdminSectionTab.SPORTS) field5.trim() else ""
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan)
            ) {
                Text("Guardar", color = ObsidianBg)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}
