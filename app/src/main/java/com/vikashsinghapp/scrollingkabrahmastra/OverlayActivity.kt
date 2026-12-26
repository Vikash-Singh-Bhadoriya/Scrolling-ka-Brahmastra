package com.vikashsinghapp.scrollingkabrahmastra

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme

class OverlayActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra("pkg") ?: return finish()

        setContent {
            MaterialTheme {
                BackHandler { goHome() }
                ScrollOverlay(
                    onClose = { goHome() },
                    onContinue = { reason ->
                        // Saving the reason comes with the replay feature
                        WatcherService.allowForFiveMinutes(pkg)
                        finish()
                    }
                )
            }
        }
    }

    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }

    // If the user presses Home, don't leave a stale overlay behind
    override fun onStop() {
        super.onStop()
        finish()
    }
}
