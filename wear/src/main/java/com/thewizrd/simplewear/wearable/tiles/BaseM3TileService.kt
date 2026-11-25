package com.thewizrd.simplewear.wearable.tiles

import androidx.concurrent.futures.SuspendToFutureAdapter
import androidx.wear.tiles.EventBuilders.TileInteractionEvent
import androidx.wear.tiles.Material3TileService
import com.google.common.util.concurrent.ListenableFuture
import com.thewizrd.simplewear.ui.theme.wearTileColorScheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

abstract class BaseM3TileService(
    val serviceScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
) : Material3TileService(
    allowDynamicTheme = true,
    defaultColorScheme = wearTileColorScheme,
    serviceScope = serviceScope
) {
    final override fun onRecentInteractionEventsAsync(events: List<TileInteractionEvent?>): ListenableFuture<Void?> {
        return SuspendToFutureAdapter.launchFuture {
            val lastEvent = events.lastOrNull()

            when (lastEvent?.eventType) {
                TileInteractionEvent.ENTER -> {
                    onTileInteractionEnterEvent(lastEvent)
                }

                TileInteractionEvent.LEAVE -> {
                    onTileInteractionLeaveEvent(lastEvent)
                }

                TileInteractionEvent.UNKNOWN -> { /* no-op */
                }
            }

            null
        }
    }

    open fun onTileInteractionEnterEvent(requestParams: TileInteractionEvent) {}
    open fun onTileInteractionLeaveEvent(requestParams: TileInteractionEvent) {}

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}