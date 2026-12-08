package com.example.nole.features.settings.presentation

data class SettingsUiState(
    val displayName: String = "",
    val email: String = "",
    val notificationsEnabled: Boolean = true,
    val hasUnsavedChanges: Boolean = false,
    val isResetting: Boolean = false,
    val showResetConfirm: Boolean = false,
    val statusMessage: String? = null,
)