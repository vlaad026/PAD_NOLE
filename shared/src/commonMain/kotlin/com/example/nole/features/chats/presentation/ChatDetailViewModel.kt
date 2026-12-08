package com.example.nole.features.chats.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nole.features.chats.domain.model.ChatMessage
import com.example.nole.features.marketplace.domain.repository.MarketplaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ESTADO LOCAL DE LA UI (BORRADOR DEL MENSAJE Y AVISOS EN PANTALLA)
private data class ChatDetailLocalState(
    val draftMessage: String = "",
    val feedbackMessage: String? = null,
)

// VIEWMODEL DEL DETALLE DEL CHAT: UNE LOS DATOS DEL PRODUCTO, LOS MENSAJES Y LA SESIÓN ACTUAL
class ChatDetailViewModel(
    private val productId: String,
    private val repository: MarketplaceRepository,
) : ViewModel() {

    private val local = MutableStateFlow(ChatDetailLocalState())

    // COMBINA CATÁLOGO, MENSAJES, USUARIO Y ESTADO LOCAL PARA CONSTRUIR EL ESTADO DE LA PANTALLA
    val state: StateFlow<ChatDetailUiState> = combine(
        repository.items,
        repository.messages,
        repository.currentUser,
        local,
    ) { items, messages, user, ui ->
        val item = items.find { it.id == productId }
        if (item == null) {
            ChatDetailUiState(productId = productId, isMissing = true)
        } else {
            val thread = messages[item.id].orEmpty()
            val ownListing = item.isOwnedBy(user?.id, user?.username)
            // SOLO SE PUEDE ESCRIBIR SI EL ANUNCIO NO ES PROPIO O SI YA HAY MENSAJES CON OTRO USUARIO
            val canCompose = !ownListing || hasExternalChatParticipant(thread, user?.id)
            ChatDetailUiState(
                productId = item.id,
                title = item.title,
                priceLabel = item.priceLabel,
                imageName = item.gallery.firstOrNull() ?: item.imageName,
                sellerUsername = item.sellerName,
                messages = thread,
                draftMessage = ui.draftMessage,
                isOwnListing = ownListing,
                canCompose = canCompose,
                feedbackMessage = ui.feedbackMessage,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ChatDetailUiState(productId = productId),
    )

    // GESTIONA LAS ACCIONES DEL USUARIO: ESCRIBIR BORRADOR, LIMPIAR AVISOS Y ENVIAR MENSAJE
    fun onAction(action: ChatDetailAction) {
        when (action) {
            ChatDetailAction.OnBackClick -> Unit
            is ChatDetailAction.DraftChanged -> local.update { it.copy(draftMessage = action.message) }
            ChatDetailAction.FeedbackConsumed -> local.update { it.copy(feedbackMessage = null) }
            ChatDetailAction.SendMessage -> {
                val text = local.value.draftMessage
                if (text.isBlank()) return
                val current = state.value
                val user = repository.currentUser.value
                if (!current.canCompose) {
                    local.update {
                        it.copy(feedbackMessage = "No puedes chatear en tu propio anuncio")
                    }
                    return
                }
                val loggedIn = user != null
                // ENVÍA EL MENSAJE AL REPOSITORIO Y LIMPIA EL CAMPO O MUESTRA ERROR SI FALLA
                viewModelScope.launch {
                    val sent = repository.sendMessage(productId, text)
                    local.update {
                        if (sent) {
                            it.copy(draftMessage = "")
                        } else {
                            it.copy(
                                feedbackMessage = if (loggedIn) {
                                    "No se ha podido enviar el mensaje"
                                } else {
                                    "Inicia sesión para enviar mensajes"
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // COMPRUEBA SI EN EL HILO DE MENSAJES PARTICIPA ALGUIEN DISTINTO AL USUARIO ACTUAL
    private fun hasExternalChatParticipant(
        messages: List<ChatMessage>,
        userId: String?,
    ): Boolean {
        if (userId.isNullOrBlank()) return false
        return messages.any { message ->
            (message.senderId.isNotBlank() && message.senderId != userId) ||
                    (message.receiverId.isNotBlank() && message.receiverId != userId)
        }
    }
}