package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.AvatarPreset
import com.example.ui.VexoraUiState
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.components.VexoraTopBar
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

@Composable
fun ProfileScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    userDisplayName: String,
    userPhotoUrl: String?,
    isGuestMode: Boolean,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onSelectAvatarPreset: (String) -> Unit,
    onUpdateCustomAvatarUri: (String?) -> Unit,
    onUpdateLanguage: (String) -> Unit,
    onUpdateNotifications: (updates: Boolean, newReleases: Boolean, sports: Boolean) -> Unit,
    onSetParentalControl: (enabled: Boolean, rawPin: String?) -> Boolean,
    onUnlockParentalSession: (String) -> Boolean,
    onLockParentalSession: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onConnectGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onCountryClick: () -> Unit = {},
    onSettingsTopClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.personalization

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateCustomAvatarUri(uri.toString())
        }
    }

    var showPinSetupDialog by remember { mutableStateOf(false) }
    var showPinUnlockDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    val activePreset = remember(prefs.avatarPresetId) {
        AvatarPreset.entries.find { it.id == prefs.avatarPresetId } ?: AvatarPreset.VEXORA_CROWN
    }

    val effectiveAvatarUri = prefs.customAvatarUri?.takeIf { it.isNotBlank() } ?: userPhotoUrl

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("profile_screen")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraViolet,
            secondaryGlow = VexoraCyan
        )

        Column(modifier = Modifier.fillMaxSize()) {
            VexoraTopBar(
                onSearchClick = onSearchClick,
                onAccountClick = onAccountClick,
                userEmail = userEmail,
                userPhotoUrl = effectiveAvatarUri,
                selectedCountry = uiState.selectedCountry,
                onCountryClick = onCountryClick,
                onSettingsClick = onSettingsTopClick
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Profile Identity + Avatar Customizer Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        tonalElevation = 3.dp,
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(
                            1.1.dp,
                            Brush.linearGradient(
                                listOf(
                                    if (uiState.isAdmin) VexoraAmber.copy(alpha = 0.85f) else VexoraCyan.copy(alpha = 0.7f),
                                    androidx.compose.ui.graphics.Color.White.copy(alpha = 0.14f),
                                    VexoraViolet.copy(alpha = 0.7f)
                                )
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(VexoraViolet.copy(alpha = 0.22f), ObsidianSurfaceElevated)
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = ObsidianBg,
                                    border = BorderStroke(
                                        2.dp,
                                        Brush.linearGradient(listOf(VexoraCyan, VexoraViolet))
                                    ),
                                    modifier = Modifier.size(68.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (!effectiveAvatarUri.isNullOrBlank()) {
                                            val req = remember(effectiveAvatarUri, context) {
                                                ImageRequest.Builder(context)
                                                    .data(effectiveAvatarUri)
                                                    .size(160, 160)
                                                    .precision(Precision.INEXACT)
                                                    .bitmapConfig(Bitmap.Config.RGB_565)
                                                    .build()
                                            }
                                            AsyncImage(
                                                model = req,
                                                contentDescription = "Avatar de usuario",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = avatarIconFor(activePreset),
                                                contentDescription = activePreset.labelEs,
                                                tint = VexoraCyan,
                                                modifier = Modifier.size(34.dp)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isGuestMode) "Invitado Vexora TV" else userDisplayName.ifBlank { "Usuario Vexora TV" },
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (uiState.isAdmin) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = VexoraAmber.copy(alpha = 0.18f),
                                            border = BorderStroke(1.dp, VexoraAmber),
                                            modifier = Modifier.testTag("profile_admin_header_badge")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.AdminPanelSettings,
                                                    contentDescription = "Administrador oficial",
                                                    tint = VexoraAmber,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "ADMINISTRADOR OFICIAL",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = VexoraAmber
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (isGuestMode) "Perfil local en dispositivo" else userEmail.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = VexoraCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = VexoraCyan.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.35f))
                                        ) {
                                            Text(
                                                text = "${uiState.favorites.size} favoritos",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VexoraCyan,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = VexoraViolet.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.4f))
                                        ) {
                                            Text(
                                                text = "${uiState.watchHistory.size} vistos",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Personalizar Avatar",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AvatarPreset.entries, key = { it.id }) { preset ->
                                    val selected = prefs.avatarPresetId == preset.id && prefs.customAvatarUri.isNullOrBlank()
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateCustomAvatarUri(null)
                                            onSelectAvatarPreset(preset.id)
                                        },
                                        leadingIcon = {
                                            Icon(avatarIconFor(preset), contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text(preset.labelEs) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = VexoraViolet,
                                            selectedLabelColor = TextPrimary,
                                            selectedLeadingIconColor = VexoraCyan,
                                            containerColor = ObsidianSurface,
                                            labelColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("avatar_preset_${preset.id}")
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("profile_pick_avatar_button")
                                ) {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Foto galería", color = TextPrimary)
                                }
                                if (isGuestMode) {
                                    Button(
                                        onClick = onConnectGoogle,
                                        colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("profile_connect_google_button")
                                    ) {
                                        Text("Conectar Google", color = ObsidianBg)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onSignOut,
                                        border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("profile_sign_out_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = VexoraLiveRed, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Cerrar sesión", color = VexoraLiveRed)
                                    }
                                }
                            }
                        }
                    }
                }

                // Parental Control Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(1.dp, DividerSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_parental_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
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
                                    Icon(Icons.Filled.ChildCare, contentDescription = null, tint = VexoraAmber)
                                    Column {
                                        Text(
                                            text = "Control Parental (+18 y Terror)",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = when {
                                                !prefs.parentalControlEnabled -> "Desactivado • Catálogo completo"
                                                prefs.parentalSessionUnlocked -> "Desbloqueado temporalmente"
                                                else -> "Activo • Contenido adulto/terror oculto"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (prefs.parentalControlEnabled) VexoraAmber else TextSecondary
                                        )
                                    }
                                }
                                Switch(
                                    checked = prefs.parentalControlEnabled,
                                    onCheckedChange = { wantEnable ->
                                        if (wantEnable) {
                                            pinInput = ""
                                            pinError = null
                                            showPinSetupDialog = true
                                        } else {
                                            onSetParentalControl(false, null)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ObsidianBg,
                                        checkedTrackColor = VexoraCyan
                                    ),
                                    modifier = Modifier.testTag("profile_parental_switch")
                                )
                            }

                            if (prefs.parentalControlEnabled) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            if (prefs.parentalSessionUnlocked) {
                                                onLockParentalSession()
                                            } else {
                                                pinInput = ""
                                                pinError = null
                                                showPinUnlockDialog = true
                                            }
                                        },
                                        border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = if (prefs.parentalSessionUnlocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                            contentDescription = null,
                                            tint = VexoraCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (prefs.parentalSessionUnlocked) "Bloquear sesión" else "Desbloquear con PIN",
                                            color = TextPrimary
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            pinInput = ""
                                            pinError = null
                                            showPinSetupDialog = true
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Cambiar PIN", color = VexoraAmber)
                                    }
                                }
                            }
                        }
                    }
                }

                // Language & Notifications Preferences
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(1.dp, DividerSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Language, contentDescription = null, tint = VexoraCyan)
                                Text(
                                    text = "Idioma Preferido de Audio y App",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("es" to "Español", "en" to "English", "pt" to "Português").forEach { (code, label) ->
                                    val selected = prefs.preferredLanguageCode == code
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onUpdateLanguage(code) },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = VexoraCyan,
                                            selectedLabelColor = ObsidianBg,
                                            containerColor = ObsidianSurface,
                                            labelColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("profile_lang_$code")
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Notifications, contentDescription = null, tint = VexoraViolet)
                                Text(
                                    text = "Notificaciones",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                            PreferenceToggleRow(
                                label = "Actualizaciones de Vexora TV",
                                checked = prefs.notificationsUpdates,
                                onCheckedChange = {
                                    onUpdateNotifications(it, prefs.notificationsNewReleases, prefs.notificationsSports)
                                }
                            )
                            PreferenceToggleRow(
                                label = "Nuevos estrenos de películas y series",
                                checked = prefs.notificationsNewReleases,
                                onCheckedChange = {
                                    onUpdateNotifications(prefs.notificationsUpdates, it, prefs.notificationsSports)
                                }
                            )
                            PreferenceToggleRow(
                                label = "Alertas de partidos y deportes en vivo",
                                checked = prefs.notificationsSports,
                                onCheckedChange = {
                                    onUpdateNotifications(prefs.notificationsUpdates, prefs.notificationsNewReleases, it)
                                }
                            )
                        }
                    }
                }

                // Quick Navigation + Protected Admin Entry
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onOpenFavorites,
                            border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("profile_favorites_button")
                        ) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = VexoraCyan)
                            Spacer(Modifier.width(8.dp))
                            Text("Ver Favoritos e Historial de Reproducción", color = TextPrimary)
                        }

                        OutlinedButton(
                            onClick = onOpenSettings,
                            border = BorderStroke(1.dp, DividerSubtle),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("profile_settings_button")
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = null, tint = TextSecondary)
                            Spacer(Modifier.width(8.dp))
                            Text("Ajustes del Sistema, Voz y Actualizaciones", color = TextPrimary)
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (uiState.isAdmin) VexoraViolet.copy(alpha = 0.22f) else ObsidianSurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (uiState.isAdmin) VexoraAmber.copy(alpha = 0.8f) else DividerSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onOpenAdminPanel)
                                .minimumInteractiveComponentSize()
                                .testTag("profile_admin_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = if (uiState.isAdmin) VexoraAmber else TextSecondary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "VEXORA TV STUDIO",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (uiState.isAdmin) {
                                            "Acceso total igualitario • Editor, IA, Versiones, Catálogo y Seguridad"
                                        } else {
                                            "Protegido • Exclusivo para los 2 administradores oficiales"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (uiState.isAdmin) VexoraAmber else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPinSetupDialog) {
        AlertDialog(
            onDismissRequest = { showPinSetupDialog = false },
            containerColor = ObsidianSurfaceElevated,
            title = { Text("Configurar PIN Parental", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Ingresa un PIN numérico de al menos 4 dígitos para proteger el contenido de terror y +18.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pinInput = it },
                        label = { Text("PIN (mín. 4 dígitos)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth().testTag("parental_pin_input")
                    )
                    if (pinError != null) {
                        Text(pinError ?: "", color = VexoraLiveRed, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onSetParentalControl(true, pinInput)) {
                            showPinSetupDialog = false
                        } else {
                            pinError = "El PIN debe tener al menos 4 dígitos."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                    modifier = Modifier.testTag("parental_pin_save")
                ) {
                    Text("Guardar PIN", color = ObsidianBg)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinSetupDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    if (showPinUnlockDialog) {
        AlertDialog(
            onDismissRequest = { showPinUnlockDialog = false },
            containerColor = ObsidianSurfaceElevated,
            title = { Text("Desbloquear Sesión", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pinInput = it },
                        label = { Text("Ingresa tu PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError != null) {
                        Text(pinError ?: "", color = VexoraLiveRed, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onUnlockParentalSession(pinInput)) {
                            showPinUnlockDialog = false
                        } else {
                            pinError = "PIN incorrecto."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan)
                ) {
                    Text("Desbloquear", color = ObsidianBg)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinUnlockDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun PreferenceToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = VexoraCyan
            )
        )
    }
}

private fun avatarIconFor(preset: AvatarPreset): ImageVector = when (preset) {
    AvatarPreset.VEXORA_CROWN -> Icons.Filled.WorkspacePremium
    AvatarPreset.CYBER_BOLT -> Icons.Filled.Bolt
    AvatarPreset.CINEMA_DIRECTOR -> Icons.Filled.Movie
    AvatarPreset.SPORTS_STAR -> Icons.Filled.SportsSoccer
    AvatarPreset.GALAXY_NEBULA -> Icons.Filled.Star
}
