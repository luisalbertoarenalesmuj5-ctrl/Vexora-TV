package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.example.BuildConfig
import com.example.studio.DiagnosticCategory
import com.example.studio.DiagnosticSeverity
import com.example.studio.StudioDiagnosticsLog
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

@Volatile
internal var lastFirebaseInitError: String? = null
    private set

internal fun ensureFirebaseInitialized(context: Context): Boolean {
    val appCtx = context.applicationContext ?: context
    return try {
        if (hasInitializedFirebaseApp(appCtx)) {
            lastFirebaseInitError = null
            return true
        }

        val errors = mutableListOf<String>()

        // Strategy 1: Standard FirebaseApp.initializeApp(appCtx)
        val primaryApp = try {
            FirebaseApp.initializeApp(appCtx)
        } catch (e: Throwable) {
            errors.add("init1:${e.javaClass.simpleName}:${e.message?.take(80)}")
            Log.w("Auth", "Primary FirebaseApp.initializeApp failed: ${e.message}", e)
            null
        }
        if (primaryApp != null || hasInitializedFirebaseApp(appCtx)) {
            lastFirebaseInitError = null
            return true
        }

        // Strategy 2: FirebaseOptions.fromResource(appCtx)
        val resOptions = try {
            FirebaseOptions.fromResource(appCtx)
        } catch (e: Throwable) {
            errors.add("opt:${e.javaClass.simpleName}:${e.message?.take(80)}")
            Log.w("Auth", "FirebaseOptions.fromResource failed: ${e.message}", e)
            null
        }
        if (resOptions != null) {
            val fallbackApp = tryInitWithOptions(appCtx, resOptions, "init2", errors)
            if (fallbackApp != null || hasInitializedFirebaseApp(appCtx)) {
                lastFirebaseInitError = null
                return true
            }
        }

        // Strategy 3: Build FirebaseOptions directly from string resources (package-safe + R reflection)
        val manualOptions = buildFirebaseOptionsFromResources(context, appCtx)
        if (manualOptions != null) {
            val manualApp = tryInitWithOptions(appCtx, manualOptions, "init3", errors)
            if (manualApp != null || hasInitializedFirebaseApp(appCtx)) {
                lastFirebaseInitError = null
                return true
            }
        }

        val missing = buildList {
            if (readFirebaseStringResource(context, appCtx, "google_app_id").isNullOrBlank()) add("google_app_id")
            if (readFirebaseStringResource(context, appCtx, "google_api_key").isNullOrBlank()) add("google_api_key")
            if (readFirebaseStringResource(context, appCtx, "project_id").isNullOrBlank()) add("project_id")
        }
        val reason = when {
            missing.isNotEmpty() ->
                "Faltan recursos Firebase (${missing.joinToString(", ")}) en ${appCtx.packageName}. Verifica google-services.json al compilar el APK."
            errors.isNotEmpty() ->
                errors.joinToString(" | ")
            else ->
                "FirebaseApp devolvió null en ${appCtx.packageName}"
        }
        lastFirebaseInitError = reason
        Log.e("Auth", reason)
        StudioDiagnosticsLog.record(
            category = DiagnosticCategory.SECURITY,
            severity = DiagnosticSeverity.ERROR,
            source = "AuthInit",
            message = reason
        )
        false
    } catch (err: Throwable) {
        val reason = "${err.javaClass.simpleName}: ${err.localizedMessage?.takeIf { it.isNotBlank() } ?: "error"}"
        lastFirebaseInitError = reason
        Log.e("Auth", "Firebase initialization exception: $reason", err)
        StudioDiagnosticsLog.record(
            category = DiagnosticCategory.SECURITY,
            severity = DiagnosticSeverity.ERROR,
            source = "AuthInit",
            message = reason
        )
        false
    }
}

private fun hasInitializedFirebaseApp(appCtx: Context): Boolean =
    runCatching { FirebaseApp.getApps(appCtx).isNotEmpty() }.getOrDefault(false)

private fun tryInitWithOptions(
    appCtx: Context,
    options: FirebaseOptions,
    tag: String,
    errors: MutableList<String>
): FirebaseApp? {
    return try {
        FirebaseApp.initializeApp(appCtx, options)
    } catch (e: IllegalStateException) {
        if (e.message?.contains("already exists", ignoreCase = true) == true &&
            hasInitializedFirebaseApp(appCtx)
        ) {
            runCatching { FirebaseApp.getInstance() }.getOrNull()
        } else {
            errors.add("$tag:${e.javaClass.simpleName}:${e.message?.take(80)}")
            Log.w("Auth", "$tag FirebaseApp.initializeApp(options) failed: ${e.message}", e)
            null
        }
    } catch (e: Throwable) {
        errors.add("$tag:${e.javaClass.simpleName}:${e.message?.take(80)}")
        Log.w("Auth", "$tag FirebaseApp.initializeApp(options) failed: ${e.message}", e)
        null
    }
}

