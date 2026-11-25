package com.thewizrd.simplewear.wearable.tiles

import android.content.Context
import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.StateBuilders.State
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.tile
import androidx.wear.tiles.timeline
import androidx.wear.tiles.timelineEntry
import com.google.android.horologist.tiles.render.TileLayoutRenderer
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

/**
 * A [TileLayoutRenderer] designed with typical but restrictive limitations, such as a single tile
 * in the timeline, and fixed resources that will be updated by changing ids instead of version.
 */
abstract class SingleTileLayoutRendererWithState<T>(
    /**
     * The context to avoid passing in through each render method.
     */
    val context: Context,
    val debugResourceMode: Boolean = false,
) {
    open fun getFreshnessIntervalMillis(state: T): Long = 0L

    fun MaterialScope.renderTimeline(
        state: T,
        requestParams: RequestBuilders.TileRequest,
    ): Tile {
        val rootLayout = renderTile(state, requestParams.deviceConfiguration)
        val tileState = createState(state)

        return tile(
            timeline = timeline(timelineEntry(layout = rootLayout)),
            freshness = getFreshnessIntervalMillis(state).milliseconds,
            state = tileState,
            resourcesVersion = if (debugResourceMode) {
                UUID.randomUUID().toString()
            } else {
                getResourcesVersionForTileState(state)
            }
        )
    }

    open fun getResourcesVersionForTileState(state: T): String? = null

    /**
     * Render a single tile as a LayoutElement, that will be the only item in the timeline.
     */
    abstract fun MaterialScope.renderTile(
        state: T,
        deviceParameters: DeviceParametersBuilders.DeviceParameters,
    ): LayoutElement

    open fun createState(state: T): State = State.Builder().build()
}
