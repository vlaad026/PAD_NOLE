package com.example.nole.di

import com.example.nole.core.network.SupabaseProvider
import com.example.nole.features.auth.data.InMemoryAuthRepository
import com.example.nole.features.auth.domain.usecase.LoginUseCase
import com.example.nole.features.auth.domain.usecase.RegisterUseCase
import com.example.nole.features.marketplace.data.repository.InMemoryMarketplaceRepositoryImpl
import com.example.nole.features.marketplace.data.repository.MarketplaceRepositoryImpl
import com.example.nole.features.marketplace.domain.repository.MarketplaceRepository
import com.example.nole.features.marketplace.domain.usecase.FilterCatalogUseCase
import com.example.nole.features.settings.data.repository.InMemorySettingsRepositoryImpl
import com.example.nole.features.settings.domain.repository.SettingsRepository

private const val USE_IN_MEMORY_DEMO_DB = true

// DEPENDENCIAS COMPARTIDAS EN TODA LA APP
interface AppContainer {
    /** Única instancia de auth en memoria para toda la vida del contenedor. */
    val authRepository: InMemoryAuthRepository
    val marketplaceRepository: MarketplaceRepository
    val settingsRepository: SettingsRepository
    val loginUseCase: LoginUseCase
    val registerUseCase: RegisterUseCase
    val filterCatalogUseCase: FilterCatalogUseCase
}

class DefaultAppContainer : AppContainer {
    private val supabaseProvider by lazy { SupabaseProvider() }

    // Singleton en memoria: Login (vía use cases) y logout (Dashboard/Settings) comparten esta instancia.
    override val authRepository: InMemoryAuthRepository = InMemoryAuthRepository()

    // Singleton de preferencias: Settings lee/escribe aquí; MainActivity consulta notificationsEnabled.
    override val settingsRepository: SettingsRepository = InMemorySettingsRepositoryImpl()

    override val marketplaceRepository: MarketplaceRepository by lazy {
        if (USE_IN_MEMORY_DEMO_DB) {
            InMemoryMarketplaceRepositoryImpl(authRepository)
        } else {
            MarketplaceRepositoryImpl(supabaseProvider)
        }
    }
    override val loginUseCase: LoginUseCase by lazy { LoginUseCase(marketplaceRepository) }
    override val registerUseCase: RegisterUseCase by lazy { RegisterUseCase(marketplaceRepository) }
    override val filterCatalogUseCase: FilterCatalogUseCase by lazy { FilterCatalogUseCase() }
}
