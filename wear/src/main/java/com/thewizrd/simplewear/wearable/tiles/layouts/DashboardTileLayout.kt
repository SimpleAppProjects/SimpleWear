@file:OptIn(ProtoLayoutExperimental::class)
@file:Suppress("FunctionName")

package com.thewizrd.simplewear.wearable.tiles.layouts

import android.content.Context
import androidx.annotation.OptIn
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.sp
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.FONT_VARIANT_BODY
import androidx.wear.protolayout.LayoutElementBuilders.FONT_WEIGHT_MEDIUM
import androidx.wear.protolayout.LayoutElementBuilders.FontStyle
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.LayoutElementBuilders.SpanImage
import androidx.wear.protolayout.LayoutElementBuilders.SpanText
import androidx.wear.protolayout.LayoutElementBuilders.Spannable
import androidx.wear.protolayout.LayoutElementBuilders.TEXT_OVERFLOW_MARQUEE
import androidx.wear.protolayout.StateBuilders
import androidx.wear.protolayout.expression.AppDataKey
import androidx.wear.protolayout.expression.DynamicBuilders
import androidx.wear.protolayout.expression.DynamicDataBuilders
import androidx.wear.protolayout.expression.ProtoLayoutExperimental
import androidx.wear.protolayout.layout.androidImageResource
import androidx.wear.protolayout.layout.imageResource
import androidx.wear.protolayout.material3.ButtonDefaults.filledTonalButtonColors
import androidx.wear.protolayout.material3.ButtonGroupDefaults.DEFAULT_SPACER_BETWEEN_BUTTON_GROUPS
import androidx.wear.protolayout.material3.CardDefaults.filledTonalCardColors
import androidx.wear.protolayout.material3.DataCardStyle
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.Typography.BODY_MEDIUM
import androidx.wear.protolayout.material3.buttonGroup
import androidx.wear.protolayout.material3.icon
import androidx.wear.protolayout.material3.iconButton
import androidx.wear.protolayout.material3.iconEdgeButton
import androidx.wear.protolayout.material3.materialScopeWithResources
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textDataCard
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.modifiers.contentDescription
import androidx.wear.protolayout.types.LayoutColor
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tiles.tooling.preview.TilePreviewHelper
import com.thewizrd.shared_resources.actions.Actions
import com.thewizrd.shared_resources.actions.BatteryStatus
import com.thewizrd.shared_resources.actions.DNDChoice
import com.thewizrd.shared_resources.actions.LocationState
import com.thewizrd.shared_resources.actions.MultiChoiceAction
import com.thewizrd.shared_resources.actions.NormalAction
import com.thewizrd.shared_resources.actions.RingerChoice
import com.thewizrd.shared_resources.actions.ToggleAction
import com.thewizrd.shared_resources.helpers.WearConnectionStatus
import com.thewizrd.simplewear.R
import com.thewizrd.simplewear.ui.tiles.tools.WearPreviewDevices
import com.thewizrd.simplewear.wearable.tiles.DashboardTileRenderer
import com.thewizrd.simplewear.wearable.tiles.DashboardTileState
import com.thewizrd.simplewear.wearable.tiles.ID_BATTERY
import com.thewizrd.simplewear.wearable.tiles.ID_BATTERY_CHARGING
import com.thewizrd.simplewear.wearable.tiles.ID_BATTERY_SAVER
import com.thewizrd.simplewear.wearable.tiles.ID_BT_OFF
import com.thewizrd.simplewear.wearable.tiles.ID_BT_ON
import com.thewizrd.simplewear.wearable.tiles.ID_BUTTON_DISABLED
import com.thewizrd.simplewear.wearable.tiles.ID_BUTTON_ENABLED
import com.thewizrd.simplewear.wearable.tiles.ID_DATA_OFF
import com.thewizrd.simplewear.wearable.tiles.ID_DATA_ON
import com.thewizrd.simplewear.wearable.tiles.ID_DND_ALARMS
import com.thewizrd.simplewear.wearable.tiles.ID_DND_OFF
import com.thewizrd.simplewear.wearable.tiles.ID_DND_PRIORITY
import com.thewizrd.simplewear.wearable.tiles.ID_DND_SILENCE
import com.thewizrd.simplewear.wearable.tiles.ID_FLASHLIGHT
import com.thewizrd.simplewear.wearable.tiles.ID_HOTSPOT
import com.thewizrd.simplewear.wearable.tiles.ID_LOCATION_BATSAVER
import com.thewizrd.simplewear.wearable.tiles.ID_LOCATION_HIGHACC
import com.thewizrd.simplewear.wearable.tiles.ID_LOCATION_OFF
import com.thewizrd.simplewear.wearable.tiles.ID_LOCATION_SENSORSONLY
import com.thewizrd.simplewear.wearable.tiles.ID_LOCK
import com.thewizrd.simplewear.wearable.tiles.ID_NFC_OFF
import com.thewizrd.simplewear.wearable.tiles.ID_NFC_ON
import com.thewizrd.simplewear.wearable.tiles.ID_OPENONPHONE
import com.thewizrd.simplewear.wearable.tiles.ID_PHONEDISCONNECTED
import com.thewizrd.simplewear.wearable.tiles.ID_RINGER_SILENT
import com.thewizrd.simplewear.wearable.tiles.ID_RINGER_SOUND
import com.thewizrd.simplewear.wearable.tiles.ID_RINGER_VIB
import com.thewizrd.simplewear.wearable.tiles.ID_WIFI_OFF
import com.thewizrd.simplewear.wearable.tiles.ID_WIFI_ON
import java.util.Locale
import androidx.wear.compose.material3.R as wearM3Res
import com.google.android.gms.base.R as gmsBaseRes
import com.thewizrd.shared_resources.R as sharedRes

