package com.example.nole.features.auth.data

import com.example.nole.core.util.sha256Hex
import com.example.nole.features.auth.domain.model.User
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Sesión y usuarios en RAM para el demo in-memory.
 * [registeredUsers] sobrevive a [logout]; solo [currentUser] se limpia al cerrar sesión.
 */
class InMemoryAuthRepository {

    private val _registeredUsers = MutableStateFlow<List<StoredUser>>(emptyList())
    val registeredUsers: StateFlow<List<StoredUser>> = _registeredUsers.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val isLoggedIn: Boolean
        get() = _currentUser.value != null

    fun logout() {
        // Solo cierra sesión activa; nunca vacía registeredUsers.
        _currentUser.value = null
    }

    fun beginSession(user: User) {
        _currentUser.value = user
    }

    /**
     * Actualiza el nombre visible del usuario en sesión y en [registeredUsers].
     * @return mensaje de error, o null si ok.
     */
    fun updateDisplayName(displayName: String): String? {
        val user = _currentUser.value ?: return "No hay sesión activa"
        val clean = displayName.trim()
        if (clean.isEmpty()) {
            return "El nombre no puede estar vacío"
        }
        val taken = _registeredUsers.value.any {
            it.id != user.id && it.username.equals(clean, ignoreCase = true)
        }
        if (taken) {
            return "Ese nombre ya está en uso"
        }
        _registeredUsers.update { list ->
            list.map { row ->
                if (row.id == user.id) row.copy(username = clean) else row
            }
        }
        _currentUser.value = user.copy(username = clean)
        return null
    }

    /**
     * Carga usuarios seed sin borrar cuentas registradas en este proceso.
     * Si hay colisión de email, prevalece el usuario ya registrado.
     */
    fun replaceSeedUsers(seed: List<StoredUser>) {
        _registeredUsers.update { existing ->
            val byEmail = linkedMapOf<String, StoredUser>()
            for (row in seed) {
                val email = row.email.trim().lowercase()
                if (email.isEmpty()) continue
                byEmail[email] = row.copy(email = email)
            }
            for (user in existing) {
                byEmail[user.email.lowercase()] = user
            }
            byEmail.values.toList()
        }
    }

    fun login(emailOrUsername: String, password: String): String? {
        val key = emailOrUsername.trim()
        if (key.isEmpty() || password.isEmpty()) {
            return "Por favor, rellena todos los campos"
        }
        val emailKey = key.lowercase()
        val hash = sha256Hex(password)
        val match = _registeredUsers.value.firstOrNull { user ->
            (user.email == emailKey || user.username.equals(key, ignoreCase = true)) &&
                user.passwordHash == hash
        } ?: return "Correo o contraseña incorrectos"
        beginSession(User(id = match.id, username = match.username, email = match.email))
        return null
    }

    fun register(username: String, email: String, password: String): String? {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return "Por favor, rellena todos los campos"
        }
        if (_registeredUsers.value.any { it.email == cleanEmail }) {
            return "Ese correo ya está registrado"
        }
        val chosenUsername = availableUsername(username, cleanEmail)
        val stored = StoredUser(
            id = Uuid.random().toString(),
            username = chosenUsername,
            email = cleanEmail,
            passwordHash = sha256Hex(password),
        )
        _registeredUsers.update { it + stored }
        beginSession(User(id = stored.id, username = stored.username, email = stored.email))
        return null
    }

    private fun availableUsername(requested: String, email: String): String {
        val users = _registeredUsers.value
        val base = requested.trim().ifBlank { email.substringBefore("@").trim() }.ifBlank { "user" }
        var candidate = base
        var attempt = 0
        while (users.any { it.username.equals(candidate, ignoreCase = true) }) {
            attempt += 1
            candidate = base + attempt
        }
        return candidate
    }
}

data class StoredUser(
    val id: String,
    val username: String,
    val email: String,
    val passwordHash: String,
)
