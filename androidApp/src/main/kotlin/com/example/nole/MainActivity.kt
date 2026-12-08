package com.example.nole

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    private var toScreen by mutableStateOf<String?>(null)

    private val requestPostNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* el usuario puede denegar; el worker ya tolera SecurityException */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        toScreen = intent.getStringExtra(MarketplaceReminderWorker.EXTRA_TO_SCREEN)
        requestPostNotificationsIfNeeded()

        setContent {
            App(
                appContainer = appContainer,
                toScreen = toScreen,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        toScreen = intent.getStringExtra(MarketplaceReminderWorker.EXTRA_TO_SCREEN)
    }

    override fun onStart() {
        super.onStart()
        WorkManager.getInstance(this)
            .cancelUniqueWork(MarketplaceReminderWorker.WORK_NAME)
    }

    override fun onStop() {
        super.onStop()
        val notificationsEnabled =
            appContainer.settingsRepository.preferences.value.notificationsEnabled
        val hasSession = appContainer.authRepository.isLoggedIn
        if (notificationsEnabled && hasSession) {
            scheduleMarketplaceReminder()
        }
    }

    private fun requestPostNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        requestPostNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun scheduleMarketplaceReminder() {
        MarketplaceReminderWorker.ensureChannel(this)
        val request = OneTimeWorkRequestBuilder<MarketplaceReminderWorker>()
            .setInitialDelay(8, TimeUnit.SECONDS)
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
