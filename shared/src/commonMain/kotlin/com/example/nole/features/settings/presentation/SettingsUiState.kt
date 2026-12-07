package com.example.nole.features.settings.presentation

data class SettingsUiState(
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val notificationsEnabled: Boolean = true,
    val demoModeEnabled: Boolean = true,
    val hasUnsavedChanges: Boolean = false,
    val isResetting: Boolean = false,
    val statusMessage: String? = null,
)
