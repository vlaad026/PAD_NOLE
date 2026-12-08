package com.example.nole.features.chats.presentation

import com.example.nole.features.chats.domain.model.ChatMessage

data class ChatDetailUiState(
    val productId: String = "",
    val title: String = "",
    val priceLabel: String = "",
    val imageName: String = "",
    val sellerUsername: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val draftMessage: String = "",
    val isOwnListing: Boolean = false,
    val canCompose: Boolean = true,
    val feedbackMessage: String? = null,
    val isMissing: Boolean = false,
)
