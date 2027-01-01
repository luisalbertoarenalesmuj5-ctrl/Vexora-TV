package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.data.ChannelBrandBadgeSpec
import com.example.data.ChannelLogoResolver
import com.example.model.CountryRegion
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.LocalChristmasMode
import com.example.ui.theme.LocalStudioThemePreset
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceBright
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet
import com.example.util.DeviceAnalysisReport
import com.example.util.DeviceFormFactor
import com.example.util.rememberDeviceAnalysisReport

fun Modifier.tvFocusHighlight(
    shape: Shape = RoundedCornerShape(18.dp),
    focusColor: Color = VexoraCyan,
    focusedScale: Float = 1.03f
): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val animatedScale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tv_focus_scale"
    )
    val borderAlpha by animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "tv_focus_border_alpha"
    )
    this
        .onFocusChanged { isFocused = it.isFocused }
        .focusable()
        .graphicsLayer {
            scaleX = animatedScale
            scaleY = animatedScale
        }
        .then(
            if (borderAlpha > 0.01f) {
                Modifier.border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            focusColor.copy(alpha = borderAlpha),
                            VexoraViolet.copy(alpha = borderAlpha * 0.85f),
                            focusColor.copy(alpha = borderAlpha * 0.9f)
                        )
                    ),
                    shape = shape
                )
            } else {
                Modifier
            }
        )
}

val LocalOpenDrawerAction = staticCompositionLocalOf<(() -> Unit)?> { null }
val LocalIsAdminUser = staticCompositionLocalOf { false }
val LocalOpenAdminStudioAction = staticCompositionLocalOf<(() -> Unit)?> { null }

