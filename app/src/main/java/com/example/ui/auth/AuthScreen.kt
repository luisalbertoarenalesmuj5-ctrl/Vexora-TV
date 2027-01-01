package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.ui.components.VexoraBrandMark
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onContinueWithoutAccount: () -> Unit = {},
    onAuthUserResolved: (com.google.firebase.auth.FirebaseUser) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("auth_screen")
    ) {
        val isLandscapeWide = maxWidth >= 580.dp

        Image(
            painter = painterResource(id = R.drawable.img_hero_cosmos),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBg.copy(alpha = 0.68f),
                            ObsidianBg.copy(alpha = 0.88f),
                            ObsidianBg
                        )
                    )
                )
        )

        if (isLandscapeWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 10.dp)
                    .widthIn(max = 980.dp)
                    .align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VexoraBrandMark(modifier = Modifier.size(50.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "VEXORA TV",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = VexoraCyan.copy(alpha = 0.14f),
                                border = BorderStroke(
                                    1.dp,
                                    Brush.horizontalGradient(
                                        listOf(VexoraCyan.copy(alpha = 0.7f), VexoraViolet.copy(alpha = 0.55f))
                                    )
                                )
                            ) {
                                Text(
                                    text = "VEXORA TV PRO ULTRA • 100% GRATIS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        tonalElevation = 4.dp,
                        color = ObsidianSurfaceElevated.copy(alpha = 0.9f),
                        border = BorderStroke(
                            1.1.dp,
                            Brush.linearGradient(
                                listOf(
                                    VexoraCyan.copy(alpha = 0.6f),
                                    Color.White.copy(alpha = 0.14f),
                                    VexoraViolet.copy(alpha = 0.5f)
                                )
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Crea tu cuenta con tu correo Google",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            AuthFeatureRow(
                                icon = Icons.Filled.LiveTv,
                                tint = VexoraCyan,
                                text = "Canales en vivo HD gratis y deportes sin cortes"
                            )
                            AuthFeatureRow(
                                icon = Icons.Filled.Movie,
                                tint = VexoraViolet,
                                text = "Miles de series, terror y cine por país"
                            )
                            AuthFeatureRow(
                                icon = Icons.Filled.CloudDone,
                                tint = VexoraCyan,
                                text = "Sincronización opcional en la nube con Google"
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    tonalElevation = 4.dp,
                    color = ObsidianSurfaceElevated.copy(alpha = 0.9f),
                    border = BorderStroke(
                        1.1.dp,
                        Brush.linearGradient(
                            listOf(
                                VexoraCyan.copy(alpha = 0.6f),
                                Color.White.copy(alpha = 0.14f),
                                VexoraViolet.copy(alpha = 0.5f)
                            )
                        )
                    ),
                    modifier = Modifier.weight(0.95f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Accede a VEXORA TV",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Inicia sesión para sincronizar favoritos e historial en todos tus dispositivos, o entra directo en modo local.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        AnimatedVisibility(
                            visible = errorMessage != null,
                            enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                            exit = fadeOut(tween(140)) + shrinkVertically(tween(160))
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexoraLiveRed.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = errorMessage ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFFA5B4),
                                        textAlign = TextAlign.Center
                                    )
                                    TextButton(
                                        onClick = onContinueWithoutAccount,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("error_continue_guest_button")
                                    ) {
                                        Text(
                                            text = "Entrar ahora sin cuenta →",
                                            color = VexoraCyan,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                        errorMessage = "No se completó la selección de cuenta Google. Vuelve a intentar o usa «Entrar gratis sin cuenta»."
                                    },
                                    onAuthUserResolved = onAuthUserResolved
                                )
                            },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VexoraCyan,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("google_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = ObsidianBg,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Conectando cuenta…", style = MaterialTheme.typography.titleSmall)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Email,
                                    contentDescription = null,
                                    tint = ObsidianBg
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Continuar con Google (Correo)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ObsidianBg
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onContinueWithoutAccount,
                            enabled = !isLoading,
                            border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("guest_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = VexoraCyan
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Entrar gratis sin cuenta (Modo local)",
                                style = MaterialTheme.typography.labelLarge,
                                color = VexoraCyan
                            )
                        }

                        Text(
                            text = "Acceso gratuito sin tarjetas ni suscripciones.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Brand
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VexoraBrandMark(modifier = Modifier.size(64.dp))
                Text(
                    text = "VEXORA TV",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = VexoraCyan.copy(alpha = 0.14f),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(VexoraCyan.copy(alpha = 0.7f), VexoraViolet.copy(alpha = 0.55f))
                        )
                    )
                ) {
                    Text(
                        text = "VEXORA TV PRO ULTRA • 100% GRATIS",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Feature Highlights Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                tonalElevation = 4.dp,
                color = ObsidianSurfaceElevated.copy(alpha = 0.9f),
                border = BorderStroke(
                    1.1.dp,
                    Brush.linearGradient(
                        listOf(
                            VexoraCyan.copy(alpha = 0.6f),
                            Color.White.copy(alpha = 0.14f),
                            VexoraViolet.copy(alpha = 0.5f)
                        )
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Crea tu cuenta con tu correo Google",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Inicia sesión al instante con tu cuenta de correo para guardar favoritos y continuar viendo episodios en todos tus dispositivos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    AuthFeatureRow(
                        icon = Icons.Filled.LiveTv,
                        tint = VexoraCyan,
                        text = "Canales en vivo HD gratis y deportes sin cortes"
                    )
                    AuthFeatureRow(
                        icon = Icons.Filled.Movie,
                        tint = VexoraViolet,
                        text = "Miles de series, terror y cine por país"
                    )
                    AuthFeatureRow(
                        icon = Icons.Filled.CloudDone,
                        tint = VexoraCyan,
                        text = "Sincronización opcional en la nube con Google"
                    )
                }
            }

            // Sign-In CTA + Instant Guest Mode
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(160))
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VexoraLiveRed.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFFA5B4),
                                textAlign = TextAlign.Center
                            )
                            TextButton(
                                onClick = onContinueWithoutAccount,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("error_continue_guest_button")
                            ) {
                                Text(
                                    text = "Entrar ahora sin cuenta →",
                                    color = VexoraCyan,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                                errorMessage = "No se completó la selección de cuenta Google. Vuelve a intentar o usa «Entrar gratis sin cuenta»."
                            },
                            onAuthUserResolved = onAuthUserResolved
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VexoraCyan,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = ObsidianBg,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Conectando cuenta…", style = MaterialTheme.typography.titleMedium)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = null,
                            tint = ObsidianBg
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Continuar con Google (Correo)",
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianBg
                        )
                    }
                }

                OutlinedButton(
                    onClick = onContinueWithoutAccount,
                    enabled = !isLoading,
                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("guest_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = VexoraCyan
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Entrar gratis sin cuenta (Modo local)",
                        style = MaterialTheme.typography.titleSmall,
                        color = VexoraCyan
                    )
                }

                Text(
                    text = "Acceso gratuito sin tarjetas ni suscripciones.",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = tint.copy(alpha = 0.14f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}