internal fun buildFirebaseOptionsFromResources(context: Context, appCtx: Context = context.applicationContext ?: context): FirebaseOptions? {
    val appId = readFirebaseStringResource(context, appCtx, "google_app_id")?.takeIf { it.isNotBlank() } ?: return null
    val apiKey = readFirebaseStringResource(context, appCtx, "google_api_key")?.takeIf { it.isNotBlank() } ?: return null
    val projectId = readFirebaseStringResource(context, appCtx, "project_id")?.takeIf { it.isNotBlank() }
    val gcmSenderId = readFirebaseStringResource(context, appCtx, "gcm_defaultSenderId")?.takeIf { it.isNotBlank() }
    val storageBucket = readFirebaseStringResource(context, appCtx, "google_storage_bucket")?.takeIf { it.isNotBlank() }
    val databaseUrl = readFirebaseStringResource(context, appCtx, "firebase_database_url")?.takeIf { it.isNotBlank() }

    return FirebaseOptions.Builder()
        .setApplicationId(appId)
        .setApiKey(apiKey)
        .apply {
            if (projectId != null) setProjectId(projectId)
            if (gcmSenderId != null) setGcmSenderId(gcmSenderId)
            if (storageBucket != null) setStorageBucket(storageBucket)
            if (databaseUrl != null) setDatabaseUrl(databaseUrl)
        }
        .build()
}

internal fun safeFirebaseAuth(context: Context? = null): FirebaseAuth? {
    val appCtx = context?.applicationContext ?: context
    if (context != null && appCtx != null) {
        val initialized = ensureFirebaseInitialized(context)
        if (!initialized) {
            // Preserve the exact failure captured by ensureFirebaseInitialized instead of
            // overwriting it with "Default FirebaseApp is not initialized...".
            return null
        }
    }
    var failure: Throwable? = null
    val app = appCtx?.let { ctx ->
        runCatching { FirebaseApp.getApps(ctx).firstOrNull() }.getOrNull()
    }
    val candidates = listOf<() -> FirebaseAuth>(
        { if (app != null) FirebaseAuth.getInstance(app) else FirebaseAuth.getInstance() },
        { Firebase.auth },
        { FirebaseAuth.getInstance() }
    )
    for (provider in candidates) {
        val result = runCatching { provider() }
        val instance = result.getOrNull()
        if (instance != null) {
            lastFirebaseInitError = null
            return instance
        }
        failure = result.exceptionOrNull() ?: failure
    }
    val reason = failure?.let { "${it.javaClass.simpleName}: ${it.localizedMessage ?: "error"}" }
        ?: lastFirebaseInitError
        ?: "FirebaseAuth no disponible"
    lastFirebaseInitError = reason
    Log.e("Auth", "FirebaseAuth unavailable: $reason", failure)
    StudioDiagnosticsLog.record(
        category = DiagnosticCategory.SECURITY,
        severity = DiagnosticSeverity.ERROR,
        source = "AuthInit",
        message = "FirebaseAuth unavailable: $reason"
    )
    return null
}

