package com.brainrotcounter.app.service

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.brainrotcounter.app.BrainRotApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Quick Settings tile enabling users to pause and resume BrainRot tracking
 * with one tap from the Android notification shade before using payment or banking apps.
 */
@RequiresApi(Build.VERSION_CODES.N)
class TrackingPauseTileService : TileService() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val app = application as? BrainRotApplication ?: return
        val settingsStore = app.appContainer.settingsStore
        serviceScope.launch {
            val currentlyPaused = settingsStore.trackingPausedFlow.first()
            val nextPaused = !currentlyPaused
            settingsStore.setTrackingPaused(nextPaused)
            updateTile(nextPaused)
        }
    }

    private fun updateTileState() {
        val app = application as? BrainRotApplication ?: return
        serviceScope.launch {
            val isPaused = app.appContainer.settingsStore.trackingPausedFlow.first()
            updateTile(isPaused)
        }
    }

    private fun updateTile(isPaused: Boolean) {
        val tile = qsTile ?: return
        if (isPaused) {
            tile.state = Tile.STATE_INACTIVE
            tile.label = "BrainRot: Paused"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = "Overlay hidden"
            }
        } else {
            tile.state = Tile.STATE_ACTIVE
            tile.label = "BrainRot: Active"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = "Tracking reels"
            }
        }
        tile.updateTile()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
