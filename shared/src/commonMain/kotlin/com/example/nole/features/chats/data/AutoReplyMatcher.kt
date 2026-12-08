package com.example.nole.features.chats.data

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import nole.shared.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

// CLASE QUE GENERA RESPUESTAS AUTOMÁTICAS EN EL CHAT LEYENDO LAS REGLAS DE AUTO_REPLIES.JSON
@OptIn(ExperimentalResourceApi::class)
internal class AutoReplyMatcher {
    private val json = Json { ignoreUnknownKeys = true }
    // MUTEX PARA EVITAR QUE SE LEA EL JSON DOS VECES A LA VEZ DESDE DISTINTAS CORRUTINAS
    private val loadMutex = Mutex()
    private var cachedRules: List<AutoReplyRule>? = null

    // BUSCA SI EL MENSAJE DEL USUARIO CONTIENE ALGUNA PALABRA CLAVE (SIN IMPORTAR MAYÚSCULAS,
    // ACENTOS NI SIGNOS) Y DEVUELVE HASTA 2 RESPUESTAS AUTOMÁTICAS ASOCIADAS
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

    // CARGA Y GUARDA EN CACHÉ LAS REGLAS DESDE EL ARCHIVO FILES/AUTO_REPLIES.JSON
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

// MODELO SERIALIZABLE DE CADA REGLA DEL JSON: PALABRA DISPARADORA Y LISTA DE RESPUESTAS
@Serializable
private data class AutoReplyRule(
    val trigger: String = "",
    val replies: List<String> = emptyList(),
)

// NORMALIZA UN TEXTO PASÁNDOLO A MINÚSCULAS, QUITANDO TILDES Y SUSTITUYENDO SÍMBOLOS POR ESPACIOS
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