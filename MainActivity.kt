package com.streamalert.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.streamalert.app.notifications.NotificationHelper
import com.streamalert.app.ui.StreamAlertApp
import com.streamalert.app.ui.theme.StreamAlertTheme

class MainActivity : ComponentActivity() {

    private var deepLinkMovieId by mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkMovieId = extractMovieId(intent)

        val container = (application as StreamAlertApplication).container
        setContent {
            StreamAlertTheme {
                StreamAlertApp(
                    container = container,
                    initialDeepLinkMovieId = deepLinkMovieId
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLinkMovieId = extractMovieId(intent)
    }

    private fun extractMovieId(intent: Intent?): Int? {
        val id = intent?.getIntExtra(NotificationHelper.EXTRA_MOVIE_ID, -1) ?: -1
        return id.takeIf { it > 0 }
    }
}
