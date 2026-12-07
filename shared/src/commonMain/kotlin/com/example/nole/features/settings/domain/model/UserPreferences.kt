package com.example.nole.features.settings.domain.model

data class UserPreferences(
    val notificationsEnabled: Boolean = true,
    val demoModeEnabled: Boolean = true,
)
