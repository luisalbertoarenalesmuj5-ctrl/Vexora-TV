package com.example.smartsearch

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.components.tvFocusHighlight
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StudioSignalGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraViolet

/**
 * Validates that a URL uses strict HTTPS before loading inside the in-app WebView.
 * Rejects file://, javascript:, content:, data:, intent:, and non-HTTPS schemes.
 */
internal fun sanitizeSafeHttpsUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return GOOGLE_HOME_ES_URL
    val hasScheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(trimmed)
    if (hasScheme &&
        !trimmed.startsWith("https://", ignoreCase = true) &&
        !trimmed.startsWith("http://", ignoreCase = true)
    ) {
        return GOOGLE_HOME_ES_URL
    }
    val normalized = normalizeWebUrl(trimmed)
    val parsed = runCatching { Uri.parse(normalized) }.getOrNull() ?: return GOOGLE_HOME_ES_URL
    val scheme = parsed.scheme?.lowercase().orEmpty()
    val host = parsed.host?.trim().orEmpty()
    return when {
        host.isEmpty() || !host.contains('.') -> GOOGLE_HOME_ES_URL
        scheme == "https" -> normalized
        scheme == "http" -> parsed.buildUpon().scheme("https").build().toString()
        else -> GOOGLE_HOME_ES_URL
    }
}

internal fun isAllowedInAppScheme(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val parsed = runCatching { Uri.parse(url) }.getOrNull() ?: return false
    return parsed.scheme.equals("https", ignoreCase = true) && !parsed.host.isNullOrBlank()
}

internal fun formatCleanHostLabel(url: String): String {
    val parsed = runCatching { Uri.parse(url) }.getOrNull() ?: return "Navegador VEXORA"
    val host = parsed.host?.removePrefix("www.")?.trim().orEmpty()
    return host.ifBlank { "Navegador VEXORA" }
}

/**
 * Safe in-app WebView browser overlay so Google Search (ES) and direct web links
 * open directly inside VEXORA TV without redirecting the user out to an external browser.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SeekeeInAppBrowserOverlay(
    initialUrl: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeInitialUrl = remember(initialUrl) { sanitizeSafeHttpsUrl(initialUrl) }
    var currentUrl by remember(safeInitialUrl) { mutableStateOf(safeInitialUrl) }
    var pageTitle by remember(safeInitialUrl) { mutableStateOf("Buscador Web") }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var loadErrorMessage by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = true) {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onClose()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                webChromeClient = null
                loadUrl("about:blank")
                removeAllViews()
                destroy()
            }
            webViewRef = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("seekee_inapp_browser")
    ) {
        // Obsidian/Violet/Blue Top Browser Chrome
        Surface(
            color = ObsidianSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusHighlight(CircleShape)
                            .testTag("seekee_browser_close")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar navegador",
                            tint = TextPrimary
                        )
                    }

                    // Clean HTTPS Host / Title Pill (no messy raw query tokens)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(
                                listOf(VexoraElectricBlue.copy(alpha = 0.55f), VexoraViolet.copy(alpha = 0.45f))
                            )
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Conexión segura HTTPS",
                                tint = StudioSignalGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pageTitle.ifBlank { formatCleanHostLabel(currentUrl) },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatCleanHostLabel(currentUrl),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            loadErrorMessage = null
                            webViewRef?.reload()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .tvFocusHighlight(CircleShape)
                            .testTag("seekee_browser_reload")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Recargar página",
                            tint = VexoraCyan
                        )
                    }
                }

                // Navigation strip (Back / Forward) inside app browser
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { webViewRef?.takeIf { it.canGoBack() }?.goBack() },
                            enabled = canGoBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .tvFocusHighlight(CircleShape)
                                .testTag("seekee_browser_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Atrás",
                                tint = if (canGoBack) TextPrimary else TextMuted.copy(alpha = 0.4f)
                            )
                        }
                        IconButton(
                            onClick = { webViewRef?.takeIf { it.canGoForward() }?.goForward() },
                            enabled = canGoForward,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .tvFocusHighlight(CircleShape)
                                .testTag("seekee_browser_forward")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Adelante",
                                tint = if (canGoForward) TextPrimary else TextMuted.copy(alpha = 0.4f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VexoraViolet.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Navegador integrado",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VexoraCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (isLoading && progress in 0..99) {
                    LinearProgressIndicator(
                        progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = VexoraCyan,
                        trackColor = VexoraViolet.copy(alpha = 0.2f)
                    )
                } else {
                    HorizontalDivider(color = DividerSubtle.copy(alpha = 0.6f))
                }
            }
        }

        // Main WebView Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(ObsidianBg)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.parseColor("#08090F"))
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            builtInZoomControls = true
                            displayZoomControls = false
                            allowFileAccess = false
                            allowContentAccess = false
                            @Suppress("DEPRECATION")
                            allowFileAccessFromFileURLs = false
                            @Suppress("DEPRECATION")
                            allowUniversalAccessFromFileURLs = false
                            javaScriptCanOpenWindowsAutomatically = false
                            setSupportMultipleWindows(false)
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                safeBrowsingEnabled = true
                            }
                            cacheMode = WebSettings.LOAD_DEFAULT
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                                isLoading = newProgress < 100
                            }

                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                if (!title.isNullOrBlank() && !title.startsWith("http", ignoreCase = true)) {
                                    pageTitle = title.trim()
                                }
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val target = request?.url?.toString() ?: return true
                                // Upgrade accidental http:// main-frame navigations to https:// and block all unsafe schemes
                                if (target.startsWith("http://", ignoreCase = true) && request.isForMainFrame) {
                                    val upgraded = sanitizeSafeHttpsUrl(target)
                                    view?.loadUrl(upgraded)
                                    return true
                                }
                                // Reject file://, javascript:, content:, data:, intent:, external redirects
                                return !isAllowedInAppScheme(target)
                            }

                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                if (!url.isNullOrBlank() && isAllowedInAppScheme(url)) {
                                    currentUrl = url
                                }
                                loadErrorMessage = null
                                isLoading = true
                                canGoBack = view?.canGoBack() == true
                                canGoForward = view?.canGoForward() == true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                if (!url.isNullOrBlank() && isAllowedInAppScheme(url)) {
                                    currentUrl = url
                                }
                                isLoading = false
                                progress = 100
                                canGoBack = view?.canGoBack() == true
                                canGoForward = view?.canGoForward() == true
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    isLoading = false
                                    loadErrorMessage = "No se pudo cargar la página. Revisa tu conexión e intenta de nuevo."
                                }
                            }
                        }

                        tag = safeInitialUrl
                        webViewRef = this
                        loadUrl(safeInitialUrl)
                    }
                },
                update = { wv ->
                    if (wv.tag != safeInitialUrl) {
                        wv.tag = safeInitialUrl
                        if (wv.url != safeInitialUrl) {
                            wv.loadUrl(safeInitialUrl)
                        }
                    }
                }
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = loadErrorMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = VexoraAmber,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Sin conexión con la página",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = loadErrorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                loadErrorMessage = null
                                webViewRef?.loadUrl(currentUrl)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VexoraElectricBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