@Composable
fun VexoraTopBar(
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    userEmail: String? = null,
    userPhotoUrl: String? = null,
    selectedCountry: CountryRegion = CountryRegion.ALL,
    onCountryClick: (() -> Unit)? = null,
    onSettingsClick: (() -> Unit)? = null,
    deviceReport: DeviceAnalysisReport = rememberDeviceAnalysisReport(),
    modifier: Modifier = Modifier
) {
    var showDeviceAnalyzerDialog by remember { mutableStateOf(false) }
    val openDrawerAction = LocalOpenDrawerAction.current
    val isAdmin = LocalIsAdminUser.current
    val openAdminStudioAction = LocalOpenAdminStudioAction.current
    val isChristmas = LocalChristmasMode.current
    var clockMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            clockMillis = System.currentTimeMillis()
        }
    }

    val timeLabel = remember(clockMillis) {
        SimpleDateFormat("hh:mm a", Locale.US).format(Date(clockMillis))
    }
    val dateLabel = remember(clockMillis) {
        SimpleDateFormat("EEE, dd MMM", Locale.forLanguageTag("es-ES")).format(Date(clockMillis))
            .replaceFirstChar { it.uppercase() }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        val isWideHeader = maxWidth >= 420.dp

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isWideHeader) 6.dp else 8.dp)
            ) {
                if (openDrawerAction != null) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianSurfaceElevated.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.58f)),
                        modifier = Modifier.tvFocusHighlight(shape = CircleShape)
                    ) {
                        IconButton(
                            onClick = openDrawerAction,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_menu_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Abrir menú lateral",
                                tint = TextPrimary
                            )
                        }
                    }
                } else if (!isWideHeader) {
                    VexoraBrandMark(modifier = Modifier.size(34.dp))
                }

                // Machined Obsidian Glass Search Pill
                Surface(
                    shape = CircleShape,
                    color = ObsidianSurfaceElevated.copy(alpha = 0.88f),
                    tonalElevation = 2.dp,
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            if (isChristmas) {
                                listOf(VexoraAmber.copy(alpha = 0.85f), VexoraLiveRed.copy(alpha = 0.55f), VexoraCyan.copy(alpha = 0.65f))
                            } else {
                                listOf(VexoraCyan.copy(alpha = 0.72f), Color.White.copy(alpha = 0.14f), VexoraViolet.copy(alpha = 0.62f))
                            }
                        )
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .tvFocusHighlight(shape = CircleShape)
                        .clip(CircleShape)
                        .clickable(onClick = onSearchClick)
                        .testTag("top_search_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Buscar canales y series",
                            tint = VexoraCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isWideHeader) {
                                "Buscar películas, series, canales..."
                            } else {
                                "Buscar películas, series..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (isWideHeader) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }

                    DeviceFormFactorBadgePill(
                        report = deviceReport,
                        onClick = { showDeviceAnalyzerDialog = true }
                    )
                }

                if (onCountryClick != null) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selectedCountry == CountryRegion.ALL) {
                            ObsidianSurfaceElevated.copy(alpha = 0.92f)
                        } else {
                            VexoraCyan.copy(alpha = 0.18f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selectedCountry == CountryRegion.ALL) VexoraViolet.copy(alpha = 0.45f) else VexoraCyan
                        ),
                        modifier = Modifier
                            .tvFocusHighlight(shape = RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onCountryClick)
                            .minimumInteractiveComponentSize()
                            .testTag("top_country_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = "Cambiar país",
                                tint = VexoraCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = selectedCountry.badge,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }

                if (onSettingsClick != null) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianSurfaceElevated.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.48f)),
                        modifier = Modifier.tvFocusHighlight(shape = CircleShape)
                    ) {
                        IconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Configuración",
                                tint = VexoraCyan
                            )
                        }
                    }
                }

                if (isAdmin) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VexoraAmber.copy(alpha = 0.18f),
                        border = BorderStroke(1.25.dp, VexoraAmber),
                        modifier = Modifier
                            .tvFocusHighlight(shape = RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { (openAdminStudioAction ?: onAccountClick).invoke() }
                            .minimumInteractiveComponentSize()
                            .testTag("top_admin_badge_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = if (isWideHeader) 10.dp else 8.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Administrador oficial",
                                tint = VexoraAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            if (isWideHeader) {
                                Text(
                                    text = "ADMIN",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = VexoraAmber,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.size(48.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianSurfaceElevated.copy(alpha = 0.95f),
                        border = BorderStroke(
                            width = if (isAdmin) 1.75.dp else 1.25.dp,
                            color = if (isAdmin) VexoraAmber else VexoraCyan.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .tvFocusHighlight(shape = CircleShape)
                            .clip(CircleShape)
                            .clickable(onClick = onAccountClick)
                            .testTag("top_account_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (!userPhotoUrl.isNullOrBlank()) {
                                val context = LocalContext.current
                                val avatarRequest = remember(userPhotoUrl, context) {
                                    ImageRequest.Builder(context)
                                        .data(userPhotoUrl)
                                        .size(128, 128)
                                        .precision(Precision.INEXACT)
                                        .bitmapConfig(Bitmap.Config.RGB_565)
                                        .build()
                                }
                                AsyncImage(
                                    model = avatarRequest,
                                    contentDescription = if (isAdmin) "Cuenta de administrador" else "Cuenta de usuario",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (!userEmail.isNullOrBlank()) {
                                Text(
                                    text = userEmail.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "V",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isAdmin) VexoraAmber else VexoraCyan
                                )
                            } else {
                                Icon(
                                    imageVector = if (isAdmin) Icons.Filled.AdminPanelSettings else Icons.Filled.Person,
                                    contentDescription = if (isAdmin) "Cuenta de administrador" else "Cuenta de usuario",
                                    tint = if (isAdmin) VexoraAmber else VexoraCyan
                                )
                            }
                        }
                    }
                    if (isAdmin) {
                        Surface(
                            shape = CircleShape,
                            color = VexoraAmber,
                            border = BorderStroke(1.5.dp, ObsidianBg),
                            modifier = Modifier
                                .size(18.dp)
                                .align(Alignment.BottomEnd)
                                .testTag("top_account_admin_shield_dot")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Insignia de administrador",
                                tint = ObsidianBg,
                                modifier = Modifier.padding(2.dp)
                            )
                        }
                    }
                }
            }

            if (!isWideHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VexoraBrandMark(modifier = Modifier.size(20.dp))
                        Text(
                            text = "VEXORA TV",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp
                            ),
                            color = TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = VexoraViolet.copy(alpha = 0.24f),
                            border = BorderStroke(
                                1.dp,
                                Brush.horizontalGradient(listOf(VexoraViolet, VexoraCyan))
                            )
                        ) {
                            Text(
                                text = if (isChristmas) "NAVIDAD PRO" else "STREAMING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        DeviceFormFactorBadgePill(
                            report = deviceReport,
                            onClick = { showDeviceAnalyzerDialog = true }
                        )
                    }
                    Text(
                        text = "$timeLabel • $dateLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showDeviceAnalyzerDialog) {
        DeviceAnalyzerDialog(
            report = deviceReport,
            onDismiss = { showDeviceAnalyzerDialog = false }
        )
    }
}

@Composable
fun DeviceFormFactorIcon(
    formFactor: DeviceFormFactor,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val icon = when (formFactor) {
        DeviceFormFactor.TV -> Icons.Filled.Tv
        DeviceFormFactor.COMPUTER -> Icons.Filled.Computer
        DeviceFormFactor.PHONE -> Icons.Filled.Smartphone
    }
    Icon(
        imageVector = icon,
        contentDescription = formFactor.labelEs,
        tint = tint,
        modifier = modifier
    )
}

@Composable
private fun DeviceFormFactorBadgePill(
    report: DeviceAnalysisReport,
    onClick: () -> Unit
) {
    val accentColor = when (report.formFactor) {
        DeviceFormFactor.TV -> VexoraAmber
        DeviceFormFactor.COMPUTER -> VexoraViolet
        DeviceFormFactor.PHONE -> VexoraCyan
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .tvFocusHighlight(shape = RoundedCornerShape(6.dp), focusColor = accentColor, focusedScale = 1.05f)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .testTag("top_device_analyzer_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            DeviceFormFactorIcon(
                formFactor = report.formFactor,
                tint = accentColor,
                modifier = Modifier.size(10.dp)
            )
            Text(
                text = report.formFactor.badgeLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp
                ),
                color = accentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun DeviceAnalyzerDialog(
    report: DeviceAnalysisReport,
    onDismiss: () -> Unit
) {
    val accent = when (report.formFactor) {
        DeviceFormFactor.TV -> VexoraAmber
        DeviceFormFactor.COMPUTER -> VexoraViolet
        DeviceFormFactor.PHONE -> VexoraCyan
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceElevated,
        modifier = Modifier.testTag("device_analyzer_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        DeviceFormFactorIcon(
                            formFactor = report.formFactor,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Analizador de Dispositivo",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Detectado: ${report.formFactor.labelEs}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Equipo: ${report.deviceModelLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Entrada principal: ${report.formFactor.inputModeLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Pantalla: ${report.resolutionSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Sensores: Táctil=${if (report.hasTouchscreen) "Sí" else "No"} • D-Pad/TV=${if (report.hasDpadNavigation) "Sí" else "No"} • Teclado=${if (report.hasQwertyKeyboard) "Sí" else "No"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }
                Text(
                    text = report.formFactor.optimizationSummaryEs,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.testTag("device_analyzer_close_button")
            ) {
                Text("Entendido", color = ObsidianBg)
            }
        }
    )
}

@Composable
fun AccountProfileDialog(
    displayName: String,
    email: String,
    photoUrl: String?,
    favoritesCount: Int,
    historyCount: Int,
    isGuestMode: Boolean = false,
    isAdmin: Boolean = false,
    onOpenAdminStudioClick: () -> Unit = {},
    onConnectGoogleClick: () -> Unit = {},
    onOpenSettingsClick: () -> Unit = {},
    onDismiss: () -> Unit,
    onSignOutClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceElevated,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isAdmin) VexoraAmber.copy(alpha = 0.18f) else VexoraCyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.5.dp, if (isAdmin) VexoraAmber else VexoraCyan),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (!photoUrl.isNullOrBlank()) {
                            val context = LocalContext.current
                            val avatarRequest = remember(photoUrl, context) {
                                ImageRequest.Builder(context)
                                    .data(photoUrl)
                                    .size(128, 128)
                                    .precision(Precision.INEXACT)
                                    .bitmapConfig(Bitmap.Config.RGB_565)
                                    .build()
                            }
                            AsyncImage(
                                model = avatarRequest,
                                contentDescription = displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (isGuestMode) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Modo Invitado",
                                tint = VexoraCyan
                            )
                        } else {
                            Text(
                                text = email.firstOrNull()?.uppercaseChar()?.toString() ?: "V",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isAdmin) VexoraAmber else VexoraCyan
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isGuestMode) {
                            "Modo Invitado"
                        } else {
                            displayName.ifBlank { "Cuenta Vexora TV" }
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isAdmin) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VexoraAmber.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, VexoraAmber),
                            modifier = Modifier.testTag("account_admin_badge")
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
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "ADMINISTRADOR OFICIAL",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = VexoraAmber
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isGuestMode) Icons.Filled.Person else Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = VexoraCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isGuestMode) {
                                    "Guardado en este dispositivo"
                                } else {
                                    "Sincronizado con Firebase"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = VexoraCyan
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isGuestMode) {
                                "Acceso libre sin cuenta Google"
                            } else {
                                email
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccountStatPill("Favoritos", favoritesCount.toString(), Modifier.weight(1f))
                    AccountStatPill("Historial", historyCount.toString(), Modifier.weight(1f))
                }

                if (isAdmin) {
                    Button(
                        onClick = onOpenAdminStudioClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VexoraAmber,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("account_open_admin_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Abrir VEXORA TV STUDIO",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenSettingsClick,
                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("account_open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = VexoraCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Configuración y actualizaciones", color = VexoraCyan)
                }
            }
        },
        confirmButton = {
            if (isGuestMode) {
                Button(
                    onClick = onConnectGoogleClick,
                    colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                    modifier = Modifier.testTag("account_google_connect_button")
                ) {
                    Text("Conectar Google", color = ObsidianBg)
                }
            } else {
                OutlinedButton(
                    onClick = onSignOutClick,
                    border = BorderStroke(1.dp, VexoraLiveRed),
                    modifier = Modifier.testTag("account_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = VexoraLiveRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cerrar sesión", color = VexoraLiveRed)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("account_close_button")
            ) {
                Text("Cerrar", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun AccountStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, DividerSubtle)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = VexoraCyan
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun VexoraBrandMark(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = Color(0xFF040B1B),
        border = BorderStroke(
            width = 1.3.dp,
            brush = Brush.linearGradient(
                listOf(VexoraCyan, VexoraViolet, VexoraAmber)
            )
        )
    ) {
        Image(
            painter = painterResource(id = R.drawable.vexora_ultra_pro_icon),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .clip(RoundedCornerShape(9.dp))
        )
    }
}

@Composable
fun LivePulseBadge(
    label: String = "EN VIVO",
    animatePulse: Boolean = false,
    modifier: Modifier = Modifier
) {
    val pulseAlphaState = if (animatePulse) {
        val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.28f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
    } else {
        null
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = VexoraLiveRed.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .then(
                        if (pulseAlphaState != null) {
                            Modifier.graphicsLayer { alpha = pulseAlphaState.value }
                        } else {
                            Modifier
                        }
                    )
                    .clip(CircleShape)
                    .background(VexoraLiveRed)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFF8FA3)
            )
        }
    }
}