internal fun MaterialScope.DashboardTileLayout(
    context: Context,
    state: DashboardTileState
): LayoutElement =
    if (state.connectionStatus != WearConnectionStatus.CONNECTED) {
        when (state.connectionStatus) {
            WearConnectionStatus.APPNOTINSTALLED -> {
                primaryLayout(
                    titleSlot = {
                        text(text = context.getString(R.string.title_activity_dashboard).layoutString)
                    },
                    mainSlot = {
                        textDataCard(
                            onClick = clickable(
                                action = DashboardTileRenderer.getTapAction(
                                    context
                                )
                            ),
                            width = expand(),
                            height = expand(),
                            title = {
                                text(
                                    text = context.getString(R.string.error_notinstalled).layoutString,
                                    typography = BODY_MEDIUM,
                                    maxLines = 3
                                )
                            },
                            colors = filledTonalCardColors(),
                            style = DataCardStyle.smallDataCardStyle()
                        )
                    },
                    bottomSlot = {
                        iconEdgeButton(
                            modifier = LayoutModifier.contentDescription(
                                context.getString(
                                    wearM3Res.string.wear_m3c_open_on_phone_icon_content_description
                                )
                            ),
                            onClick = clickable(id = ID_OPENONPHONE),
                            iconContent = {
                                icon(
                                    resource = imageResource(
                                        androidImage = androidImageResource(
                                            gmsBaseRes.drawable.common_full_open_on_phone
                                        )
                                    ),
                                    protoLayoutResourceId = ID_OPENONPHONE
                                )
                            }
                        )
                    }
                )
            }

            else -> {
                primaryLayout(
                    titleSlot = {
                        text(text = context.getString(R.string.title_activity_dashboard).layoutString)
                    },
                    mainSlot = {
                        textDataCard(
                            onClick = clickable(
                                action = DashboardTileRenderer.getTapAction(
                                    context
                                )
                            ),
                            width = expand(),
                            height = expand(),
                            title = {
                                text(
                                    text = context.getString(R.string.status_disconnected).layoutString,
                                    typography = BODY_MEDIUM,
                                    maxLines = 3
                                )
                            },
                            colors = filledTonalCardColors(),
                            style = DataCardStyle.smallDataCardStyle()
                        )
                    },
                    bottomSlot = {
                        iconEdgeButton(
                            modifier = LayoutModifier.contentDescription(context.getString(R.string.status_disconnected)),
                            onClick = clickable(id = ID_PHONEDISCONNECTED),
                            iconContent = {
                                icon(
                                    resource = imageResource(
                                        androidImage = androidImageResource(
                                            sharedRes.drawable.ic_phonelink_erase_white_24dp
                                        )
                                    ),
                                    protoLayoutResourceId = ID_PHONEDISCONNECTED
                                )
                            }
                        )
                    }
                )
            }
        }
    } else {
        primaryLayout(
            titleSlot = state.takeIf { it.showBatteryStatus }?.let { state ->
                {
                    Spannable.Builder()
                        .addSpan(
                            SpanImage.Builder()
                                .setResourceId(
                                    state.batteryStatus?.let { status ->
                                        if (status.isCharging) ID_BATTERY_CHARGING else ID_BATTERY
                                    } ?: ID_BATTERY
                                )
                                .setWidth(dp(16f))
                                .setHeight(dp(16f))
                                .build()
                        )
                        .addSpan(
                            SpanText.Builder()
                                .setText(
                                    state.batteryStatus?.let { status ->
                                        String.format(
                                            Locale.ROOT,
                                            "%d%%, %s",
                                            status.batteryLevel,
                                            if (status.isCharging) {
                                                context.getString(R.string.batt_state_charging)
                                            } else context.getString(
                                                R.string.batt_state_discharging
                                            )
                                        )
                                    } ?: context.getString(R.string.state_unknown)
                                )
                                .setFontStyle(
                                    FontStyle.Builder()
                                        .setSize(sp(12f))
                                        .setWeight(FONT_WEIGHT_MEDIUM)
                                        .setVariant(FONT_VARIANT_BODY)
                                        .build()
                                )
                                .build()
                        )
                        .setMaxLines(1)
                        .setMultilineAlignment(HORIZONTAL_ALIGN_CENTER)
                        .setOverflow(TEXT_OVERFLOW_MARQUEE)
                        .build()
                }
            },
            mainSlot = {
                Column.Builder()
                    .setWidth(expand())
                    .setHeight(expand())
                    .apply {
                        val chunks = state.actions.toList().chunked(3)
                        chunks.forEachIndexed { index, chunk ->
                            addContent(
                                buttonGroup {
                                    chunk.forEach { (actionType, _) ->
                                        buttonGroupItem {
                                            ActionButton(state, actionType)
                                        }
                                    }
                                }
                            )

                            if (index < chunks.size - 1) {
                                addContent(DEFAULT_SPACER_BETWEEN_BUTTON_GROUPS)
                            }
                        }
                    }
                    .build()
            }
        )
    }

