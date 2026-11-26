package com.thewizrd.simplewear.wearable.tiles

import android.content.ComponentName
import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.StateBuilders
import androidx.wear.protolayout.expression.AppDataKey
import androidx.wear.protolayout.expression.DynamicDataBuilders
import androidx.wear.protolayout.layout.box
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.clickable
import com.thewizrd.simplewear.PhoneSyncActivity
import com.thewizrd.simplewear.R
import com.thewizrd.simplewear.wearable.tiles.layouts.DashboardTileLayout
import com.thewizrd.simplewear.wearable.tiles.layouts.LoadingTileLayout
import kotlin.time.Duration.Companion.minutes

class DashboardTileRenderer(context: Context, debugResourceMode: Boolean = false) :
    SingleTileLayoutRendererWithState<DashboardTileState>(context, debugResourceMode) {
    companion object {
        fun getTapAction(context: Context): ActionBuilders.Action {
            return ActionBuilders.launchAction(
                ComponentName(context, PhoneSyncActivity::class.java)
            )
        }
    }

    override fun getFreshnessIntervalMillis(state: DashboardTileState) =
        5.minutes.inWholeMilliseconds

    override fun createState(state: DashboardTileState): StateBuilders.State {
        return StateBuilders.State.Builder()
            .apply {
                state.actions.forEach { (actionType, _) ->
                    addKeyToValueMapping(
                        AppDataKey(actionType.name),
                        DynamicDataBuilders.DynamicDataValue.fromBool(
                            state.isActionEnabled(actionType)
                        )
                    )
                }
            }
            .build()
    }

    override fun MaterialScope.renderTile(
        state: DashboardTileState,
        deviceParameters: DeviceParametersBuilders.DeviceParameters
    ): LayoutElementBuilders.LayoutElement {
        return box(
            modifier = LayoutModifier.clickable(
                action = getTapAction(context)
            ),
            height = expand(),
            width = expand(),
            contents = arrayOf(
                if (state.isEmpty) {
                    LoadingTileLayout(
                        context,
                        title = context.getString(R.string.title_activity_dashboard)
                    )
                } else {
                    DashboardTileLayout(context, state)
                }
            )
        )
    }
}