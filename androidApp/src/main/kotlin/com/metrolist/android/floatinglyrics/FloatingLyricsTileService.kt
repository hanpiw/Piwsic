package com.metrolist.android.floatinglyrics

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.compose.runtime.snapshots.Snapshot
import androidx.core.service.quicksettings.PendingIntentActivityWrapper
import androidx.core.service.quicksettings.TileServiceCompat
import com.metrolist.shared.settings.Settings as SharedSettings

/** Turns floating lyrics on or off from inside another app, since the overlay itself cannot be touched. */
class FloatingLyricsTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        updateState()
    }

    override fun onClick() {
        super.onClick()
        val turnOn = !isShowing()
        SharedSettings.shared.floatingLyricsEnabled = turnOn
        // Compose sends these only once a UI has started, and playback can run in a process that never had one.
        Snapshot.sendApplyNotifications()
        updateState()
        if (turnOn && !Settings.canDrawOverlays(this)) {
            TileServiceCompat.startActivityAndCollapse(
                this,
                PendingIntentActivityWrapper(
                    this,
                    0,
                    overlayPermissionIntent(this).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_UPDATE_CURRENT,
                    false,
                ),
            )
        }
    }

    private fun isShowing(): Boolean = SharedSettings.shared.floatingLyricsEnabled && Settings.canDrawOverlays(this)

    private fun updateState() {
        qsTile?.apply {
            state = if (isShowing()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
    }
}

internal fun overlayPermissionIntent(context: Context): Intent =
    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.fromParts("package", context.packageName, null))

internal fun floatingLyricsTile(context: Context) = ComponentName(context, FloatingLyricsTileService::class.java)