private fun MaterialScope.ActionButton(
    state: DashboardTileState,
    action: Actions
): LayoutElement {
    val isEnabled = state.isActionEnabled(action)

    return iconButton(
        onClick = clickable(
            id = action.name,
            action = ActionBuilders.LoadAction.Builder()
                .setRequestState(
                    StateBuilders.State.Builder()
                        .addKeyToValueMapping(
                            AppDataKey(action.name),
                            DynamicDataBuilders.DynamicDataValue.fromBool(
                                state.isNextActionEnabled(action)
                            )
                        )
                        .build()
                )
                .build()
        ),
        width = expand(),
        height = expand(),
        iconContent = {
            val resId = getResourceIdForAction(state, action)

            icon(
                resource = imageResource(
                    androidImage = androidImageResource(
                        resources[resId] ?: 0
                    )
                ),
                protoLayoutResourceId = resId
            )
        },
        colors = filledTonalButtonColors().copy(
            containerColor = LayoutColor(
                staticArgb = if (isEnabled) {
                    colorScheme.primaryContainer.staticArgb
                } else {
                    colorScheme.surfaceContainer.staticArgb
                },
                dynamicArgb = DynamicBuilders.DynamicColor
                    .onCondition(
                        DynamicBuilders.DynamicBool.from(AppDataKey(action.name))
                    )
                    .use(colorScheme.primaryContainer.staticArgb)
                    .elseUse(colorScheme.surfaceContainer.staticArgb)
                    .animate()
            ),
            iconColor = LayoutColor(
                staticArgb = if (isEnabled) {
                    colorScheme.onPrimaryContainer.staticArgb
                } else {
                    colorScheme.onSurface.staticArgb
                },
                dynamicArgb = DynamicBuilders.DynamicColor
                    .onCondition(
                        DynamicBuilders.DynamicBool.from(AppDataKey(action.name))
                    )
                    .use(colorScheme.onPrimaryContainer.staticArgb)
                    .elseUse(colorScheme.onSurface.staticArgb)
                    .animate()
            )
        )
    )
}

