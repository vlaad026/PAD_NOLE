package com.example.nole.features.marketplace.domain.repository

import com.example.nole.features.auth.domain.model.User
import com.example.nole.features.chats.domain.model.ChatMessage
import com.example.nole.features.marketplace.domain.model.CatalogItem
import kotlinx.coroutines.flow.StateFlow

interface MarketplaceRepository {
    val items: StateFlow<List<CatalogItem>>
    val messages: StateFlow<Map<String, List<ChatMessage>>>
    val currentUser: StateFlow<User?>

    fun start()
    suspend fun login(emailOrUsername: String, password: String): String?
    suspend fun register(username: String, email: String, password: String): String?
    fun logout()
    /** Reinicia catálogo y chats demo en memoria sin cerrar la sesión activa. */
    suspend fun resetDemoData(): Boolean
    suspend fun markSold(productId: String): Boolean
    suspend fun publish(item: CatalogItem): Boolean
    suspend fun sendMessage(productId: String, text: String): Boolean
}
