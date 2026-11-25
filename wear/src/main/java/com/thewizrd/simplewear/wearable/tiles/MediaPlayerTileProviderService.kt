package com.thewizrd.simplewear.wearable.tiles

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.tiles.EventBuilders.TileInteractionEvent
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import com.thewizrd.shared_resources.appLib
import com.thewizrd.shared_resources.helpers.WearConnectionStatus
import com.thewizrd.shared_resources.utils.AnalyticsLogger
import com.thewizrd.shared_resources.utils.Logger
import com.thewizrd.simplewear.PhoneSyncActivity
import com.thewizrd.simplewear.datastore.media.appInfoDataStore
import com.thewizrd.simplewear.datastore.media.artworkDataStore
import com.thewizrd.simplewear.datastore.media.mediaDataStore
import com.thewizrd.simplewear.wearable.tiles.MediaPlayerTileMessenger.PlayerAction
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

class MediaPlayerTileProviderService : BaseM3TileService() {
    companion object {
        private const val TAG = "MediaPlayerTileProviderService"

        fun requestTileUpdate(context: Context) {
            updateJob?.cancel()

            // Defer update to prevent spam
            updateJob = appLib.appScope.launch {
                delay(1.seconds)
                if (isActive) {
                    Logger.debug(TAG, "requesting tile update")
                    getUpdater(context).requestUpdate(MediaPlayerTileProviderService::class.java)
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

    private lateinit var tileMessenger: MediaPlayerTileMessenger
    private lateinit var tileStateFlow: StateFlow<MediaPlayerTileState?>
    private lateinit var tileRenderer: MediaPlayerTileRenderer

    override fun onCreate() {
        super.onCreate()
        Logger.debug(TAG, "creating service...")

        tileMessenger = MediaPlayerTileMessenger(this)
        tileRenderer = MediaPlayerTileRenderer(this)

        tileMessenger.register()
        tileStateFlow = combine(
            this.mediaDataStore.data,
            this.artworkDataStore.data,
            this.appInfoDataStore.data,
            tileMessenger.connectionState
        ) { mediaCache, artwork, appInfo, connectionStatus ->
            MediaPlayerTileState(
                connectionStatus = connectionStatus,
                title = mediaCache.mediaPlayerState?.mediaMetaData?.title,
                artist = mediaCache.mediaPlayerState?.mediaMetaData?.artist,
                artwork = artwork,
                playbackState = mediaCache.mediaPlayerState?.playbackState,
                positionState = mediaCache.mediaPlayerState?.mediaMetaData?.positionState,
                audioStreamState = mediaCache.audioStreamState,
                appIcon = appInfo.iconBitmap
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
            tileMessenger.requestPlayerConnect()
            tileMessenger.requestVolumeStatus()
            tileMessenger.requestUpdatePlayerState()
            tileMessenger.requestPlayerAppInfo()
        }
    }

    override fun onTileInteractionLeaveEvent(requestParams: TileInteractionEvent) {
        Logger.debug(TAG, "onTileLeaveEvent called with: tileId = ${requestParams.tileId}")
        activeTiles.decrementAndGet()

        appLib.appScope.launch {
            tileMessenger.requestPlayerDisconnect()
        }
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
                        val action =
                            PlayerAction.valueOf(requestParams.currentState.lastClickableId)

                        val state = latestTileState()

                        withTimeoutOrNull(5.seconds) {
                            val ret = tileMessenger.requestPlayerActionAsync(action)
                            Logger.debug(TAG, "requestPlayerActionAsync = $ret")
                        }

                        // Try to await for full metadata change
                        withTimeoutOrNull(5.seconds) {
                            var songChanged = false
                            tileStateFlow.first { newState ->
                                if (!songChanged && newState?.title != state.title && newState?.artist != state.artist) {
                                    // new song; wait for artwork
                                    songChanged = true
                                    false // don't return yet
                                } else if (songChanged && !newState?.artwork.contentEquals(state.artwork)) {
                                    true
                                } else {
                                    newState?.playbackState != state.playbackState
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
                AnalyticsLogger.logEvent("mediatile_state_empty", Bundle().apply {
                    putBoolean("isCoroutineActive", currentCoroutineContext().isActive)
                })
            }

            Logger.debug(TAG, "Current State - ${tileState.title}:${tileState.artist}")
            Logger.debug(TAG, "Rendering timeline...")
            return with(tileRenderer) {
                renderTimeline(tileState, requestParams)
            }
        } finally {
            activeTileRequests.decrementAndGet()

            val endTime = SystemClock.elapsedRealtimeNanos()
            val duration = Duration.ofNanos(endTime - startTime)
            Logger.debug(TAG, "Duration - $duration")

            AnalyticsLogger.logEvent("mediatile_tileRequest", Bundle().apply {
                putLong("duration", duration.toMillis())
            })
        }
    }

    private suspend fun latestTileState(): MediaPlayerTileState {
        var tileState = tileStateFlow.filterNotNull().first()

        if (tileState.isEmpty) {
            Logger.debug(TAG, "No tile state available. loading from remote...")
            tileMessenger.updatePlayerStateFromRemote()

            // Try to await for full metadata change
            runCatching {
                withTimeoutOrNull(5.seconds) {
                    var songChanged = false

                    tileState = tileStateFlow.filterNotNull().first { newState ->
                        if (!songChanged && newState.title != tileState.title && newState.artist != tileState.artist) {
                            // new song; wait for artwork
                            tileState = newState
                            songChanged = true
                            false
                        } else if (songChanged && !newState.artwork.contentEquals(tileState.artwork)) {
                            tileState = newState
                            true
                        } else {
                            false // Add a default condition if you need to continue collecting if the state hasn't changed.
                        }
                    }
                }
            }
        }

        return tileState
    }
}