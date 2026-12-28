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

@Volatile
internal var lastFirebaseInitError: String? = null
    private set

internal fun ensureFirebaseInitialized(context: Context): Boolean {
    val appCtx = context.applicationContext ?: context
    return try {
        if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
            lastFirebaseInitError = null
            return true
        }
        val primaryApp = runCatching { FirebaseApp.initializeApp(appCtx) }
            .onFailure { Log.w("Auth", "Primary FirebaseApp.initializeApp failed: ${it.message}") }
            .getOrNull()
        if (primaryApp != null || FirebaseApp.getApps(appCtx).isNotEmpty()) {
            lastFirebaseInitError = null
            return true
        }
        val options = runCatching { FirebaseOptions.fromResource(appCtx) }
            .onFailure { Log.w("Auth", "FirebaseOptions.fromResource failed: ${it.message}") }
            .getOrNull()
        if (options != null) {
            val fallbackApp = runCatching { FirebaseApp.initializeApp(appCtx, options) }
                .onFailure { Log.w("Auth", "Fallback FirebaseApp.initializeApp(options) failed: ${it.message}") }
                .getOrNull()
            if (fallbackApp != null || FirebaseApp.getApps(appCtx).isNotEmpty()) {
                lastFirebaseInitError = null
                return true
            }
        }
        val missing = buildList {
            if (!hasNonBlankStringResource(appCtx, "google_app_id")) add("google_app_id")
            if (!hasNonBlankStringResource(appCtx, "google_api_key")) add("google_api_key")
            if (!hasNonBlankStringResource(appCtx, "project_id")) add("project_id")
        }
        val reason = if (missing.isNotEmpty()) {
            "Faltan recursos Firebase: ${missing.joinToString(", ")}"
        } else {
            "FirebaseApp no pudo inicializarse"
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
        val reason = err.localizedMessage?.takeIf { it.isNotBlank() } ?: err.javaClass.simpleName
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

internal fun safeFirebaseAuth(context: Context? = null): FirebaseAuth? {
    val appCtx = context?.applicationContext ?: context
    if (appCtx != null) {
        ensureFirebaseInitialized(appCtx)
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
    val reason = failure?.localizedMessage?.takeIf { it.isNotBlank() }
        ?: lastFirebaseInitError
        ?: failure?.javaClass?.simpleName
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

private fun hasNonBlankStringResource(context: Context, name: String): Boolean {
    val resId = context.resources.getIdentifier(name, "string", context.packageName)
    if (resId == 0) return false
    return runCatching { context.getString(resId) }.getOrNull()?.isNotBlank() == true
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
    scope: CoroutineScope
) {
    val auth = safeFirebaseAuth(context)
    if (auth == null) {
        onUnauthenticated()
        return
    }
    if (auth.currentUser != null) {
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
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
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
    onAuthCancelled: () -> Unit = {}
) {
    val auth = safeFirebaseAuth(context)
    if (auth == null) {
        val detail = lastFirebaseInitError?.take(120)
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
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Tipo de credencial inesperado. Puedes entrar gratis sin cuenta.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (primaryError: Exception) {
            Log.w("Auth", "Primary GetSignInWithGoogleOption failed, trying GetGoogleIdOption", primaryError)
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
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                    onAuthSuccess()
                } else {
                    onAuthError("No se pudo validar tu cuenta Google. Entra gratis sin cuenta para ver TV al instante.")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
                onAuthCancelled()
            } catch (fallbackError: Exception) {
                Log.e("Auth", "Google Sign-In failed after fallback", fallbackError)
                onAuthError(
                    "No se pudo conectar Google en este dispositivo (${fallbackError.localizedMessage ?: "error de acceso"}). Usa «Entrar gratis sin cuenta» para acceder de inmediato."
                )
            }
        }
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

private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}