private fun readFirebaseStringResource(context: Context, appCtx: Context, name: String): String? {
    val packages = linkedSetOf(
        appCtx.packageName,
        context.packageName,
        appCtx.applicationInfo?.packageName.orEmpty(),
        BuildConfig.APPLICATION_ID,
        "com.example"
    ).filter { it.isNotBlank() }

    val resourcesList = linkedSetOf(appCtx.resources, context.resources)
    for (res in resourcesList) {
        for (pkg in packages) {
            val resId = runCatching { res.getIdentifier(name, "string", pkg) }.getOrDefault(0)
            if (resId != 0) {
                val value = runCatching { res.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
                if (value != null) return value
            }
        }
    }

    // Safe reflection fallback on compiled R.string (handles wrapped Contexts / resource splits)
    val reflectedId = runCatching {
        val rStringClass = Class.forName("com.example.R\$string")
        rStringClass.getField(name).getInt(null)
    }.getOrDefault(0)
    if (reflectedId != 0) {
        for (res in resourcesList) {
            val value = runCatching { res.getString(reflectedId) }.getOrNull()?.takeIf { it.isNotBlank() }
            if (value != null) return value
        }
    }
    return null
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext?.findActivity()
    else -> null
}

internal fun FirebaseAuth?.safeAuthStateFlow(): Flow<FirebaseUser?> {
    val auth = this ?: return flowOf(null)
    return callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose {
            runCatching { auth.removeAuthStateListener(listener) }
        }
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
    onAuthUserResolved: (FirebaseUser) -> Unit = {}
) {
    val auth = safeFirebaseAuth(context)
    if (auth == null) {
        onUnauthenticated()
        return
    }
    auth.currentUser?.let { existing ->
        onAuthUserResolved(existing)
        onAuthSuccess()
        return
    }
    val cm = credentialManager ?: run {
        onUnauthenticated()
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = cm.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val result = withTimeout(15_000L) {
                    auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                }
                val signedUser = result.user ?: auth.currentUser
                if (signedUser != null) {
                    onAuthUserResolved(signedUser)
                    onAuthSuccess()
                } else {
                    onUnauthenticated()
                }
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
    onAuthUserResolved: (FirebaseUser) -> Unit = {}
) {
    val auth = safeFirebaseAuth(context)
    if (auth == null) {
        val detail = lastFirebaseInitError?.take(220)
        val msg = if (!detail.isNullOrBlank()) {
            "Servicio de cuenta no disponible ($detail). Usa «Entrar gratis sin cuenta»."
        } else {
            "Servicio de cuenta no disponible en este momento. Usa «Entrar gratis sin cuenta»."
        }
        onAuthError(msg)
        return
    }
    val cm = credentialManager
    if (cm == null) {
        onAuthError("Administrador de credenciales no disponible. Usa «Entrar gratis sin cuenta».")
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onAuthError("Falta la configuración de Google Sign-In (default_web_client_id)")
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Contexto de actividad no disponible para iniciar sesión")
        return
    }

    scope.launch {
        try {
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val primaryRequest = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val cred = cm.getCredential(activity, primaryRequest).credential
            completeGoogleCredentialSignIn(
                auth = auth,
                cred = cred,
                onAuthUserResolved = onAuthUserResolved,
                onAuthSuccess = onAuthSuccess,
                onAuthError = onAuthError
            )
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
            StudioDiagnosticsLog.record(
                category = DiagnosticCategory.SECURITY,
                severity = DiagnosticSeverity.WARN,
                source = "GoogleSignIn",
                message = "Primary cancelled: ${e.type} ${e.message.orEmpty().take(80)}"
            )
            onAuthCancelled()
        } catch (primaryError: Exception) {
            Log.w("Auth", "Primary GetSignInWithGoogleOption failed, trying GetGoogleIdOption", primaryError)
            StudioDiagnosticsLog.record(
                category = DiagnosticCategory.SECURITY,
                severity = DiagnosticSeverity.WARN,
                source = "GoogleSignIn",
                message = "Primary failed (${primaryError.javaClass.simpleName}): ${primaryError.localizedMessage.orEmpty().take(120)}"
            )
            try {
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                val cred = cm.getCredential(activity, fallbackRequest).credential
                completeGoogleCredentialSignIn(
                    auth = auth,
                    cred = cred,
                    onAuthUserResolved = onAuthUserResolved,
                    onAuthSuccess = onAuthSuccess,
                    onAuthError = onAuthError
                )
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
                StudioDiagnosticsLog.record(
                    category = DiagnosticCategory.SECURITY,
                    severity = DiagnosticSeverity.WARN,
                    source = "GoogleSignIn",
                    message = "Fallback cancelled: ${e.type} ${e.message.orEmpty().take(80)}"
                )
                onAuthCancelled()
            } catch (fallbackError: Exception) {
                Log.e("Auth", "Google Sign-In failed after fallback", fallbackError)
                StudioDiagnosticsLog.record(
                    category = DiagnosticCategory.SECURITY,
                    severity = DiagnosticSeverity.ERROR,
                    source = "GoogleSignIn",
                    message = "Fallback failed (${fallbackError.javaClass.simpleName}): ${fallbackError.localizedMessage.orEmpty().take(140)}"
                )
                onAuthError(
                    "No se pudo conectar Google en este dispositivo (${fallbackError.javaClass.simpleName}: ${fallbackError.localizedMessage ?: "error de acceso"}). Usa «Entrar gratis sin cuenta» para acceder de inmediato."
                )
            }
        }
    }
}

private suspend fun completeGoogleCredentialSignIn(
    auth: FirebaseAuth,
    cred: androidx.credentials.Credential,
    onAuthUserResolved: (FirebaseUser) -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        val result = withTimeout(15_000L) {
            auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        }
        val signedUser = result.user ?: auth.currentUser
        if (signedUser != null) {
            onAuthUserResolved(signedUser)
            onAuthSuccess()
        } else {
            val msg = "Google confirmó tu cuenta, pero Firebase no creó la sesión. Intenta de nuevo o entra sin cuenta."
            StudioDiagnosticsLog.record(
                category = DiagnosticCategory.SECURITY,
                severity = DiagnosticSeverity.ERROR,
                source = "GoogleSignIn",
                message = msg
            )
            onAuthError(msg)
        }
    } else {
        onAuthError("Tipo de credencial inesperado (${cred.type}). Puedes entrar gratis sin cuenta.")
    }
}

fun signOut(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { safeFirebaseAuth()?.signOut() }
                onSignOutComplete()
            }
        }
    }
}

internal fun resolveDefaultWebClientId(context: Context): String? {
    val appCtx = context.applicationContext ?: context
    return readFirebaseStringResource(context, appCtx, "default_web_client_id")
}