@Composable
fun ChannelCard(
    channel: TvChannel,
    isFavorite: Boolean,
    onPlayClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val favTint by animateColorAsState(
        targetValue = if (isFavorite) VexoraLiveRed else TextSecondary,
        label = "fav_tint"
    )
    val isChristmas = LocalChristmasMode.current
    val activePreset = LocalStudioThemePreset.current
    val cardBorderBrush = remember(isChristmas, activePreset) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.14f),
                VexoraCyan.copy(alpha = 0.36f),
                DividerSubtle.copy(alpha = 0.7f),
                VexoraViolet.copy(alpha = 0.28f)
            )
        )
    }
    val cardBgBrush = remember(isChristmas, activePreset) {
        Brush.verticalGradient(
            colors = listOf(
                ObsidianSurfaceBright.copy(alpha = 0.55f),
                ObsidianSurfaceElevated,
                ObsidianSurface
            )
        )
    }
    val displayName = remember(channel.name) {
        ChannelLogoResolver.cleanDisplayName(channel.name)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .tvFocusHighlight(shape = RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onPlayClick)
            .testTag("channel_card_${channel.id}"),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 2.dp,
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            brush = cardBorderBrush
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBgBrush)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChannelLogoBadge(
                channel = channel,
                modifier = Modifier.size(62.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    LivePulseBadge()
                }
                Text(
                    text = channel.currentProgram,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = VexoraCyan.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "CH ${channel.number}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = com.example.ui.theme.StudioSignalGreen.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (!channel.fallbackStreamUrl.isNullOrBlank()) "MULTI-SEÑAL" else "ESTABLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.StudioSignalGreenText,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = channel.category.labelEs,
                        style = MaterialTheme.typography.labelMedium,
                        color = VexoraAmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Text(
                        text = channel.country,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (isFavorite) VexoraLiveRed.copy(alpha = 0.14f) else ObsidianSurface,
                border = BorderStroke(
                    1.dp,
                    if (isFavorite) VexoraLiveRed.copy(alpha = 0.45f) else DividerSubtle
                )
            ) {
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("favorite_channel_${channel.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                        tint = favTint
                    )
                }
            }
        }
    }
}

