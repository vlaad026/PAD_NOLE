package com.example.nole.features.chats.domain.model

// MENSAJE
data class ChatMessage(
    val id: Int,
    val text: String,
    val fromSeller: Boolean,
    val sentAtMillis: Long = 0L,
    val remoteId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
)