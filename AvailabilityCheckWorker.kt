package com.streamalert.app.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.streamalert.app.StreamAlertApplication
import com.streamalert.app.notifications.NotificationHelper
import java.util.concurrent.TimeUnit

class AvailabilityCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as StreamAlertApplication).container
        val settings = container.preferencesRepository.getSettingsOnce()

        if (!settings.alertsEnabled) {
            return Result.success()
        }

        val watchlist = container.watchlistDao.getAllOnce()
        if (watchlist.isEmpty()) {
            container.preferencesRepository.setLastGlobalCheck(System.currentTimeMillis())
            return Result.success()
        }

        var hadSuccess = false
        for (movie in watchlist) {
            runCatching {
                val result = container.watchlistRepository.refreshSingleMovie(
                    movie = movie,
                    region = settings.region,
                    selectedServiceKeys = settings.selectedServiceKeys
                )
                hadSuccess = true

                if (result.newlyAvailableServices.isNotEmpty()) {
                    NotificationHelper.sendStreamingAlert(
                        context = applicationContext,
                        movieId = result.updatedMovie.tmdbId,
                        movieTitle = result.updatedMovie.title,
                        serviceNames = result.newlyAvailableServices
                    )
                }

            }
        }

        return if (hadSuccess) {
            container.preferencesRepository.setLastGlobalCheck(System.currentTimeMillis())
            Result.success()
        } else {
            Result.retry()
        }
    }
}

object WorkScheduler {
    private const val UNIQUE_WORK_NAME = "daily_availability_check"

    fun syncSchedule(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        if (!enabled) {
            workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<AvailabilityCheckWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
