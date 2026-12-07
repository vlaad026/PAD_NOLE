package com.example.nole.features.settings.data.repository

import com.example.nole.features.settings.domain.model.UserPreferences
import com.example.nole.features.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Preferencias de sesión en memoria. Vive como singleton en [com.example.nole.di.AppContainer]
 * para sobrevivir a la destrucción de
 * [com.example.nole.features.settings.presentation.SettingsViewModel] al navegar atrás.
 */
class InMemorySettingsRepositoryImpl : SettingsRepository {

    private val _preferences = MutableStateFlow(UserPreferences())
    override val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    override fun savePreferences(
        notificationsEnabled: Boolean,
        demoModeEnabled: Boolean,
    ) {
        _preferences.update {
            it.copy(
                notificationsEnabled = notificationsEnabled,
                demoModeEnabled = demoModeEnabled,
            )
        }
    }
}
