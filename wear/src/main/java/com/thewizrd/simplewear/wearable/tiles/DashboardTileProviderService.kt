package com.thewizrd.simplewear.wearable.tiles

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.tiles.EventBuilders.TileInteractionEvent
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import com.thewizrd.shared_resources.actions.Action
import com.thewizrd.shared_resources.actions.Actions
import com.thewizrd.shared_resources.actions.NormalAction
import com.thewizrd.shared_resources.appLib
import com.thewizrd.shared_resources.helpers.WearConnectionStatus
import com.thewizrd.shared_resources.utils.AnalyticsLogger
import com.thewizrd.shared_resources.utils.Logger
import com.thewizrd.simplewear.PhoneSyncActivity
import com.thewizrd.simplewear.datastore.dashboard.dashboardDataStore
import com.thewizrd.simplewear.preferences.DashboardTileUtils.DEFAULT_TILES
import com.thewizrd.simplewear.preferences.Settings
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Duration
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.seconds

class DashboardTileProviderService : BaseM3TileService() {
    companion object {
        private const val TAG = "DashTileProviderService"

        fun requestTileUpdate(context: Context) {
            updateJob?.cancel()

            // Defer update to prevent spam
            updateJob = appLib.appScope.launch {
                delay(1.seconds)
                if (isActive) {
                    Logger.debug(TAG, "requesting tile update")
                    getUpdater(context).requestUpdate(DashboardTileProviderService::class.java)
                }
            }
        }

        @JvmStatic
        val isInFocus: Boolean get() = activeTiles.get() > 0

        @JvmStatic
        val isUpdating: Boolean get() = activeTileRequests.get() > 0

        private val activeTiles = AtomicInteger(0)
        private val activeTileRequests = AtomicInteger(0)

        private var updateJob: Job? = null
    }

    private lateinit var tileMessenger: DashboardTileMessenger
    private lateinit var tileStateFlow: StateFlow<DashboardTileState?>
    private lateinit var tileRenderer: DashboardTileRenderer

    override fun onCreate() {
        super.onCreate()
        Logger.debug(TAG, "creating service...")

        tileMessenger = DashboardTileMessenger(this)
        tileRenderer = DashboardTileRenderer(this)

        tileMessenger.register()
        tileStateFlow = this.dashboardDataStore.data
            .combine(tileMessenger.connectionState) { cache, connectionStatus ->
                val userActions = Settings.getDashboardTileConfig() ?: DEFAULT_TILES

                DashboardTileState(
                    connectionStatus = connectionStatus,
                    batteryStatus = cache.batteryStatus,
                    actions = userActions.associateWith {
                        cache.actions.run {
                            // Add NormalActions
                            this.plus(Actions.LOCKSCREEN to NormalAction(Actions.LOCKSCREEN))
                        }[it]
                    },
                    showBatteryStatus = Settings.isShowTileBatStatus()
                )
            }
            .stateIn(
                serviceScope,
                started = SharingStarted.Eagerly,
                initialValue = null
            )
    }

    override fun onDestroy() {
        Logger.debug(TAG, "destroying service...")
        tileMessenger.unregister()
        super.onDestroy()
    }

    override fun onTileInteractionEnterEvent(requestParams: TileInteractionEvent) {
        Logger.debug(TAG, "onTileEnterEvent called with: tileId = ${requestParams.tileId}")
        AnalyticsLogger.logEvent("on_tile_enter", Bundle().apply {
            putString("tile", TAG)
        })
        activeTiles.incrementAndGet()

        serviceScope.launch {
            tileMessenger.checkConnectionStatus()
            tileMessenger.requestUpdate()
        }
    }

    override fun onTileInteractionLeaveEvent(requestParams: TileInteractionEvent) {
        Logger.debug(TAG, "$TAG: onTileLeaveEvent called with: tileId = ${requestParams.tileId}")
        activeTiles.decrementAndGet()
    }

    override suspend fun MaterialScope.tileResponse(requestParams: RequestBuilders.TileRequest): TileBuilders.Tile {
        Logger.debug(TAG, "tileRequest: ${requestParams.currentState}")
        val startTime = SystemClock.elapsedRealtimeNanos()
        activeTileRequests.incrementAndGet()

        try {
            tileMessenger.checkConnectionStatus()

            if (requestParams.currentState.lastClickableId.isNotEmpty()) {
                if (ID_OPENONPHONE == requestParams.currentState.lastClickableId || ID_PHONEDISCONNECTED == requestParams.currentState.lastClickableId) {
                    runCatching {
                        startActivity(Intent(applicationContext, PhoneSyncActivity::class.java))
                    }
                } else {
                    // Process action
                    runCatching {
                        Logger.debug(
                            TAG,
                            "lastClickableId = ${requestParams.currentState.lastClickableId}"
                        )
                        val action = Actions.valueOf(requestParams.currentState.lastClickableId)

                        val state = latestTileState()
                        val actionState = state.getAction(action)

                        withTimeoutOrNull(5.seconds) {
                            AnalyticsLogger.logEvent("dashtile_action_clicked", Bundle().apply {
                                putString("action", action.name)
                            })

                            val ret = tileMessenger.processActionAsync(state, action)
                            Logger.debug(TAG, "requestPlayerActionAsync = $ret")
                        }

                        if (Action.getDefaultAction(action) !is NormalAction) {
                            // Try to await for action change
                            withTimeoutOrNull(5.seconds) {
                                tileStateFlow.first { newState ->
                                    newState?.getAction(action) != actionState
                                }
                            }
                        }
                    }
                }
            }

            // Try to await for connection status change only if necessary
            if (tileStateFlow.value == null || tileStateFlow.value?.connectionStatus == WearConnectionStatus.CONNECTING) {
                withTimeoutOrNull(2.seconds) {
                    tileStateFlow.first { it?.connectionStatus == WearConnectionStatus.CONNECTED }
                }
            }

            val tileState = latestTileState()

            if (tileState.isEmpty) {
                AnalyticsLogger.logEvent("dashtile_state_empty", Bundle().apply {
                    putBoolean("isCoroutineActive", currentCoroutineContext().isActive)
                })
            }

            Logger.debug(TAG, "Rendering timeline...")
            return with(tileRenderer) {
                renderTimeline(tileState, requestParams)
            }
        } finally {
            activeTileRequests.decrementAndGet()

            val endTime = SystemClock.elapsedRealtimeNanos()
            val duration = Duration.ofNanos(endTime - startTime)
            Logger.debug(TAG, "Duration - $duration")

            AnalyticsLogger.logEvent("dashtile_tileRequest", Bundle().apply {
                putLong("duration", duration.toMillis())
            })
        }
    }

    private suspend fun latestTileState(): DashboardTileState {
        var tileState = tileStateFlow.filterNotNull().first()

        if (tileState.isEmpty) {
            Logger.debug(TAG, "No tile state available. loading from remote...")
            tileMessenger.requestUpdate()

            // Try to await for full metadata change
            runCatching {
                withTimeoutOrNull(5.seconds) {
                    tileState = tileStateFlow.filterNotNull().first { newState ->
                        newState.actions.isNotEmpty() && newState.batteryStatus != null
                    }
                }
            }
        }

        return tileState
    }
}