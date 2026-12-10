package com.streamalert.app

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.streamalert.app.data.WatchlistRepository
import com.streamalert.app.data.local.StreamAlertDatabase
import com.streamalert.app.data.local.UserPreferencesRepository
import com.streamalert.app.data.remote.TmdbApi
import com.streamalert.app.notifications.NotificationHelper
import com.streamalert.app.worker.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val database = StreamAlertDatabase.build(context)
    val watchlistDao = database.watchlistDao()
    val preferencesRepository = UserPreferencesRepository(context)
    val tmdbApi = TmdbApi.create()
    val watchlistRepository = WatchlistRepository(watchlistDao, tmdbApi, preferencesRepository)
}

class StreamAlertApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannel(this)

        appScope.launch {
            val settings = container.preferencesRepository.getSettingsOnce()
            WorkScheduler.syncSchedule(this@StreamAlertApplication, settings.alertsEnabled)
        }
    }
}

fun Context.isOnline(): Boolean {
    val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
