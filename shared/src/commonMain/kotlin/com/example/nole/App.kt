package com.example.nole

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.nole.core.ui.NoleTheme
import com.example.nole.di.AppContainer
import com.example.nole.di.DefaultAppContainer
import com.example.nole.features.auth.presentation.LoginScreenRoot
import com.example.nole.features.auth.presentation.LoginViewModel
import com.example.nole.features.chats.presentation.ChatDetailScreenRoot
import com.example.nole.features.chats.presentation.ChatDetailViewModel
import com.example.nole.features.chats.presentation.ChatsScreenRoot
import com.example.nole.features.chats.presentation.ChatsViewModel
import com.example.nole.features.marketplace.presentation.dashboard.DashboardScreenRoot
import com.example.nole.features.marketplace.presentation.dashboard.DashboardViewModel
import com.example.nole.features.marketplace.presentation.exchange.ExchangeScreenRoot
import com.example.nole.features.marketplace.presentation.exchange.ExchangeViewModel
import com.example.nole.features.marketplace.presentation.sell.SellItemScreenRoot
import com.example.nole.features.marketplace.presentation.sell.SellItemViewModel
import com.example.nole.features.settings.presentation.SettingsScreenRoot
import com.example.nole.features.settings.presentation.SettingsViewModel


// CONFIGURACIÓN DEL TEMA, CARGA INICIAL, CONTROL DE SESIÓN Y LA NAVEGACIÓN POR LA APP
@Composable
@Preview
fun App(
    appContainer: AppContainer? = null,
    /** Deep link de notificación local (androidApp); sin tipos Android en commonMain. */
    toScreen: String? = null,
) {
    // Una sola instancia por proceso de composición: evita recrear AuthRepository en cada recomposición.
    val container = appContainer ?: remember { DefaultAppContainer() }
    val repository = container.marketplaceRepository
    val navController = rememberNavController()
    var authEpoch by remember { mutableIntStateOf(0) }
    // Distingue cold start (null sin sesión previa) de logout real.
    var hadSession by remember { mutableStateOf(false) }
    val currentUser by repository.currentUser.collectAsStateWithLifecycle()

    fun navigateToLoginClearingStack() {
        authEpoch += 1
        navController.navigate(Route.Login) {
            popUpTo(0) { inclusive = true }
        }
    }

    fun navigateToDashboardClearingStack() {
        navController.navigate(Route.Dashboard) {
            popUpTo(0) { inclusive = true }
        }
    }

    fun navigateFromNotificationDeepLink(screen: String?) {
        when (screen) {
            "chats" -> navController.navigate(Route.Chats)
            "settings" -> navController.navigate(Route.Settings)
            "sell" -> navController.navigate(Route.Sell)
            else -> Unit
        }
    }

    LaunchedEffect(Unit) {
        container.marketplaceRepository.start()
    }

    // Navegación reactiva a la sesión: currentUser != null → Dashboard (+ deep link opcional).
    // No depende del flag isSuccess de un solo uso en LoginViewModel.
    LaunchedEffect(currentUser, toScreen) {
        if (currentUser != null) {
            hadSession = true
            navigateToDashboardClearingStack()
            navigateFromNotificationDeepLink(toScreen)
        } else if (hadSession) {
            navigateToLoginClearingStack()
        }
    }

    NoleTheme {
        NavHost(
            navController = navController,
            startDestination = Route.Login,
        ) {
            // IR A DASHBOARD TRAS REGISTRARTE O INICIAR SESIÓN (vía LaunchedEffect(currentUser))
            composable<Route.Login> {
                LoginScreenRoot(
                    authKey = "login-$authEpoch",
                    viewModel = viewModel(key = "login-$authEpoch") {
                        LoginViewModel(
                            container.loginUseCase,
                            container.registerUseCase,
                        )
                    },
                    onBackClick = {},
                    showBack = false,
                )
            }
            // PERMITE IR A EXCHANGE, CHATS O LOGIN
            composable<Route.Dashboard> {
                DashboardScreenRoot(
                    viewModel = viewModel {
                        DashboardViewModel(
                            container.marketplaceRepository,
                            container.filterCatalogUseCase,
                        )
                    },
                    onNavigateToLogin = { navigateToLoginClearingStack() },
                    onNavigateToChats = {
                        navController.navigate(Route.Chats)
                    },
                    onNavigateToSell = {
                        navController.navigate(Route.Sell)
                    },
                    onNavigateToSettings = {
                        navController.navigate(Route.Settings)
                    },
                    onProductClick = { id ->
                        navController.navigate(Route.Exchange(id))
                    },
                )
            }
            // PERMITE VOLVER AL DASHBOARD, ESTANDO EN EXCHANGE, PERMITIENDO IR A CHATS Y LOGIN
            composable<Route.Exchange> { backStackEntry ->
                val route = backStackEntry.toRoute<Route.Exchange>()
                ExchangeScreenRoot(
                    viewModel = viewModel {
                        ExchangeViewModel(route.productId, container.marketplaceRepository)
                    },
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateToChats = {
                        navController.navigate(Route.Chats)
                    },
                    onNavigateToSettings = {
                        navController.navigate(Route.Settings)
                    },
                    onOpenChat = {
                        navController.navigate(Route.ChatDetail(route.productId))
                    },
                )
            }

            composable<Route.ChatDetail> { backStackEntry ->
                val route = backStackEntry.toRoute<Route.ChatDetail>()
                ChatDetailScreenRoot(
                    viewModel = viewModel(key = "chat-${route.productId}") {
                        ChatDetailViewModel(route.productId, container.marketplaceRepository)
                    },
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            }

            // DESDE CHATS PERMITE VOLVER A ATRÁS, AL DASHBOARD O AL DETALLE DE CHAT
            composable<Route.Chats> {
                ChatsScreenRoot(
                    viewModel = viewModel { ChatsViewModel(container.marketplaceRepository) },
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onHomeClick = {
                        navController.navigate(Route.Dashboard) {
                            popUpTo<Route.Dashboard> { inclusive = false }
                        }
                    },
                    onChatClick = { productId ->
                        navController.navigate(Route.ChatDetail(productId))
                    },
                )
            }

            composable<Route.Sell> {
                SellItemScreenRoot(
                    viewModel = viewModel {
                        SellItemViewModel(container.marketplaceRepository)
                    },
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onPublished = {
                        navController.navigate(Route.Dashboard) {
                            popUpTo<Route.Dashboard> { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable<Route.Settings> {
                SettingsScreenRoot(
                    viewModel = viewModel {
                        SettingsViewModel(
                            container.marketplaceRepository,
                            container.settingsRepository,
                            container.authRepository,
                        )
                    },
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            }
        }
    }
}
