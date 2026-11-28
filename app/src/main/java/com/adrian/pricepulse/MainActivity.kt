package com.adrian.pricepulse

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.adrian.pricepulse.notifications.NotificationHelper
import com.adrian.pricepulse.work.DailySummaryWorker
import com.adrian.pricepulse.ui.home.HomeScreen
import com.adrian.pricepulse.ui.theme.PricePulseTheme

class MainActivity : ComponentActivity() {

    private var openHistoryProductId by mutableLongStateOf(0L)
    private var sharedUrl by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        openHistoryProductId = extractHistoryProductId(intent)
        sharedUrl = extractSharedUrl(intent)

        DailySummaryWorker.schedule(applicationContext)

        setContent {
            PricePulseTheme {
                HomeScreen(
                    initialHistoryProductId = openHistoryProductId,
                    onHistoryIntentConsumed = {
                        openHistoryProductId = 0L
                    },
                    sharedUrl = sharedUrl,
                    onSharedUrlConsumed = { sharedUrl = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openHistoryProductId = extractHistoryProductId(intent)
        sharedUrl = extractSharedUrl(intent)
    }

    /** Textul partajat ("Share") poate contine titlu + link: extragem primul URL. */
    private fun extractSharedUrl(intent: Intent?): String? {
        if (intent?.action != Intent.ACTION_SEND) return null
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return null
        return Regex("""https?://\S+""").find(text)?.value
    }

    private fun extractHistoryProductId(intent: Intent?): Long {
        return intent?.getLongExtra(
            NotificationHelper.EXTRA_OPEN_PRODUCT_HISTORY_ID,
            0L
        ) ?: 0L
    }
}