private fun getResourceIdForAction(state: DashboardTileState, action: Actions): String {
    return when (action) {
        Actions.WIFI -> {
            if ((state.getAction(action) as? ToggleAction)?.isEnabled == true) ID_WIFI_ON else ID_WIFI_OFF
        }

        Actions.BLUETOOTH -> {
            if ((state.getAction(action) as? ToggleAction)?.isEnabled == true) ID_BT_ON else ID_BT_OFF
        }

        Actions.MOBILEDATA -> {
            if ((state.getAction(action) as? ToggleAction)?.isEnabled == true) ID_DATA_ON else ID_DATA_OFF
        }

        Actions.LOCATION -> {
            val locationAction = state.getAction(action)

            val locChoice = if (locationAction is ToggleAction) {
                if (locationAction.isEnabled) LocationState.HIGH_ACCURACY else LocationState.OFF
            } else if (locationAction is MultiChoiceAction) {
                LocationState.valueOf(locationAction.choice)
            } else {
                LocationState.OFF
            }

            when (locChoice) {
                LocationState.OFF -> ID_LOCATION_OFF
                LocationState.SENSORS_ONLY -> ID_LOCATION_SENSORSONLY
                LocationState.BATTERY_SAVING -> ID_LOCATION_BATSAVER
                LocationState.HIGH_ACCURACY -> ID_LOCATION_HIGHACC
            }
        }

        Actions.TORCH -> ID_FLASHLIGHT
        Actions.LOCKSCREEN -> ID_LOCK
        Actions.DONOTDISTURB -> {
            val dndAction = state.getAction(action)

            val dndChoice = if (dndAction is ToggleAction) {
                if (dndAction.isEnabled) DNDChoice.PRIORITY else DNDChoice.OFF
            } else if (dndAction is MultiChoiceAction) {
                DNDChoice.valueOf(dndAction.choice)
            } else {
                DNDChoice.OFF
            }

            when (dndChoice) {
                DNDChoice.OFF -> ID_DND_OFF
                DNDChoice.PRIORITY -> ID_DND_PRIORITY
                DNDChoice.ALARMS -> ID_DND_ALARMS
                DNDChoice.SILENCE -> ID_DND_SILENCE
            }
        }

        Actions.RINGER -> {
            val ringerAction = state.getAction(action) as? MultiChoiceAction
            val ringerChoice = ringerAction?.choice?.let {
                RingerChoice.valueOf(it)
            } ?: RingerChoice.VIBRATION

            when (ringerChoice) {
                RingerChoice.VIBRATION -> ID_RINGER_VIB
                RingerChoice.SOUND -> ID_RINGER_SOUND
                RingerChoice.SILENT -> ID_RINGER_SILENT
            }
        }

        Actions.HOTSPOT -> ID_HOTSPOT

        Actions.NFC -> {
            if ((state.getAction(action) as? ToggleAction)?.isEnabled == true) ID_NFC_ON else ID_NFC_OFF
        }

        Actions.BATTERYSAVER -> ID_BATTERY_SAVER

        else -> ""
    }
}

