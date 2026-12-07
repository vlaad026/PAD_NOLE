package com.example.nole.features.settings.domain.repository

import com.example.nole.features.settings.domain.model.UserPreferences
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val preferences: StateFlow<UserPreferences>

    fun savePreferences(
        notificationsEnabled: Boolean,
        demoModeEnabled: Boolean,
    )
}
