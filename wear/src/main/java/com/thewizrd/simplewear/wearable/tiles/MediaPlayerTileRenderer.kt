package com.thewizrd.simplewear.wearable.tiles

import android.content.ComponentName
import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.layout.box
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.clickable
import com.thewizrd.shared_resources.media.PlaybackState
import com.thewizrd.simplewear.BuildConfig
import com.thewizrd.simplewear.wearable.tiles.layouts.MediaPlayerTileLayout

class MediaPlayerTileRenderer(context: Context, debugResourceMode: Boolean = false) :
    SingleTileLayoutRendererWithState<MediaPlayerTileState>(context, debugResourceMode) {
    companion object {
        fun getTapAction(context: Context): ActionBuilders.Action {
            return ActionBuilders.launchAction(
                ComponentName(context.packageName, context.packageName.run {
                    if (BuildConfig.DEBUG) removeSuffix(".debug") else this
                } + ".MediaControllerActivity")
            )
        }
    }

    override fun MaterialScope.renderTile(
        state: MediaPlayerTileState,
        deviceParameters: DeviceParametersBuilders.DeviceParameters
    ): LayoutElementBuilders.LayoutElement {
        return box(
            modifier = LayoutModifier.clickable(
                action = getTapAction(context)
            ),
            height = expand(),
            width = expand(),
            contents = arrayOf(
                MediaPlayerTileLayout(context, deviceParameters, state)
            )
        )
    }

    override fun getResourcesVersionForTileState(state: MediaPlayerTileState): String {
        return "${state.title}:${state.artist}:${state.artwork?.size}"
    }

    override fun getFreshnessIntervalMillis(state: MediaPlayerTileState): Long {
        val position = state.positionState

        return if (state.playbackState == PlaybackState.PLAYING && position != null && position.durationMs > 0) {
            val elapsedTime = System.currentTimeMillis() - position.currentTimeMs
            val estimatedPosition =
                (position.currentPositionMs + (elapsedTime * position.playbackSpeed)).toLong()

            // Ensure we don't return negative freshness if estimatedPosition somehow exceeds duration
            (position.durationMs - estimatedPosition).coerceAtLeast(0L)
        } else {
            super.getFreshnessIntervalMillis(state)
        }
    }
}