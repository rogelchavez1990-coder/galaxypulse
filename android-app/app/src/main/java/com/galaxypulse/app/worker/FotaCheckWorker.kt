package com.galaxypulse.app.worker

import android.content.Context
import android.os.Build
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.galaxypulse.app.data.catalog.GalaxyCatalogRepository
import com.galaxypulse.app.data.fota.SamsungFotaClient
import java.util.concurrent.TimeUnit

class FotaCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("galaxypulse_prefs", Context.MODE_PRIVATE)
        val fallbackModel = GalaxyCatalogRepository.findByModelCode(Build.MODEL)
        val model = prefs.getString("selected_model", fallbackModel.modelCode) ?: fallbackModel.modelCode
        val csc = prefs.getString("selected_csc", fallbackModel.defaultCsc) ?: fallbackModel.defaultCsc
        val lastNotified = prefs.getString("last_notified_build", "") ?: ""

        val fota = SamsungFotaClient()
        val info = fota.fetchLatestFirmware(model, csc, Build.DISPLAY)

        if (info.updateAvailable && info.latestBuild != lastNotified) {
            NotificationHelper.showUpdateAvailableNotification(applicationContext, info)
            prefs.edit().putString("last_notified_build", info.latestBuild).apply()
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "galaxypulse_periodic_fota_check"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<FotaCheckWorker>(6, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
