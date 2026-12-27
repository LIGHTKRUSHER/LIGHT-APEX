package com.lightapex.omni

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ApexBoostTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        val profile = ApexProfiles.saved(this)
        updateTile(Tile.STATE_INACTIVE, profile.summary)
    }

    override fun onClick() {
        super.onClick()
        val profile = ApexProfiles.saved(this)
        updateTile(Tile.STATE_INACTIVE, "APPLYING...")
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                ApexProfiles.apply(this@ApexBoostTileService, profile)
            }
            val error = ApexProfiles.firstError(result)
            val problem = ApexProfiles.firstProblem(result)
            if (error != null) {
                updateTile(Tile.STATE_INACTIVE, "CHECK SHIZUKU")
                Toast.makeText(this@ApexBoostTileService, error, Toast.LENGTH_LONG).show()
            } else if (problem != null) {
                updateTile(Tile.STATE_INACTIVE, "CHECK LOG")
                Toast.makeText(this@ApexBoostTileService, problem, Toast.LENGTH_LONG).show()
            } else {
                updateTile(Tile.STATE_ACTIVE, profile.summary)
                Toast.makeText(
                    this@ApexBoostTileService,
                    "APEX BOOST: ${profile.summary}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun updateTile(state: Int, subtitle: String) {
        val tile = qsTile ?: return
        tile.state = state
        tile.label = "APEX BOOST"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = subtitle
            tile.contentDescription = "APEX BOOST $subtitle"
        }
        tile.updateTile()
    }

    companion object {
        fun requestAddTile(context: Context, onResult: (Int) -> Unit) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                onResult(-1)
                return
            }
            try {
                val component = ComponentName(context, ApexBoostTileService::class.java)
                val icon = Icon.createWithResource(context, R.drawable.ic_tile_apex)
                val statusBarManager = context.getSystemService(StatusBarManager::class.java)
                if (statusBarManager == null) {
                    onResult(-2)
                    return
                }
                statusBarManager.requestAddTileService(
                    component,
                    "APEX BOOST",
                    icon,
                    ContextCompat.getMainExecutor(context)
                ) { result -> onResult(result) }
            } catch (_: Throwable) {
                onResult(-2)
            }
        }
    }
}
