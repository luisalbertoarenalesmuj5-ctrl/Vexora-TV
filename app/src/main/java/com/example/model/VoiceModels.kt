package com.example.model

enum class AudioLanguageOption(
    val code: String,
    val labelEs: String,
    val shortBadge: String,
    val localeTag: String
) {
    SPANISH("es", "Español", "ES", "es-ES"),
    ENGLISH("en", "Inglés", "EN", "en-US"),
    PORTUGUESE("pt", "Portugués", "PT", "pt-BR"),
    FRENCH("fr", "Francés", "FR", "fr-FR"),
    ITALIAN("it", "Italiano", "IT", "it-IT"),
    GERMAN("de", "Alemán", "DE", "de-DE")
}

enum class VoicePreset(
    val id: String,
    val labelEs: String,
    val pitch: Float,
    val descriptionEs: String
) {
    ORIGINAL("original", "Natural", 1.0f, "Tono original sin alterar (1.0x)"),
    CINEMA_DEEP("cinema_deep", "Cine Grave", 0.80f, "Voz más cálida y profunda (0.80x)"),
    DARK_DEEP("dark_deep", "Terror Profunda", 0.65f, "Voz grave dramática (0.65x)"),
    CLEAR_BRIGHT("clear", "Clara / Aguda", 1.20f, "Diálogo más nítido y brillante (1.20x)"),
    ANIMATED("animated", "Animada", 1.38f, "Tono dinámico y ligero (1.38x)")
}

data class AudioTrackOption(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val languageCode: String?,
    val isSelected: Boolean
)

data class VoiceLanguageSettings(
    val selectedLanguage: AudioLanguageOption = AudioLanguageOption.SPANISH,
    val voiceByLanguage: Map<String, VoicePreset> = emptyMap(),
    val ttsVoiceNameByLanguage: Map<String, String> = emptyMap()
) {
    fun activeVoicePreset(language: AudioLanguageOption = selectedLanguage): VoicePreset =
        voiceByLanguage[language.code] ?: VoicePreset.ORIGINAL

    fun activeTtsVoiceName(language: AudioLanguageOption = selectedLanguage): String? =
        ttsVoiceNameByLanguage[language.code]
}
