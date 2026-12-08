package com.example.nole.features.auth.data

import com.example.nole.core.util.sha256Hex
import com.example.nole.features.auth.domain.model.User
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// REPOSITORIO EN MEMORIA (RAM) QUE GESTIONA LOS USUARIOS REGISTRADOS Y LA SESIÓN ACTIVA.
// MANTIENE LA LISTA DE USUARIOS AUNQUE SE CIERRE SESIÓN; SOLO LIMPIA EL USUARIO ACTUAL.
class InMemoryAuthRepository {

    // LISTA REACTIVA CON TODOS LOS USUARIOS REGISTRADOS O CARGADOS DESDE SUPABASE
    private val _registeredUsers = MutableStateFlow<List<StoredUser>>(emptyList())
    val registeredUsers: StateFlow<List<StoredUser>> = _registeredUsers.asStateFlow()

    // USUARIO QUE TIENE LA SESIÓN INICIADA EN ESTE MOMENTO (NULL SI NO HAY NADIE LOGUEADO)
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // PROPIEDAD RÁPIDA PARA SABER SI HAY UNA SESIÓN ABIERTA
    val isLoggedIn: Boolean
        get() = _currentUser.value != null

    // CIERRA LA SESIÓN ACTIVA PONIENDO CURRENTUSER A NULL SIN BORRAR LOS USUARIOS REGISTRADOS
    fun logout() {
        _currentUser.value = null
    }

    // GUARDA EN MEMORIA AL USUARIO QUE ACABA DE INICIAR SESIÓN
    fun beginSession(user: User) {
        _currentUser.value = user
    }

    // ACTUALIZA EL NOMBRE DE USUARIO TANTO EN LA SESIÓN ACTUAL COMO EN LA LISTA DE REGISTRADOS.
    // COMPRUEBA QUE NO ESTÉ VACÍO NI REPETIDO; DEVUELVE NULL SI TODO VA BIEN O EL MENSAJE DE ERROR.
    fun updateDisplayName(displayName: String): String? {
        val user = _currentUser.value ?: return "No hay sesión activa"
        val clean = displayName.trim()
        if (clean.isEmpty()) {
            return "El nombre no puede estar vacío"
        }

        // COMPROBAMOS QUE NINGÚN OTRO USUARIO TENGA YA ESE NOMBRE
        val taken = _registeredUsers.value.any {
            it.id != user.id && it.username.equals(clean, ignoreCase = true)
        }
        if (taken) {
            return "Ese nombre ya está en uso"
        }

        // ACTUALIZAMOS LA LISTA Y LA SESIÓN ACTIVA
        _registeredUsers.update { list ->
            list.map { row ->
                if (row.id == user.id) row.copy(username = clean) else row
            }
        }
        _currentUser.value = user.copy(username = clean)
        return null
    }

    // SINCRONIZA LOS USUARIOS QUE VIENEN DEL SERVIDOR SIN PISAR LOS CREADOS EN LOCAL.
    // SI COINCIDE EL CORREO, TIENE PRIORIDAD EL USUARIO YA EXISTENTE EN MEMORIA.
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

    // VALIDA EL INICIO DE SESIÓN POR CORREO O NOMBRE DE USUARIO Y CONTRASEÑA CIFRADA CON SHA-256.
    // SI COINCIDE, ABRE LA SESIÓN Y DEVUELVE NULL; SI FALLA, DEVUELVE EL MENSAJE DE ERROR.
    fun login(emailOrUsername: String, password: String): String? {
        val key = emailOrUsername.trim()
        if (key.isEmpty() || password.isEmpty()) {
            return "Por favor, rellena todos los campos"
        }
        val emailKey = key.lowercase()
        // CIFRAMOS LA CONTRASEÑA INTRODUCIDA PARA COMPARARLA CON EL HASH GUARDADO
        val hash = sha256Hex(password)
        val match = _registeredUsers.value.firstOrNull { user ->
            (user.email == emailKey || user.username.equals(key, ignoreCase = true)) &&
                    user.passwordHash == hash
        } ?: return "Correo o contraseña incorrectos"
        beginSession(User(id = match.id, username = match.username, email = match.email))
        return null
    }

    // REGISTRA UNA NUEVA CUENTA COMPROBANDO QUE EL CORREO NO EXISTA, CIFRANDO LA CONTRASEÑA
    // CON SHA-256 E INICIANDO SESIÓN AUTOMÁTICAMENTE AL TERMINAR.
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

    // GENERA UN NOMBRE DE USUARIO ÚNICO A PARTIR DEL CORREO SI VIENE VACÍO,
    // AÑADIENDO UN NÚMERO AL FINAL SI ESE NOMBRE YA ESTÁ COGIDO.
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

// MODELO INTERNO DE DATOS PARA ALMACENAR EL USUARIO JUNTO CON SU CONTRASEÑA CIFRADA (HASH)
data class StoredUser(
    val id: String,
    val username: String,
    val email: String,
    val passwordHash: String,
)