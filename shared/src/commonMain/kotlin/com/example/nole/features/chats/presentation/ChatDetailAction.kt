package com.example.nole.features.chats.presentation

sealed interface ChatDetailAction {
    data object OnBackClick : ChatDetailAction
    data class DraftChanged(val message: String) : ChatDetailAction
    data object SendMessage : ChatDetailAction
    data object FeedbackConsumed : ChatDetailAction
}
