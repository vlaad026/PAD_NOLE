package com.example.nole.features.marketplace.presentation.exchange


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nole.features.marketplace.domain.repository.MarketplaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


private data class ExchangeLocalState(
    val imageIndex: Int = 0,
    val draftMessage: String = "",
    val showPurchaseDialog: Boolean = false,
    val purchaseMessage: String? = null,
)


class ExchangeViewModel(
    private val productId: String,
    private val repository: MarketplaceRepository,
) : ViewModel() {


    private val local = MutableStateFlow(ExchangeLocalState())


    val state: StateFlow<ExchangeUiState> = combine(
        repository.items,
        repository.messages,
        repository.currentUser,
        local,
    ) { items, messages, user, ui ->
        val item = items.find { it.id == productId }
        if (item == null) {
            ExchangeUiState(productId = productId, isMissing = true)
        } else {
            val gallery = item.gallery
            val index = if (gallery.isEmpty()) 0 else ui.imageIndex.mod(gallery.size)
            val ownListing = item.isOwnedBy(user?.id, user?.username)
            ExchangeUiState(
                productId = item.id,
                title = item.title,
                description = item.description,
                priceLabel = item.priceLabel,
                subCategory = item.subCategory,
                condition = item.condition,
                sellerUsername = item.sellerName,
                section = item.section,
                imageName = item.imageName,
                images = gallery,
                imageIndex = index,
                draftMessage = ui.draftMessage,
                messages = messages[item.id].orEmpty(),
                isSold = item.isSold,
                isOwnListing = ownListing,
                showPurchaseDialog = ui.showPurchaseDialog && !item.isSold && !ownListing,
                purchaseMessage = ui.purchaseMessage,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ExchangeUiState(productId = productId),
    )


    fun onAction(action: ExchangeAction) {
        when (action) {
            ExchangeAction.OnBackClick,
            ExchangeAction.OnNavigateToChats,
            ExchangeAction.OnNavigateToSettings,
            ExchangeAction.OnOpenChat -> Unit
            ExchangeAction.PreviousImage -> shiftImage(-1)
            ExchangeAction.NextImage -> shiftImage(1)
            is ExchangeAction.SelectImage -> local.update { it.copy(imageIndex = action.index) }
            ExchangeAction.BuyClick -> {
                val current = state.value
                if (current.isSold || current.isOwnListing) return
                local.update { it.copy(showPurchaseDialog = true) }
            }
            ExchangeAction.DismissPurchase -> local.update { it.copy(showPurchaseDialog = false) }
            ExchangeAction.ConfirmPurchase -> {
                if (state.value.isOwnListing) {
                    local.update {
                        it.copy(
                            showPurchaseDialog = false,
                            purchaseMessage = "No puedes comprar tu propio anuncio",
                        )
                    }
                    return
                }
                viewModelScope.launch {
                    val sold = repository.markSold(productId)
                    local.update {
                        it.copy(
                            showPurchaseDialog = false,
                            purchaseMessage = if (sold) "Compra realizada con éxito" else "No se ha podido completar la compra",
                        )
                    }
                }
            }
            ExchangeAction.PurchaseMessageConsumed -> local.update { it.copy(purchaseMessage = null) }
            is ExchangeAction.DraftChanged -> local.update { it.copy(draftMessage = action.message) }
            ExchangeAction.SendMessage -> {
                val text = local.value.draftMessage
                if (text.isBlank()) return
                val current = state.value
                val user = repository.currentUser.value
                if (current.isOwnListing && !hasExternalChatParticipant(current, user?.id)) {
                    local.update {
                        it.copy(purchaseMessage = "No puedes chatear en tu propio anuncio")
                    }
                    return
                }
                val loggedIn = user != null
                viewModelScope.launch {
                    val sent = repository.sendMessage(productId, text)
                    local.update {
                        if (sent) {
                            it.copy(draftMessage = "")
                        } else {
                            it.copy(
                                purchaseMessage = if (loggedIn) {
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

    private fun hasExternalChatParticipant(
        current: ExchangeUiState,
        userId: String?,
    ): Boolean {
        if (userId.isNullOrBlank()) return false
        return current.messages.any { message ->
            (message.senderId.isNotBlank() && message.senderId != userId) ||
                (message.receiverId.isNotBlank() && message.receiverId != userId)
        }
    }

    private fun shiftImage(delta: Int) {
        val count = state.value.images.size
        if (count <= 1) return
        local.update { state ->
            val next = (state.imageIndex + delta).mod(count)
            state.copy(imageIndex = next)
        }
    }
}
