package com.ikykalok.Drop

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class DropApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        applicationScope.launch {
            runCatching {
                com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(applicationContext)
            }
            runCatching {
                setupCacheCleanupWorker()
            }
        }
    }

    private fun setupCacheCleanupWorker() {
        val cacheCleanupRequest = androidx.work.PeriodicWorkRequestBuilder<com.ikykalok.Drop.worker.CacheCleanupWorker>(
            7, java.util.concurrent.TimeUnit.DAYS
        ).build()

        androidx.work.WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "CacheCleanupWork",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            cacheCleanupRequest
        )
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}