package com.example.nole.features.chats.data

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import nole.shared.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

@OptIn(ExperimentalResourceApi::class)
internal class AutoReplyMatcher {
    private val json = Json { ignoreUnknownKeys = true }
    private val loadMutex = Mutex()
    private var cachedRules: List<AutoReplyRule>? = null

    /**
     * Detecta palabras clave contenidas en la frase del usuario
     * (sin importar mayúsculas, acentos ni signos de puntuación).
     */
    suspend fun findReplies(messageText: String): List<String> {
        val normalizedMessage = messageText.normalizeForMatch()
        if (normalizedMessage.isBlank()) return emptyList()
        val rules = loadRules()
        val match = rules.firstOrNull { rule ->
            val trigger = rule.trigger.normalizeForMatch()
            trigger.isNotBlank() && normalizedMessage.contains(trigger)
        }
        return match?.replies.orEmpty().take(2)
    }

    private suspend fun loadRules(): List<AutoReplyRule> {
        cachedRules?.let { return it }
        return loadMutex.withLock {
            cachedRules?.let { return@withLock it }
            val loaded = try {
                val bytes = Res.readBytes("files/auto_replies.json")
                json.decodeFromString<List<AutoReplyRule>>(bytes.decodeToString())
            } catch (error: Exception) {
                println("NOLE autoReply: ${error.message}")
                emptyList()
            }
            cachedRules = loaded
            loaded
        }
    }
}

@Serializable
private data class AutoReplyRule(
    val trigger: String = "",
    val replies: List<String> = emptyList(),
)

private fun String.normalizeForMatch(): String {
    val folded = buildString(length) {
        for (char in lowercase()) {
            append(
                when (char) {
                    'á', 'à', 'ä', 'â' -> 'a'
                    'é', 'è', 'ë', 'ê' -> 'e'
                    'í', 'ì', 'ï', 'î' -> 'i'
                    'ó', 'ò', 'ö', 'ô' -> 'o'
                    'ú', 'ù', 'ü', 'û' -> 'u'
                    'ñ' -> 'n'
                    'ç' -> 'c'
                    else -> char
                },
            )
        }
    }
    return buildString(folded.length) {
        for (char in folded) {
            when {
                char.isLetterOrDigit() -> append(char)
                char.isWhitespace() -> append(' ')
                else -> append(' ')
            }
        }
    }.replace(Regex("\\s+"), " ").trim()
}