private val resources = mapOf(
    ID_OPENONPHONE to gmsBaseRes.drawable.common_full_open_on_phone,
    ID_PHONEDISCONNECTED to sharedRes.drawable.ic_phonelink_erase_white_24dp,
    ID_BATTERY to sharedRes.drawable.ic_battery_std_white_24dp,
    ID_BATTERY_CHARGING to sharedRes.drawable.ic_battery_charging_white_24dp,

    ID_WIFI_ON to sharedRes.drawable.ic_network_wifi_white_24dp,
    ID_WIFI_OFF to sharedRes.drawable.ic_signal_wifi_off_white_24dp,

    ID_BT_ON to sharedRes.drawable.ic_bluetooth_white_24dp,
    ID_BT_OFF to sharedRes.drawable.ic_bluetooth_disabled_white_24dp,

    ID_DATA_ON to sharedRes.drawable.ic_network_cell_white_24dp,
    ID_DATA_OFF to sharedRes.drawable.ic_signal_cellular_off_white_24dp,

    ID_LOCATION_OFF to sharedRes.drawable.ic_location_off_white_24dp,
    ID_LOCATION_SENSORSONLY to sharedRes.drawable.ic_baseline_gps_fixed_24dp,
    ID_LOCATION_BATSAVER to sharedRes.drawable.ic_outline_location_on_24dp,
    ID_LOCATION_HIGHACC to sharedRes.drawable.ic_location_on_white_24dp,

    ID_FLASHLIGHT to sharedRes.drawable.ic_lightbulb_outline_white_24dp,

    ID_LOCK to sharedRes.drawable.ic_lock_white_24dp,

    ID_DND_OFF to sharedRes.drawable.ic_do_not_disturb_off_white_24dp,
    ID_DND_PRIORITY to sharedRes.drawable.ic_error_white_24dp,
    ID_DND_ALARMS to sharedRes.drawable.ic_alarm_white_24dp,
    ID_DND_SILENCE to sharedRes.drawable.ic_do_not_disturb_silence_white_24dp,

    ID_RINGER_VIB to sharedRes.drawable.ic_vibration_white_24dp,
    ID_RINGER_SOUND to sharedRes.drawable.ic_notifications_active_white_24dp,
    ID_RINGER_SILENT to sharedRes.drawable.ic_volume_off_white_24dp,

    ID_HOTSPOT to sharedRes.drawable.ic_wifi_tethering,

    ID_NFC_ON to sharedRes.drawable.ic_nfc_on,
    ID_NFC_OFF to sharedRes.drawable.ic_nfc_off,

    ID_BATTERY_SAVER to sharedRes.drawable.ic_battery_saver,

    ID_BUTTON_ENABLED to R.drawable.round_button_enabled,
    ID_BUTTON_DISABLED to R.drawable.round_button_disabled
)

@WearPreviewDevices
private fun DashboardTilePreview(context: Context): TilePreviewData {
    val state = DashboardTileState(
        connectionStatus = WearConnectionStatus.CONNECTED,
        batteryStatus = BatteryStatus(100, true),
        actions = mapOf(
            Actions.WIFI to ToggleAction(Actions.WIFI, true),
            Actions.BLUETOOTH to ToggleAction(Actions.BLUETOOTH, true),
            Actions.LOCKSCREEN to NormalAction(Actions.LOCKSCREEN),
            Actions.DONOTDISTURB to MultiChoiceAction(
                Actions.DONOTDISTURB,
                DNDChoice.OFF.value
            ),
            Actions.RINGER to MultiChoiceAction(Actions.RINGER, RingerChoice.VIBRATION.value),
            Actions.TORCH to NormalAction(Actions.TORCH)
        )
    )
    val renderer = DashboardTileRenderer(context, debugResourceMode = true)

    return TilePreviewData(
        onTileRequest = { request ->
            TilePreviewHelper
                .singleTimelineEntryTileBuilder(
                    layoutElement = materialScopeWithResources(
                        context = context,
                        protoLayoutScope = request.scope,
                        deviceConfiguration = request.deviceConfiguration
                    ) {
                        with(renderer) {
                            renderTile(state, request.deviceConfiguration)
                        }
                    }
                ).build()
        }
    )
}

