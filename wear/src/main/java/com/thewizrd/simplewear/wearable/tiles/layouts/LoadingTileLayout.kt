@file:Suppress("FunctionName")
package com.thewizrd.simplewear.wearable.tiles.layouts

import android.content.Context
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.material3.CardDefaults.filledTonalCardColors
import androidx.wear.protolayout.material3.DataCardStyle
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.Typography.BODY_MEDIUM
import androidx.wear.protolayout.material3.materialScopeWithResources
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textDataCard
import androidx.wear.protolayout.material3.textEdgeButton
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.modifiers.loadAction
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tiles.tooling.preview.TilePreviewHelper
import com.thewizrd.simplewear.R
import com.thewizrd.simplewear.ui.tiles.tools.WearPreviewDevices

internal fun MaterialScope.LoadingTileLayout(
    context: Context,
    title: String? = null
): LayoutElement =
    primaryLayout(
        titleSlot = title?.let {
            {
                text(text = it.layoutString)
            }
        },
        mainSlot = {
            textDataCard(
                onClick = clickable(loadAction()),
                width = expand(),
                height = expand(),
                title = {
                    text(
                        text = context.getString(R.string.state_loading).layoutString,
                        typography = BODY_MEDIUM,
                        maxLines = 3
                    )
                },
                colors = filledTonalCardColors(),
                style = DataCardStyle.smallDataCardStyle()
            )
        },
        bottomSlot = {
            textEdgeButton(
                onClick = clickable(loadAction()),
                labelContent = {
                    text(context.getString(R.string.action_refresh).layoutString)
                }
            )
        }
    )

@WearPreviewDevices
private fun LoadingTilePreview(context: Context) = TilePreviewData(
    onTileRequest = { request ->
        TilePreviewHelper.singleTimelineEntryTileBuilder(
            layoutElement = materialScopeWithResources(
                context = context,
                protoLayoutScope = request.scope,
                deviceConfiguration = request.deviceConfiguration
            ) {
                LoadingTileLayout(context)
            }
        ).build()
    }
)