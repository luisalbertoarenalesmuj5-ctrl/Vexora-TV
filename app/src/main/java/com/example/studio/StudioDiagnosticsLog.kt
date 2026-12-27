package com.example.studio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedDeque

enum class DiagnosticCategory(val labelEs: String) {
    PLAYBACK("Reproducción"),
    NETWORK("Conexión"),
    FIRESTORE("Servidor"),
    UI_ACTION("Interfaz"),
    SECURITY("Seguridad"),
    SYSTEM("Sistema")
}

enum class DiagnosticSeverity(val labelEs: String) {
    INFO("Info"),
    WARN("Aviso"),
    ERROR("Error"),
    CRITICAL("Crítico")
}

data class StudioDiagnosticEvent(
    val id: String = UUID.randomUUID().toString().take(8),
    val timestampMs: Long = System.currentTimeMillis(),
    val category: DiagnosticCategory,
    val severity: DiagnosticSeverity,
    val source: String,
    val message: String
) {
    fun formattedTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timestampMs))
    }
}

/**
 * Bounded thread-safe ring buffer capturing real runtime errors and telemetry
 * inside Vexora TV for inspection and AI-assisted repair in VEXORA TV STUDIO.
 */
object StudioDiagnosticsLog {
    private const val MAX_EVENTS = 80
    private val deque = ConcurrentLinkedDeque<StudioDiagnosticEvent>()
    private val _events = MutableStateFlow<List<StudioDiagnosticEvent>>(emptyList())
    val events: StateFlow<List<StudioDiagnosticEvent>> = _events.asStateFlow()

    fun record(
        category: DiagnosticCategory,
        severity: DiagnosticSeverity,
        source: String,
        message: String
    ) {
        val sanitized = message.trim().take(400).ifBlank { "(sin detalle)" }
        val event = StudioDiagnosticEvent(
            category = category,
            severity = severity,
            source = source.trim().take(48).ifBlank { "App" },
            message = sanitized
        )
        deque.addFirst(event)
        while (deque.size > MAX_EVENTS) {
            deque.pollLast()
        }
        _events.value = deque.toList()
    }

    fun clear() {
        deque.clear()
        _events.value = emptyList()
    }

    fun buildDiagnosticsSummary(limit: Int = 20): String {
        val snapshot = deque.take(limit)
        if (snapshot.isEmpty()) {
            return "Sin errores críticos registrados en la sesión actual."
        }
        return snapshot.joinToString("\n") { ev ->
            "[${ev.formattedTime()}] [${ev.severity.name}] [${ev.category.name}] ${ev.source}: ${ev.message}"
        }
    }
}
