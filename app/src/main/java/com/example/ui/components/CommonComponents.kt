package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CatalogDataSource
import com.example.model.CountryRegion
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.ui.ImportPlaylistUiState
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceBright
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet

@Composable
fun VexoraTopBar(
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    userEmail: String? = null,
    userPhotoUrl: String? = null,
    selectedCountry: CountryRegion = CountryRegion.ALL,
    onCountryClick: (() -> Unit)? = null,
    onSettingsClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            VexoraBrandMark(modifier = Modifier.size(34.dp))
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "VEXORA TV",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = VexoraCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "GRATIS",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = if (selectedCountry == CountryRegion.ALL) {
                        "Canales en vivo y series abiertas"
                    } else {
                        "${selectedCountry.labelEs} • TV, cine y series"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selectedCountry == CountryRegion.ALL) TextSecondary else VexoraCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onCountryClick != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (selectedCountry == CountryRegion.ALL) {
                        ObsidianSurfaceElevated.copy(alpha = 0.9f)
                    } else {
                        VexoraCyan.copy(alpha = 0.18f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (selectedCountry == CountryRegion.ALL) DividerSubtle else VexoraCyan
                    ),
                    modifier = Modifier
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

            Surface(
                shape = CircleShape,
                color = ObsidianSurfaceElevated.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, DividerSubtle)
            ) {
                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Buscar canales y series",
                        tint = TextPrimary
                    )
                }
            }

            if (onSettingsClick != null) {
                Surface(
                    shape = CircleShape,
                    color = ObsidianSurfaceElevated.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, DividerSubtle)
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

            Surface(
                shape = CircleShape,
                color = ObsidianSurfaceElevated.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onAccountClick)
                    .testTag("top_account_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (!userPhotoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = userPhotoUrl,
                            contentDescription = "Cuenta de usuario",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (!userEmail.isNullOrBlank()) {
                        Text(
                            text = userEmail.first().uppercaseChar().toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = VexoraCyan
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Cuenta de usuario",
                            tint = VexoraCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AccountProfileDialog(
    displayName: String,
    email: String,
    photoUrl: String?,
    favoritesCount: Int,
    historyCount: Int,
    playlistsCount: Int,
    isGuestMode: Boolean = false,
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
                    color = VexoraCyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, VexoraCyan),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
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
                                color = VexoraCyan
                            )
                        }
                    }
                }
                Column {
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
                    AccountStatPill("Listas M3U", playlistsCount.toString(), Modifier.weight(1f))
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
        shape = RoundedCornerShape(10.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(listOf(VexoraCyan, VexoraViolet))
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(7.dp)) {
            val path = Path().apply {
                moveTo(size.width * 0.2f, size.height * 0.12f)
                lineTo(size.width * 0.9f, size.height * 0.5f)
                lineTo(size.width * 0.2f, size.height * 0.88f)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(listOf(VexoraCyan, VexoraViolet))
            )
        }
    }
}

@Composable
fun LivePulseBadge(
    label: String = "EN VIVO",
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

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
                    .alpha(pulseAlpha)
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

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPlayClick)
            .testTag("channel_card_${channel.id}"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, DividerSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(ObsidianSurfaceBright, ObsidianSurfaceElevated)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!channel.logoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = channel.logoUrl,
                        contentDescription = channel.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = null,
                            tint = VexoraCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = channel.number,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.titleMedium,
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
                    Text(
                        text = channel.category.labelEs,
                        style = MaterialTheme.typography.labelMedium,
                        color = VexoraCyan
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
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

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

@Composable
fun CompactLiveChannelTile(
    channel: TvChannel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(176.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_channel_tile_${channel.id}"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(1.dp, DividerSubtle)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = VexoraCyan.copy(alpha = 0.14f)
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

            Text(
                text = channel.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = channel.currentProgram,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(38.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = VexoraCyan,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Ver señal",
                    style = MaterialTheme.typography.labelMedium,
                    color = VexoraCyan
                )
            }
        }
    }
}

@Composable
fun SeriesPosterCard(
    series: TvSeries,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("series_card_${series.id}"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, DividerSubtle)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
            ) {
                Image(
                    painter = painterResource(id = series.posterResId),
                    contentDescription = series.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (!series.posterUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = series.posterUrl,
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
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ObsidianBg.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = series.genre.labelEs.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraAmber,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = series.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val episodeInfo = if (!series.episodesLoaded) {
                        "Archivo • Gratis"
                    } else {
                        "${series.episodes.size} ep. • ${series.ratingLabel}"
                    }
                    Text(
                        text = episodeInfo,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
            .width(172.dp)
            .clickable(onClick = onClick)
            .testTag("top_series_card_${series.id}")
    ) {
        SeriesPosterCard(
            series = series,
            onClick = onClick,
            modifier = Modifier
                .padding(start = 18.dp)
                .fillMaxWidth()
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ObsidianBg.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, VexoraCyan),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(y = (-8).dp)
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = VexoraCyan,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun ImportM3uDialog(
    importState: ImportPlaylistUiState,
    onDismiss: () -> Unit,
    onImportCustom: (name: String, url: String) -> Unit,
    onImportPublicSpanish: () -> Unit
) {
    var playlistName by remember { mutableStateOf("Mi Lista IPTV") }
    var playlistUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceElevated,
        title = {
            Text(
                text = "Agregar lista de canales M3U",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Carga canales públicos gratuitos de IPTV-org en español o pega cualquier enlace .m3u / .m3u8 legal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                OutlinedButton(
                    onClick = onImportPublicSpanish,
                    enabled = importState !is ImportPlaylistUiState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("dialog_load_iptv_org_button"),
                    border = BorderStroke(1.dp, VexoraCyan)
                ) {
                    Text(
                        text = "Cargar catálogo IPTV-org (Español)",
                        color = VexoraCyan
                    )
                }

                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    label = { Text("Nombre de la lista") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("m3u_name_input")
                )

                OutlinedTextField(
                    value = playlistUrl,
                    onValueChange = { playlistUrl = it },
                    label = { Text("URL .m3u o .m3u8") },
                    placeholder = { Text(CatalogDataSource.PUBLIC_SPANISH_M3U_URL) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("m3u_url_input")
                )

                when (importState) {
                    is ImportPlaylistUiState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = VexoraCyan
                            )
                            Text(
                                text = "Descargando y analizando canales…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = VexoraCyan
                            )
                        }
                    }
                    is ImportPlaylistUiState.Success -> {
                        Text(
                            text = importState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VexoraCyan
                        )
                    }
                    is ImportPlaylistUiState.Error -> {
                        Text(
                            text = importState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VexoraLiveRed
                        )
                    }
                    ImportPlaylistUiState.Idle -> Unit
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onImportCustom(playlistName, playlistUrl) },
                enabled = importState !is ImportPlaylistUiState.Loading && playlistUrl.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                modifier = Modifier.testTag("m3u_confirm_import_button")
            ) {
                Text("Importar URL", color = ObsidianBg)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("m3u_cancel_button")
            ) {
                Text("Cerrar", color = TextSecondary)
            }
        }
    )
}