@Composable
fun CompactLiveChannelTile(
    channel: TvChannel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(188.dp)
            .tvFocusHighlight(shape = RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("home_channel_tile_${channel.id}"),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    VexoraCyan.copy(alpha = 0.40f),
                    DividerSubtle,
                    VexoraAmber.copy(alpha = 0.30f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianSurfaceBright.copy(alpha = 0.45f),
                            ObsidianSurfaceElevated
                        )
                    )
                )
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = VexoraCyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "CH ${channel.number}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraCyan,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                LivePulseBadge()
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChannelLogoBadge(
                    channel = channel,
                    modifier = Modifier.size(44.dp),
                    cornerRadius = 11.dp
                )
                Text(
                    text = ChannelLogoResolver.cleanDisplayName(channel.name),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = channel.currentProgram,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(38.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraCyan.copy(alpha = 0.18f),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = VexoraCyan,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = "Ver señal",
                        style = MaterialTheme.typography.labelMedium,
                        color = VexoraCyan
                    )
                }
                Text(
                    text = channel.country,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ChannelLogoBadge(
    channel: TvChannel,
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = 14.dp
) {
    val context = LocalContext.current
    val spec = remember(channel.id, channel.name, channel.category) {
        ChannelLogoResolver.resolveBrandBadgeSpec(channel)
    }
    val resolvedLogoUrl = remember(channel.id, channel.name, channel.logoUrl) {
        ChannelLogoResolver.resolveLogoUrl(channel)
    }
    var logoLoaded by remember(resolvedLogoUrl) { mutableStateOf(false) }
    val imageRequest = remember(resolvedLogoUrl, context) {
        resolvedLogoUrl?.takeIf { it.isNotBlank() }?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .size(144, 144)
                .precision(Precision.INEXACT)
                .build()
        }
    }
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val useDarkPlate = remember(channel.id, resolvedLogoUrl, spec) {
        ChannelLogoResolver.shouldUseDarkLogoPlate(channel, resolvedLogoUrl, spec)
    }
    val plateColor = when {
        useDarkPlate -> Color(0xFF0E172A)
        spec.lightPlateBackground -> Color(0xFFF3F7FC)
        else -> Color(spec.primaryColorHex)
    }
    val plateBorder = remember(spec.secondaryColorHex) {
        Color(spec.secondaryColorHex).copy(alpha = 0.48f)
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = if (imageRequest != null) plateColor else Color(spec.primaryColorHex),
        border = BorderStroke(1.dp, plateBorder)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!logoLoaded || imageRequest == null) {
                ChannelMonogramBadge(spec = spec, modifier = Modifier.fillMaxSize())
            }
            if (imageRequest != null) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = ChannelLogoResolver.cleanDisplayName(channel.name),
                    contentScale = ContentScale.Fit,
                    onSuccess = { logoLoaded = true },
                    onError = { logoLoaded = false },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            }
        }
    }
}

