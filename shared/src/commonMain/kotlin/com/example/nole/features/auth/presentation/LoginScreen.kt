package com.example.nole.features.auth.presentation


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nole.core.ui.noleTextFieldColors
import nole.shared.generated.resources.Res
import nole.shared.generated.resources.*
import org.jetbrains.compose.resources.painterResource


// PUNTO DE ENTRADA DE LA PANTALLA DE LOGIN: CONECTA EL VIEWMODEL CON LA INTERFAZ (PATRÓN MVI)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreenRoot(
    viewModel: LoginViewModel,
    authKey: String = "login",
    onBackClick: () -> Unit = {},
    showBack: Boolean = true,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // TRAS CERRAR SESIÓN O VOLVER A ENTRAR: LIMPIA LOS FORMULARIOS Y REINICIA EL MODO LOGIN.
    // LA NAVEGACIÓN AL DASHBOARD LA DISPARA APP AL DETECTAR CAMBIOS EN CURRENTUSER.
    LaunchedEffect(authKey) {
        viewModel.onAction(LoginAction.ResetToLogin)
    }

    LoginScreen(
        state = state,
        showBack = showBack,
        onAction = { action ->
            when (action) {
                LoginAction.OnBackClick -> onBackClick()
                else -> viewModel.onAction(action)
            }
        },
    )
}

// INTERFAZ VISUAL DE INICIO DE SESIÓN Y REGISTRO (ADAPTABLE A MÓVIL Y WEB)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    state: LoginUiState,
    onAction: (LoginAction) -> Unit,
    showBack: Boolean = true,
) {
    val customTextFieldColors = noleTextFieldColors()
    val colors = MaterialTheme.colorScheme


    Scaffold(
        topBar = {
            // BARRA SUPERIOR CON EL BOTÓN DE VOLVER (SOLO SI SHOWBACK ES TRUE)
            TopAppBar(
                title = { },
                navigationIcon = {
                    if (showBack) {
                        TextButton(onClick = { onAction(LoginAction.OnBackClick) }) {
                            Text(
                                text = "❮ Volver",
                                color = colors.onSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background
                )
            )
        },
        containerColor = colors.background
    ) { innerPadding ->
        // CONTENEDOR CENTRALIZADO CON ANCHO MÁXIMO DE 420 DP PARA QUE SE VEA BIEN EN WEB Y MÓVIL
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // LOGO DE NOLE Y TÍTULO DINÁMICO SEGÚN SI ESTAMOS EN LOGIN O EN REGISTRO
                Image(
                    painter = painterResource(Res.drawable.nole_blanco),
                    contentDescription = "Logo NOLE",
                    modifier = Modifier
                        .size(150.dp)
                        .padding(bottom = 12.dp)
                )

                Text(
                    text = if (state.isRegisterMode) "Crear una cuenta" else "Iniciar sesión",
                    color = colors.onBackground,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                // CAMPO DE CORREO ELECTRÓNICO
                OutlinedTextField(
                    value = state.email,
                    onValueChange = { onAction(LoginAction.EmailChanged(it)) },
                    label = { Text("Correo Electrónico") },
                    singleLine = true,
                    colors = customTextFieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // CAMPO DE CONTRASEÑA (OCULTA LOS CARACTERES AL ESCRIBIR)
                OutlinedTextField(
                    value = state.password,
                    onValueChange = { onAction(LoginAction.PasswordChanged(it)) },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    colors = customTextFieldColors,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                // CAMPO EXTRA DE CONFIRMACIÓN DE CONTRASEÑA QUE SOLO APARECE AL REGISTRARSE
                if (state.isRegisterMode) {
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = state.confirmPassword,
                        onValueChange = { onAction(LoginAction.ConfirmPasswordChanged(it)) },
                        label = { Text("Confirmar Contraseña") },
                        singleLine = true,
                        colors = customTextFieldColors,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // MUESTRA EL MENSAJE DE ERROR EN ROJO SI FALLA ALGUNA VALIDACIÓN
                state.errorMessage?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // BOTÓN PRINCIPAL PARA ENVIAR EL FORMULARIO (INICIAR SESIÓN O REGISTRARSE)
                Button(
                    onClick = { onAction(LoginAction.Submit) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = if (state.isRegisterMode) "Registrarse" else "Iniciar sesión",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ENLACE PARA ALTERNAR ENTRE EL MODO INICIAR SESIÓN Y EL MODO REGISTRO
                TextButton(onClick = { onAction(LoginAction.ToggleMode) }) {
                    Text(
                        text = if (state.isRegisterMode) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Regístrate",
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}