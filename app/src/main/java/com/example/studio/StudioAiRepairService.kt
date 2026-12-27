package com.example.studio

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class StudioAiRepairAnalysis(
    val issueSummary: String = "",
    val severity: String = "MEDIUM",
    val diagnosis: String = "",
    val proposedSolution: String = "",
    val proposedCodePatch: String = ""
)

interface StudioAiRepairService {
    suspend fun analyzeIssue(
        problemDescription: String,
        diagnosticsLogs: String
    ): Result<StudioAiRepairAnalysis>
}

/**
 * Production Firebase AI Logic implementation (Gemini via App Check, no API key).
 * Uses gemini-4-hydrogen with automatic fallback to gemini-3.5-flash-lite.
 */
class FirebaseAiStudioRepairService : StudioAiRepairService {

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val responseSchema = Schema.obj(
        mapOf(
            "issueSummary" to Schema.string("Resumen corto del problema detectado en español (máx 180 caracteres)"),
            "severity" to Schema.enumeration(listOf("LOW", "MEDIUM", "HIGH", "CRITICAL"), "Severidad del fallo"),
            "diagnosis" to Schema.string("Análisis técnico de causa raíz en español"),
            "proposedSolution" to Schema.string("Pasos concretos para reparar y validar en Vexora TV"),
            "proposedCodePatch" to Schema.string("Propuesta de código Kotlin/Compose o regla para revisión del administrador")
        )
    )

    override suspend fun analyzeIssue(
        problemDescription: String,
        diagnosticsLogs: String
    ): Result<StudioAiRepairAnalysis> = withContext(Dispatchers.IO) {
        val prompt = buildString {
            appendLine("Eres el asistente técnico de VEXORA TV STUDIO (app Android Kotlin + Jetpack Compose + Media3 ExoPlayer + Firestore).")
            appendLine("Analiza el problema reportado y los registros reales de diagnóstico.")
            appendLine("Propón una causa raíz clara, solución accionable y parche Kotlin/Compose conciso para revisión manual de los dos administradores.")
            appendLine("Nunca sugieras desactivar autenticación, reglas de seguridad ni cargar código dinámico (DCL).")
            appendLine()
            appendLine("Problema reportado:")
            appendLine(problemDescription.trim().take(1200))
            appendLine()
            appendLine("Registros recientes de la app:")
            appendLine(diagnosticsLogs.trim().take(3500))
        }

        val models = listOf(
            "gemini-4-hydrogen" to ThinkingLevel.LOW,
            "gemini-3.5-flash-lite" to ThinkingLevel.MINIMAL
        )

        var lastError: Throwable? = null
        for ((modelName, thinkingLevel) in models) {
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = modelName,
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                        responseSchema = this@FirebaseAiStudioRepairService.responseSchema
                        thinkingConfig = thinkingConfig {
                            this.thinkingLevel = thinkingLevel
                        }
                    }
                )
                val response = model.generateContent(prompt)
                val rawText = response.text?.trim().orEmpty()
                if (rawText.isBlank()) {
                    throw IllegalStateException("La respuesta de IA llegó vacía ($modelName).")
                }
                val parsed = jsonParser.decodeFromString<StudioAiRepairAnalysis>(rawText)
                val normalizedSeverity = parsed.severity.uppercase().takeIf {
                    it in setOf("LOW", "MEDIUM", "HIGH", "CRITICAL")
                } ?: "MEDIUM"
                return@withContext Result.success(
                    parsed.copy(
                        issueSummary = parsed.issueSummary.ifBlank { problemDescription.take(120) }.take(300),
                        severity = normalizedSeverity,
                        diagnosis = parsed.diagnosis.ifBlank { "Diagnóstico completado sin detalles adicionales." }.take(2000),
                        proposedSolution = parsed.proposedSolution.ifBlank { "Revisar registros y aplicar el parche sugerido." }.take(2000),
                        proposedCodePatch = parsed.proposedCodePatch.take(6000)
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                StudioDiagnosticsLog.record(
                    category = DiagnosticCategory.SYSTEM,
                    severity = DiagnosticSeverity.WARN,
                    source = "StudioAI:$modelName",
                    message = e.localizedMessage ?: e.javaClass.simpleName
                )
            }
        }

        val friendlyMsg = when {
            lastError?.message?.contains("403", ignoreCase = true) == true ||
                lastError?.message?.contains("App Check", ignoreCase = true) == true ||
                lastError?.message?.contains("API", ignoreCase = true) == true ->
                "Firebase AI Logic aún no está activado en el proyecto. Confirma la configuración de Firebase AI Logic en AI Studio para habilitar el análisis en vivo con Gemini."
            else ->
                lastError?.localizedMessage
                    ?: "No se pudo conectar con Firebase AI Logic. Verifica tu conexión e inténtalo de nuevo."
        }
        Result.failure(IllegalStateException(friendlyMsg, lastError))
    }
}