@WearPreviewDevices
private fun DashboardLoadingTilePreview(context: Context): TilePreviewData {
    val state = DashboardTileState(
        connectionStatus = WearConnectionStatus.CONNECTED,
        batteryStatus = null,
        actions = emptyMap()
    )
    val renderer = DashboardTileRenderer(context, debugResourceMode = true)

    return TilePreviewData(
        onTileRequest = { request ->
            TilePreviewHelper
                .singleTimelineEntryTileBuilder(
                    layoutElement = materialScopeWithResources(
                        context = context,
                        protoLayoutScope = request.scope,
                        deviceConfiguration = request.deviceConfiguration
                    ) {
                        with(renderer) {
                            renderTile(state, request.deviceConfiguration)
                        }
                    }
                ).build()
        }
    )
}

@WearPreviewDevices
private fun DashboardDisconnectTilePreview(context: Context): TilePreviewData {
    val state = DashboardTileState(
        connectionStatus = WearConnectionStatus.DISCONNECTED,
        batteryStatus = BatteryStatus(100, true),
        actions = mapOf(
            Actions.WIFI to ToggleAction(Actions.WIFI, true),
            Actions.BLUETOOTH to ToggleAction(Actions.BLUETOOTH, true),
            Actions.LOCKSCREEN to NormalAction(Actions.LOCKSCREEN),
            Actions.DONOTDISTURB to MultiChoiceAction(
                Actions.DONOTDISTURB,
                DNDChoice.OFF.value
            ),
            Actions.RINGER to MultiChoiceAction(Actions.RINGER, RingerChoice.VIBRATION.value),
            Actions.TORCH to NormalAction(Actions.TORCH)
        )
    )
    val renderer = DashboardTileRenderer(context, debugResourceMode = true)

    return TilePreviewData(
        onTileRequest = { request ->
            TilePreviewHelper
                .singleTimelineEntryTileBuilder(
                    layoutElement = materialScopeWithResources(
                        context = context,
                        protoLayoutScope = request.scope,
                        deviceConfiguration = request.deviceConfiguration
                    ) {
                        with(renderer) {
                            renderTile(state, request.deviceConfiguration)
                        }
                    }
                ).build()
        }
    )
}

@WearPreviewDevices
private fun DashboardNotInstalledTilePreview(context: Context): TilePreviewData {
    val state = DashboardTileState(
        connectionStatus = WearConnectionStatus.APPNOTINSTALLED,
        batteryStatus = BatteryStatus(100, true),
        actions = mapOf(
            Actions.WIFI to ToggleAction(Actions.WIFI, true),
            Actions.BLUETOOTH to ToggleAction(Actions.BLUETOOTH, true),
            Actions.LOCKSCREEN to NormalAction(Actions.LOCKSCREEN),
            Actions.DONOTDISTURB to MultiChoiceAction(
                Actions.DONOTDISTURB,
                DNDChoice.OFF.value
            ),
            Actions.RINGER to MultiChoiceAction(Actions.RINGER, RingerChoice.VIBRATION.value),
            Actions.TORCH to NormalAction(Actions.TORCH)
        )
    )
    val renderer = DashboardTileRenderer(context, debugResourceMode = true)

    return TilePreviewData(
        onTileRequest = { request ->
            TilePreviewHelper
                .singleTimelineEntryTileBuilder(
                    layoutElement = materialScopeWithResources(
                        context = context,
                        protoLayoutScope = request.scope,
                        deviceConfiguration = request.deviceConfiguration
                    ) {
                        with(renderer) {
                            renderTile(state, request.deviceConfiguration)
                        }
                    }
                ).build()
        }
    )
}