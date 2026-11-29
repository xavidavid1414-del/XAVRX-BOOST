package com.xavrx.boost

import android.content.Intent
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/**
 * User-added Quick Settings entry point for XAVRX BOOST.
 *
 * This tile only opens the companion dashboard. It does not claim to change
 * protected HyperOS performance policies or silently modify device settings.
 */
class XavrxQuickSettingsTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            val profile = XavrxCoreEngine(this@XavrxQuickSettingsTileService).currentProfile()
            label = "XAVRX ${profile.title.uppercase()}"
            subtitle = "Tap to cycle profile"
            icon = Icon.createWithResource(
                this@XavrxQuickSettingsTileService,
                android.R.drawable.ic_menu_manage
            )
            state = if (profile == BoostProfile.GAMING) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val engine = XavrxCoreEngine(this)
        val profile = engine.cycleProfile()
        qsTile?.apply {
            label = "XAVRX ${profile.title.uppercase()}"
            subtitle = "Profile saved • tap to cycle"
            state = if (profile == BoostProfile.GAMING) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivityAndCollapse(launchIntent)
        }
    }
}
