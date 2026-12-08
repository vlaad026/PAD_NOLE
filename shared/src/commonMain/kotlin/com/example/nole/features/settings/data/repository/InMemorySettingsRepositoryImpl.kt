package com.example.nole.features.settings.data.repository

import com.example.nole.features.settings.domain.model.UserPreferences
import com.example.nole.features.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// REPOSITORIO EN MEMORIA QUE GUARDA LAS PREFERENCIAS DEL USUARIO DURANTE LA SESIÓN.
// VIVE COMO SINGLETON EN APPCONTAINER PARA NO PERDERSE AL SALIR DE LA PANTALLA DE AJUSTES.
class InMemorySettingsRepositoryImpl : SettingsRepository {

    // FLUJO REACTIVO CON EL ESTADO ACTUAL DE LAS PREFERENCIAS
    private val _preferences = MutableStateFlow(UserPreferences())
    override val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    // ACTUALIZA EL ESTADO DE LAS NOTIFICACIONES EN MEMORIA
    override fun savePreferences(notificationsEnabled: Boolean) {
        _preferences.update {
            it.copy(notificationsEnabled = notificationsEnabled)
        }
    }
}