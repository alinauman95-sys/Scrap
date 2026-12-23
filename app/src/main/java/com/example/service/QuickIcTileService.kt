package com.example.service

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.ui.QuickIcSearchActivity

/**
 * Android Quick Settings Tile ("Quick IC Search") accessible from anywhere
 * by swiping down the system Quick Settings shade — opens QuickIcSearchActivity cleanly.
 */
class QuickIcTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_ACTIVE
            label = "Quick IC Search"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                subtitle = "Malik Mobile IC"
            }
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val popupIntent = Intent(this, QuickIcSearchActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pi = PendingIntent.getActivity(
                this,
                7301,
                popupIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching { startActivityAndCollapse(pi) }
        } else {
            runCatching { launchTileLegacy(popupIntent) }
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    @Suppress("DEPRECATION")
    private fun launchTileLegacy(intent: Intent) {
        startActivityAndCollapse(intent)
    }
}