@Composable
private fun ChannelMonogramBadge(
    spec: ChannelBrandBadgeSpec,
    modifier: Modifier = Modifier
) {
    val primary = Color(spec.primaryColorHex)
    val secondary = Color(spec.secondaryColorHex)
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(primary, primary.copy(alpha = 0.82f), secondary.copy(alpha = 0.55f))
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 3.dp)
        ) {
            Text(
                text = spec.monogram,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (spec.monogram.length >= 5) 10.sp else 12.sp,
                lineHeight = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.sublabel,
                color = Color.White.copy(alpha = 0.88f),
                fontWeight = FontWeight.Bold,
                fontSize = 7.sp,
                lineHeight = 9.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SeriesPosterCard(
    series: TvSeries,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstDuration = remember(series.id, series.episodes) {
        series.episodes.firstOrNull()?.durationLabel.orEmpty()
    }
    val ratingNumeric = remember(series.ratingLabel) {
        series.ratingLabel.substringBefore('•').trim().takeIf { it.firstOrNull()?.isDigit() == true } ?: "HD"
    }

    Surface(
        modifier = modifier
            .tvFocusHighlight(shape = RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("series_card_${series.id}"),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            width = 1.25.dp,
            brush = Brush.verticalGradient(
                listOf(
                    VexoraCyan.copy(alpha = 0.68f),
                    VexoraViolet.copy(alpha = 0.52f),
                    VexoraAmber.copy(alpha = 0.28f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
        ) {
            val context = LocalContext.current
            Image(
                painter = painterResource(id = series.posterResId),
                contentDescription = series.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (!series.posterUrl.isNullOrBlank()) {
                val posterRequest = remember(series.posterUrl, context) {
                    ImageRequest.Builder(context)
                        .data(series.posterUrl)
                        .size(320, 426)
                        .precision(Precision.INEXACT)
                        .bitmapConfig(Bitmap.Config.RGB_565)
                        .build()
                }
                AsyncImage(
                    model = posterRequest,
                    contentDescription = series.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to ObsidianBg.copy(alpha = 0.34f),
                                0.30f to Color.Transparent,
                                0.60f to ObsidianBg.copy(alpha = 0.56f),
                                1.0f to ObsidianBg.copy(alpha = 0.97f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = ObsidianBg.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = series.genre.labelEs.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = VexoraAmber,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = ObsidianBg.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.48f))
                ) {
                    Text(
                        text = if (series.episodes.size > 1) "${series.episodes.size} EP" else if (series.year > 0) series.year.toString() else "HD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = VexoraCyan,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = series.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 19.sp
                    ),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = VexoraAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = ratingNumeric,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = VexoraAmber,
                            maxLines = 1
                        )
                        val detailText = when {
                            !series.episodesLoaded -> "Archivo"
                            series.episodes.size > 1 -> "${series.episodes.size} ep."
                            firstDuration.isNotBlank() -> firstDuration
                            else -> "HD"
                        }
                        Text(
                            text = "• $detailText",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = VexoraViolet.copy(alpha = 0.85f),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopTrendingSeriesCard(
    rank: Int,
    series: TvSeries,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(178.dp)
            .clickable(onClick = onClick)
            .testTag("top_series_card_${series.id}")
    ) {
        SeriesPosterCard(
            series = series,
            onClick = onClick,
            modifier = Modifier
                .padding(start = 20.dp)
                .fillMaxWidth()
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = ObsidianBg.copy(alpha = 0.94f),
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(VexoraCyan, VexoraViolet))
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(y = (-10).dp)
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = VexoraCyan,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
            )
        }
    }
}

