package com.example.nole.features.chats.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nole.features.marketplace.domain.repository.MarketplaceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// VIEWMODEL DE LA BANDEJA DE ENTRADA: FILTRA Y ORDENA LAS CONVERSACIONES DEL USUARIO ACTUAL
class ChatsViewModel(
    private val repository: MarketplaceRepository,
) : ViewModel() {

    // COMBINA CATÁLOGO, MENSAJES Y SESIÓN ACTIVA PARA CONSTRUIR LA LISTA DE CHATS EN TIEMPO REAL
    val state: StateFlow<ChatsUiState> = combine(
        repository.items,
        repository.messages,
        repository.currentUser,
    ) { items, messages, user ->
        if (user == null) {
            ChatsUiState()
        } else {
            // FILTRA SOLO LOS PRODUCTOS DONDE EL USUARIO HA ENVIADO O RECIBIDO MENSAJES
            // Y SE QUEDA CON EL ÚLTIMO MENSAJE DE CADA HILO PARA MOSTRARLO EN LA PREVIEW
            val conversations = items.mapNotNull { item ->
                val thread = messages[item.id].orEmpty().filter { message ->
                    message.senderId == user.id || message.receiverId == user.id
                }
                if (thread.isEmpty()) {
                    null
                } else {
                    val last = thread.maxBy { it.sentAtMillis }
                    ChatConversation(
                        productId = item.id,
                        sellerUsername = item.sellerUsername,
                        lastMessage = last.text,
                        lastActivityAt = last.sentAtMillis,
                    )
                }
            }.sortedByDescending { it.lastActivityAt }
            ChatsUiState(conversations = conversations)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ChatsUiState(),
    )

    // LAS ACCIONES DE NAVEGACIÓN (VOLVER, INICIO Y ABRIR CHAT) SE GESTIONAN EN CHATSSCREENROOT
    fun onAction(action: ChatsAction) {
        when (action) {
            ChatsAction.OnBackClick,
            ChatsAction.OnHomeClick,
            is ChatsAction.OnChatClick -> Unit
        }
    }
}