package com.example.nole.features.auth.presentation


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nole.features.auth.domain.usecase.LoginUseCase
import com.example.nole.features.auth.domain.usecase.RegisterUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {


    private val _uiState = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            LoginAction.OnBackClick -> Unit
            is LoginAction.EmailChanged -> {
                _uiState.update { it.copy(email = action.email, errorMessage = null) }
            }
            is LoginAction.PasswordChanged -> {
                _uiState.update { it.copy(password = action.password, errorMessage = null) }
            }
            is LoginAction.ConfirmPasswordChanged -> {
                _uiState.update { it.copy(confirmPassword = action.confirmPassword, errorMessage = null) }
            }
            LoginAction.ToggleMode -> {
                _uiState.update {
                    it.copy(
                        isRegisterMode = !it.isRegisterMode,
                        isLoading = false,
                        errorMessage = null,
                        isSuccess = false,
                        confirmPassword = "",
                    )
                }
            }
            LoginAction.Submit -> submit()
            LoginAction.SuccessHandled -> {
                // La navegación ya no depende de isSuccess; se mantiene por compatibilidad.
                _uiState.update { it.copy(isSuccess = false) }
            }
            LoginAction.ResetToLogin -> {
                // Tras logout o reentrada: limpia loading / error / success locales.
                // currentUser en AuthRepository es la fuente de verdad de sesión.
                _uiState.value = LoginUiState(
                    isLoading = false,
                    errorMessage = null,
                    isSuccess = false,
                )
            }
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null, isSuccess = false) }
        viewModelScope.launch {
            val error = if (state.isRegisterMode) {
                registerUseCase(state.email, state.password, state.confirmPassword)
            } else {
                loginUseCase(state.email, state.password)
            }
            if (error != null) println("NOLE auth: $error")
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = error,
                    isSuccess = error == null,
                )
            }
        }
    }
}
