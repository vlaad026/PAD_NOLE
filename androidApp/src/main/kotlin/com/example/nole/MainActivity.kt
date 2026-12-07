package com.example.nole

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.nole.di.AppContainer
import com.example.nole.di.DefaultAppContainer
import com.example.nole.notification.MarketplaceReminderWorker
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    private val appContainer: AppContainer = DefaultAppContainer()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(appContainer)
        }
    }

    override fun onStop() {
        super.onStop()
        // Solo programar el aviso si el usuario tiene notificaciones activadas y guardadas.
        if (appContainer.settingsRepository.preferences.value.notificationsEnabled) {
            scheduleMarketplaceReminder()
        }
    }

    private fun scheduleMarketplaceReminder() {
        MarketplaceReminderWorker.ensureChannel(this)
        val request = OneTimeWorkRequestBuilder<MarketplaceReminderWorker>()
            .setInitialDelay(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            MarketplaceReminderWorker.WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }
}

// PADEOOOOOOO chavales

//Primer commit en login

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}

// MERGE 2
