package com.example.nole.features.marketplace.data.repository

import com.example.nole.core.util.sha256Hex
import com.example.nole.features.auth.domain.model.User
import com.example.nole.features.chats.data.AutoReplyMatcher
import com.example.nole.features.chats.domain.model.ChatMessage
import com.example.nole.features.marketplace.domain.model.CatalogItem
import com.example.nole.features.marketplace.domain.repository.MarketplaceRepository
import com.example.nole.ioDispatcher
import kotlin.uuid.Uuid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import nole.shared.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlin.time.Clock

/**
 * Repositorio demo en RAM: el catálogo, compras y chats viven solo durante la sesión
 * del proceso y se reinician al cerrar/reabrir la app.
 */
@OptIn(ExperimentalResourceApi::class)
class InMemoryMarketplaceRepositoryImpl : MarketplaceRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val autoReplyMatcher = AutoReplyMatcher()
    private val scope = CoroutineScope(ioDispatcher + SupervisorJob())
    private val seedMutex = Mutex()

    private var started = false
    private var seedLoaded = false
    private var sessionGeneration = 0
    private var nextMessageId = 1

    private val users = mutableListOf<DemoUser>()

    private val _items = MutableStateFlow<List<CatalogItem>>(emptyList())
    override val items: StateFlow<List<CatalogItem>> = _items.asStateFlow()

    private val _messages = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())
    override val messages: StateFlow<Map<String, List<ChatMessage>>> = _messages.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    override fun logout() {
        sessionGeneration += 1
        _messages.value = emptyMap()
        _currentUser.value = null
    }

    override fun start() {
        if (started) return
        started = true
        scope.launch {
            try {
                loadSeed()
            } catch (error: Exception) {
                println("NOLE in-memory seed: ${error.message}")
            }
        }
    }

    override suspend fun login(emailOrUsername: String, password: String): String? =
        withContext(Dispatchers.Default) {
            val key = emailOrUsername.trim()
            if (key.isEmpty() || password.isEmpty()) {
                return@withContext "Por favor, rellena todos los campos"
            }
            ensureSeedLoaded()
            val hash = sha256Hex(password)
            val match = users.firstOrNull { user ->
                (user.email.equals(key, ignoreCase = true) ||
                    user.username.equals(key, ignoreCase = true)) &&
                    user.passwordHash == hash
            } ?: return@withContext "Correo o contraseña incorrectos"
            beginSession(User(id = match.id, username = match.username, email = match.email))
            null
        }

    override suspend fun register(username: String, email: String, password: String): String? =
        withContext(Dispatchers.Default) {
            val cleanEmail = email.trim()
            if (cleanEmail.isEmpty() || password.isEmpty()) {
                return@withContext "Por favor, rellena todos los campos"
            }
            ensureSeedLoaded()
            if (users.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
                return@withContext "Ese correo ya está registrado"
            }
            val chosenUsername = availableUsername(username, cleanEmail)
            val user = DemoUser(
                id = newId(),
                username = chosenUsername,
                email = cleanEmail,
                passwordHash = sha256Hex(password),
            )
            users += user
            beginSession(User(id = user.id, username = user.username, email = user.email))
            null
        }

    override suspend fun markSold(productId: String): Boolean = withContext(Dispatchers.Default) {
        val current = _items.value.find { it.id == productId } ?: return@withContext false
        if (current.isSold) return@withContext false
        _items.update { list ->
            list.map { item ->
                if (item.id == productId) item.copy(isSold = true) else item
            }
        }
        true
    }

    override suspend fun publish(item: CatalogItem): Boolean = withContext(Dispatchers.Default) {
        val seller = _currentUser.value ?: return@withContext false
        val sellerId = item.sellerId.ifBlank { seller.id }
        if (sellerId.isBlank()) return@withContext false
        val published = item.copy(
            id = item.id.ifBlank { newId() },
            sellerId = sellerId,
            sellerName = item.sellerName.ifBlank { seller.username },
            images = item.gallery,
            isSold = false,
        )
        _items.update { it + published }
        true
    }

    override suspend fun sendMessage(productId: String, text: String): Boolean =
        withContext(Dispatchers.Default) {
            val clean = text.trim()
            if (clean.isEmpty()) return@withContext false
            val sender = _currentUser.value ?: return@withContext false
            val item = _items.value.find { it.id == productId } ?: return@withContext false
            val receiverId = resolveReceiver(productId, sender.id, item.sellerId)
                ?: return@withContext false
            appendMessage(
                ChatMessage(
                    id = nextMessageId++,
                    text = clean,
                    fromSeller = sender.id == item.sellerId,
                    sentAtMillis = Clock.System.now().toEpochMilliseconds(),
                    remoteId = newId(),
                    senderId = sender.id,
                    receiverId = receiverId,
                ),
                productId = productId,
            )
            scheduleAutoReplies(
                productId = productId,
                text = clean,
                buyerId = sender.id,
                sellerId = item.sellerId,
            )
            true
        }

    private suspend fun scheduleAutoReplies(
        productId: String,
        text: String,
        buyerId: String,
        sellerId: String,
    ) {
        if (sellerId.isBlank() || sellerId == buyerId) return
        val replies = autoReplyMatcher.findReplies(text)
        if (replies.isEmpty()) return
        val generation = sessionGeneration
        scope.launch {
            for (reply in replies) {
                delay(1000L)
                if (generation != sessionGeneration) return@launch
                appendMessage(
                    ChatMessage(
                        id = nextMessageId++,
                        text = reply,
                        fromSeller = true,
                        sentAtMillis = Clock.System.now().toEpochMilliseconds(),
                        remoteId = newId(),
                        senderId = sellerId,
                        receiverId = buyerId,
                    ),
                    productId = productId,
                )
            }
        }
    }

    private fun beginSession(user: User) {
        sessionGeneration += 1
        _messages.value = emptyMap()
        _currentUser.value = user
    }

    private fun appendMessage(message: ChatMessage, productId: String) {
        _messages.update { current ->
            val existing = current[productId].orEmpty()
            if (message.remoteId.isNotEmpty() && existing.any { it.remoteId == message.remoteId }) {
                return@update current
            }
            current + (productId to (existing + message))
        }
    }

    private fun resolveReceiver(productId: String, senderId: String, sellerId: String): String? {
        if (sellerId.isBlank()) return null
        if (senderId != sellerId) return sellerId
        val thread = _messages.value[productId].orEmpty()
        return thread.firstNotNullOfOrNull { message ->
            when {
                message.senderId.isNotEmpty() && message.senderId != senderId -> message.senderId
                message.receiverId.isNotEmpty() && message.receiverId != senderId -> message.receiverId
                else -> null
            }
        }
    }

    private fun availableUsername(requested: String, email: String): String {
        val base = requested.trim().ifBlank { email.substringBefore("@").trim() }.ifBlank { "user" }
        var candidate = base
        var attempt = 0
        while (users.any { it.username.equals(candidate, ignoreCase = true) }) {
            attempt += 1
            candidate = base + attempt
        }
        return candidate
    }

    private suspend fun ensureSeedLoaded() {
        if (seedLoaded) return
        loadSeed()
    }

    private suspend fun loadSeed() = withContext(Dispatchers.Default) {
        if (seedLoaded) return@withContext
        seedMutex.withLock {
            if (seedLoaded) return@withLock
            val seed = try {
                val bytes = Res.readBytes("files/local_catalog_seed.json")
                json.decodeFromString<LocalCatalogSeed>(bytes.decodeToString())
            } catch (error: Exception) {
                println("NOLE in-memory seed: ${error.message}")
                LocalCatalogSeed()
            }
            users.clear()
            users += seed.users.map { row ->
                DemoUser(
                    id = row.id.ifBlank { newId() },
                    username = row.username,
                    email = row.email,
                    passwordHash = sha256Hex(row.password),
                )
            }
            _items.value = seed.items.map { row ->
                CatalogItem(
                    id = row.id.ifBlank { newId() },
                    sellerId = row.sellerId,
                    sellerName = row.sellerName,
                    title = row.title,
                    description = row.description,
                    price = row.price,
                    category = row.category,
                    subCategory = row.subCategory,
                    condition = row.condition,
                    imageName = row.imageName,
                    images = row.images.ifEmpty {
                        listOf(row.imageName).filter { it.isNotBlank() }
                    },
                    isSold = row.isSold,
                )
            }
            seedLoaded = true
        }
    }

    private fun newId(): String = Uuid.random().toString()
}

private data class DemoUser(
    val id: String,
    val username: String,
    val email: String,
    val passwordHash: String,
)

@Serializable
private data class LocalCatalogSeed(
    val users: List<SeedUser> = emptyList(),
    val items: List<SeedCatalogItem> = emptyList(),
)

@Serializable
private data class SeedUser(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
)

@Serializable
private data class SeedCatalogItem(
    val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = "",
    val subCategory: String = "",
    val condition: String = "",
    val imageName: String = "",
    val images: List<String> = emptyList(),
    val isSold: Boolean = false,
)
