package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuthInitializationTest {

    @Test
    fun firebaseResourcesAndAuthInitializeCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appIdRes = context.resources.getIdentifier("google_app_id", "string", context.packageName)
        val apiKeyRes = context.resources.getIdentifier("google_api_key", "string", context.packageName)
        val webClientRes = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        println("appIdRes=$appIdRes apiKeyRes=$apiKeyRes webClientRes=$webClientRes")
        assertTrue("google_app_id missing", appIdRes != 0)
        assertTrue("google_api_key missing", apiKeyRes != 0)
        assertTrue("default_web_client_id missing", webClientRes != 0)

        val app = FirebaseApp.getApps(context).firstOrNull() ?: FirebaseApp.initializeApp(context)
        println("firebaseApp=$app")
        assertNotNull("FirebaseApp failed to initialize", app)

        val authViaExt = runCatching { Firebase.auth }.onFailure { it.printStackTrace() }.getOrNull()
        val authViaJava = runCatching { FirebaseAuth.getInstance(app!!) }.onFailure { it.printStackTrace() }.getOrNull()
        println("authViaExt=$authViaExt authViaJava=$authViaJava")
        assertNotNull("FirebaseAuth must initialize", authViaJava ?: authViaExt)

        assertTrue("ensureFirebaseInitialized failed", com.example.ui.auth.ensureFirebaseInitialized(context))
        val manualOptions = com.example.ui.auth.buildFirebaseOptionsFromResources(context)
        assertNotNull("buildFirebaseOptionsFromResources returned null", manualOptions)
        assertTrue("manualOptions applicationId blank", !manualOptions?.applicationId.isNullOrBlank())
        assertTrue("manualOptions apiKey blank", !manualOptions?.apiKey.isNullOrBlank())
        assertTrue("manualOptions projectId blank", !manualOptions?.projectId.isNullOrBlank())

        val webClientId = com.example.ui.auth.resolveDefaultWebClientId(context)
        assertTrue("resolveDefaultWebClientId blank", !webClientId.isNullOrBlank())

        val safeAuth = com.example.ui.auth.safeFirebaseAuth(context)
        assertNotNull("safeFirebaseAuth returned null: ${com.example.ui.auth.lastFirebaseInitError}", safeAuth)
        assertTrue(
            "Unexpected init error: ${com.example.ui.auth.lastFirebaseInitError}",
            com.example.ui.auth.lastFirebaseInitError == null
        )
    }
}
