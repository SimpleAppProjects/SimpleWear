@file:OptIn(ProtoLayoutExperimental::class)
@file:Suppress("FunctionName")

package com.thewizrd.simplewear.wearable.tiles.layouts

import android.annotation.SuppressLint
import android.content.Context
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.toBitmapOrNull
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DeviceParametersBuilders.SCREEN_SHAPE_ROUND
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.DimensionBuilders.WrappedDimensionProp
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.weight
import androidx.wear.protolayout.LayoutElementBuilders.CONTENT_SCALE_MODE_FIT
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.Image
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.LayoutElementBuilders.TEXT_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.TEXT_OVERFLOW_MARQUEE
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_BOTTOM
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_TOP
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_UNDEFINED
import androidx.wear.protolayout.ModifiersBuilders.Corner
import androidx.wear.protolayout.ModifiersBuilders.Padding
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicFloat
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicInstant
import androidx.wear.protolayout.expression.ProtoLayoutExperimental
import androidx.wear.protolayout.layout.androidImageResource
import androidx.wear.protolayout.layout.box
import androidx.wear.protolayout.layout.column
import androidx.wear.protolayout.layout.imageResource
import androidx.wear.protolayout.layout.inlineImageResource
import androidx.wear.protolayout.layout.row
import androidx.wear.protolayout.layout.spacer
import androidx.wear.protolayout.material3.CardDefaults.filledTonalCardColors
import androidx.wear.protolayout.material3.DataCardStyle
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.ProgressIndicatorColors
import androidx.wear.protolayout.material3.Typography.BODY_MEDIUM
import androidx.wear.protolayout.material3.Typography.TITLE_MEDIUM
import androidx.wear.protolayout.material3.buttonGroup
import androidx.wear.protolayout.material3.circularProgressIndicator
import androidx.wear.protolayout.material3.icon
import androidx.wear.protolayout.material3.iconButton
import androidx.wear.protolayout.material3.iconEdgeButton
import androidx.wear.protolayout.material3.materialScopeWithResources
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textDataCard
import androidx.wear.protolayout.material3.textEdgeButton
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.background
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.modifiers.clip
import androidx.wear.protolayout.modifiers.contentDescription
import androidx.wear.protolayout.modifiers.loadAction
import androidx.wear.protolayout.modifiers.padding
import androidx.wear.protolayout.types.argb
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tiles.tooling.preview.TilePreviewHelper
import com.thewizrd.shared_resources.actions.AudioStreamState
import com.thewizrd.shared_resources.actions.AudioStreamType
import com.thewizrd.shared_resources.helpers.WearConnectionStatus
import com.thewizrd.shared_resources.media.PlaybackState
import com.thewizrd.shared_resources.media.PositionState
import com.thewizrd.shared_resources.utils.ContextUtils.dpToPx
import com.thewizrd.shared_resources.utils.ImageUtils.toByteArray
import com.thewizrd.simplewear.R
import com.thewizrd.simplewear.ui.tiles.tools.WearPreviewDevices
import com.thewizrd.simplewear.wearable.tiles.ID_APPICON
import com.thewizrd.simplewear.wearable.tiles.ID_ARTWORK
import com.thewizrd.simplewear.wearable.tiles.ID_OPENONPHONE
import com.thewizrd.simplewear.wearable.tiles.ID_PAUSE
import com.thewizrd.simplewear.wearable.tiles.ID_PHONEDISCONNECTED
import com.thewizrd.simplewear.wearable.tiles.ID_PLAY
import com.thewizrd.simplewear.wearable.tiles.ID_PREVIOUS
import com.thewizrd.simplewear.wearable.tiles.ID_SKIP
import com.thewizrd.simplewear.wearable.tiles.ID_VOL_DOWN
import com.thewizrd.simplewear.wearable.tiles.ID_VOL_UP
import com.thewizrd.simplewear.wearable.tiles.MediaPlayerTileMessenger.PlayerAction
import com.thewizrd.simplewear.wearable.tiles.MediaPlayerTileRenderer
import com.thewizrd.simplewear.wearable.tiles.MediaPlayerTileState
import kotlinx.coroutines.runBlocking
import java.time.Instant
import kotlin.math.ceil
import kotlin.math.max
import com.google.android.gms.base.R as gmsBaseRes
import com.thewizrd.shared_resources.R as sharedRes

@SuppressLint("ProtoLayoutPrimaryLayoutResponsive")
@OptIn(ProtoLayoutExperimental::class)
internal fun MaterialScope.MediaPlayerTileLayout(
    context: Context,
    deviceParameters: DeviceParameters,
    state: MediaPlayerTileState
): LayoutElement =
    if (state.connectionStatus != WearConnectionStatus.CONNECTED) {
        when (state.connectionStatus) {
            WearConnectionStatus.APPNOTINSTALLED -> {
                primaryLayout(
                    titleSlot = {
                        text(text = context.getString(sharedRes.string.title_media_controller).layoutString)
                    },
                    mainSlot = {
                        textDataCard(
                            onClick = clickable(
                                action = MediaPlayerTileRenderer.getTapAction(context)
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
                                    gmsBaseRes.string.common_open_on_phone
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
                        text(text = context.getString(sharedRes.string.title_media_controller).layoutString)
                    },
                    mainSlot = {
                        textDataCard(
                            onClick = clickable(
                                action = MediaPlayerTileRenderer.getTapAction(context)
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
    } else if (state.isEmpty || state.playbackState == null || state.playbackState == PlaybackState.NONE) {
        primaryLayout(
            titleSlot = {
                text(text = context.getString(sharedRes.string.title_media_controller).layoutString)
            },
            mainSlot = {
                textDataCard(
                    onClick = clickable(
                        action = MediaPlayerTileRenderer.getTapAction(context)
                    ),
                    width = expand(),
                    height = expand(),
                    title = {
                        text(
                            text = context.getString(R.string.message_playback_stopped).layoutString,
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
                    onClick = clickable(id = PlayerAction.PLAY.name),
                    labelContent = {
                        text(context.getString(R.string.action_play).layoutString)
                    }
                )
            }
        )
    } else {
        box(
            width = expand(),
            height = expand(),
            contents = arrayOf(
                Image.Builder(protoLayoutScope)
                    .setImageResource(
                        imageResource(
                            inlineImage = inlineImageResource(
                                compressedBytes = state.artwork ?: byteArrayOf(),
                                widthPx = 300,
                                heightPx = 300
                            )
                        ),
                        ID_ARTWORK
                    )
                    .setWidth(expand())
                    .setHeight(expand())
                    .setContentScaleMode(CONTENT_SCALE_MODE_FIT)
                    .build(),
                box(
                    width = expand(),
                    height = expand(),
                    modifier = LayoutModifier.background(color = 0xAA000000.argb),
                    contents = arrayOf(
                        column(
                            width = expand(),
                            height = expand(),
                            contents = arrayOf(
                                box(
                                    width = expand(),
                                    height = WrappedDimensionProp.Builder()
                                        .apply {
                                            if (deviceParameters.isLargeHeight()) {
                                                setMinimumSize(dp(0f))
                                            } else {
                                                setMinimumSize(dp(68f))
                                            }
                                        }
                                        .build(),
                                    horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
                                    verticalAlignment = VERTICAL_ALIGN_BOTTOM,
                                    modifier = LayoutModifier.padding(
                                        top = deviceParameters.getScreenSizeInDpFromPercentage(
                                            if (deviceParameters.isLargeHeight()) {
                                                13.2f
                                            } else {
                                                12f
                                            }
                                        ),
                                        bottom = deviceParameters.getScreenSizeInDpFromPercentage(
                                            if (deviceParameters.isLargeHeight()) {
                                                6f
                                            } else {
                                                2f
                                            }
                                        ),
                                    ),
                                    contents = arrayOf(
                                        column(
                                            height = dp(38f),
                                            contents = mutableListOf<LayoutElement>()
                                                .apply {
                                                    if (!state.title.isNullOrBlank()) {
                                                        add(
                                                            box(
                                                                width = dp(
                                                                    deviceParameters.getScreenWidthInDpFromPercentage(
                                                                        66.72f
                                                                    )
                                                                ),
                                                                height = dp(20f),
                                                                horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
                                                                contents = arrayOf(
                                                                    text(
                                                                        text = state.title.layoutString,
                                                                        maxLines = 1,
                                                                        alignment = TEXT_ALIGN_CENTER,
                                                                        overflow = TEXT_OVERFLOW_MARQUEE,
                                                                        typography = TITLE_MEDIUM,
                                                                        color = colorScheme.onSurface
                                                                    )
                                                                )
                                                            )
                                                        )
                                                    }

                                                    if (!state.artist.isNullOrBlank()) {
                                                        add(
                                                            box(
                                                                width = dp(
                                                                    deviceConfiguration.getScreenWidthInDpFromPercentage(
                                                                        if (deviceConfiguration.isLargeWidth()) {
                                                                            71f
                                                                        } else {
                                                                            75f
                                                                        }
                                                                    )
                                                                ),
                                                                height = dp(18f),
                                                                horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
                                                                contents = arrayOf(
                                                                    text(
                                                                        text = state.artist.layoutString,
                                                                        maxLines = 1,
                                                                        alignment = TEXT_ALIGN_CENTER,
                                                                        overflow = TEXT_OVERFLOW_MARQUEE,
                                                                        typography = BODY_MEDIUM,
                                                                        color = colorScheme.onSurface
                                                                    )
                                                                )
                                                            )
                                                        )
                                                    }
                                                }
                                                .toTypedArray()
                                        )
                                    )
                                ),
                                box(
                                    width = expand(),
                                    height = WrappedDimensionProp.Builder()
                                        .apply {
                                            if (deviceParameters.isLargeHeight()) {
                                                setMinimumSize(dp(80f))
                                            } else {
                                                setMinimumSize(dp(64f))
                                            }
                                        }
                                        .build(),
                                    contents = arrayOf(
                                        buttonGroup(
                                            height = middleButtonSize(),
                                            width = expand(),
                                            spacing = 0f
                                        ) {
                                            buttonGroupItem {
                                                PlayerButton(action = PlayerAction.PREVIOUS)
                                            }

                                            buttonGroupItem {
                                                PlayPauseButton(state)
                                            }

                                            buttonGroupItem {
                                                PlayerButton(action = PlayerAction.NEXT)
                                            }
                                        }
                                    )
                                ),
                                box(
                                    width = expand(),
                                    height = weight(1f),
                                    contents = arrayOf(
                                        SettingsButtonLayout(state)
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    }

private fun MaterialScope.SettingsButtonLayout(
    state: MediaPlayerTileState
): LayoutElement {
    return if (deviceConfiguration.screenShape == SCREEN_SHAPE_ROUND || deviceConfiguration.squareNotSupported()) {
        val isLargeWidth = deviceConfiguration.isLargeWidth()
        val horizontalSpacerPercentage = if (isLargeWidth) 11f else 14.5f

        box(
            width = expand(),
            height = expand(),
            verticalAlignment = VERTICAL_ALIGN_CENTER,
            horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
            contents = arrayOf(
                row(
                    modifier = LayoutModifier.padding(
                        bottom = deviceConfiguration.getScreenSizeInDpFromPercentage(
                            1.2f
                        )
                    ),
                    width = expand(),
                    height = expand(),
                    verticalAlignment = VERTICAL_ALIGN_CENTER,
                    contents = arrayOf(
                        spacer(
                            width = dp(
                                deviceConfiguration.getScreenWidthInDpFromPercentage(
                                    horizontalSpacerPercentage
                                )
                            )
                        ),
                        VolumeButton(PlayerAction.VOL_DOWN),
                        BrandIcon(state.appIcon),
                        VolumeButton(PlayerAction.VOL_UP),
                        spacer(
                            width = dp(
                                deviceConfiguration.getScreenWidthInDpFromPercentage(
                                    horizontalSpacerPercentage
                                )
                            )
                        )
                    )
                )
            )
        )
    } else {
        box(
            width = expand(),
            height = expand(),
            verticalAlignment = VERTICAL_ALIGN_CENTER,
            horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
            contents = arrayOf(
                row(
                    width = expand(),
                    height = expand(),
                    verticalAlignment = VERTICAL_ALIGN_CENTER,
                    contents = arrayOf(
                        spacer(
                            width = dp(deviceConfiguration.getScreenWidthInDpFromPercentage(11f))
                        ),
                        VolumeButton(PlayerAction.VOL_DOWN),
                        BrandIcon(state.appIcon),
                        VolumeButton(PlayerAction.VOL_UP),
                        spacer(
                            width = dp(deviceConfiguration.getScreenWidthInDpFromPercentage(11f))
                        )
                    )
                )
            )
        )
    }
}

private fun MaterialScope.middleButtonSize(): DimensionBuilders.DpProp =
    if (deviceConfiguration.isLargeHeight()) {
        dp(80f)
    } else {
        dp(64f)
    }

private fun MaterialScope.getSideButtonsPadding(
    isLeftButton: Boolean
): Padding {
    val isLargeScreen = deviceConfiguration.isLargeHeight()

    val buttonGroupSpacingPct = if (isLargeScreen) {
        3f
    } else {
        5.2f
    }

    val adj =
        if (deviceConfiguration.screenShape == SCREEN_SHAPE_ROUND || deviceConfiguration.squareNotSupported()) {
        0f
    } else {
        if (deviceConfiguration.isLargeWidth()) 2f else 4f
    }

    return padding(
        start = max(
            if (isLeftButton) {
                deviceConfiguration.getScreenSizeInDpFromPercentage(7.1f)
            } else {
                deviceConfiguration.getScreenSizeInDpFromPercentage(buttonGroupSpacingPct)
            } - adj,
            0f
        ),
        end = max(
            if (!isLeftButton) {
                deviceConfiguration.getScreenSizeInDpFromPercentage(7.1f)
            } else {
                deviceConfiguration.getScreenSizeInDpFromPercentage(buttonGroupSpacingPct)
            } - adj,
            0f
        ),
        top = deviceConfiguration.getScreenSizeInDpFromPercentage(
            if (isLargeScreen) {
                5.2f
            } else {
                4.16f
            }
        ),
        bottom = deviceConfiguration.getScreenSizeInDpFromPercentage(
            if (isLargeScreen) {
                5.2f
            } else {
                4.16f
            }
        ),
        rtlAware = false
    )
}

private fun DeviceParameters.getScreenSizeInDpFromPercentage(
    percent: Float
): Float {
    return ceil(screenHeightDp * percent / 100f)
}

private fun DeviceParameters.getScreenWidthInDpFromPercentage(
    percent: Float
): Float {
    return ceil(screenWidthDp * percent / 100f)
}

private fun MaterialScope.PlayerButton(
    action: PlayerAction
): LayoutElement {
    val buttonPadding = getSideButtonsPadding(
        isLeftButton = action == PlayerAction.PREVIOUS
    )
    val resource = getResourceForPlayerAction(action)

    return box(
        iconButton(
            onClick = clickable(id = action.name),
            width = expand(),
            height = expand(),
            iconContent = {
                icon(
                    resource = imageResource(androidImage = androidImageResource(resource.second)),
                    protoLayoutResourceId = resource.first
                )
            }
        ),
        modifier = LayoutModifier.padding(buttonPadding),
        width = expand(),
        height = expand(),
    )
}

private fun MaterialScope.PlayPauseButton(
    state: MediaPlayerTileState
): LayoutElement {
    val middleButtonSize = middleButtonSize()

    val action = if (state.playbackState != PlaybackState.PLAYING) {
        PlayerAction.PLAY
    } else {
        PlayerAction.PAUSE
    }

    val resource = getResourceForPlayerAction(action)

    val playerButtonContent = box(
        iconButton(
            onClick = clickable(id = action.name),
            width = dp(middleButtonSize.value - 14f),
            height = dp(middleButtonSize.value - 14f),
            iconContent = {
                icon(
                    resource = imageResource(androidImage = androidImageResource(resource.second)),
                    protoLayoutResourceId = resource.first
                )
            }
        )
    )

    return if (deviceConfiguration.supportsDynamicValue() && state.positionState != null) {
        val actualPercent =
            state.positionState.currentPositionMs.toFloat() / state.positionState.durationMs.toFloat()

        box(
            width = WrappedDimensionProp.Builder().setMinimumSize(middleButtonSize).build(),
            height = WrappedDimensionProp.Builder().setMinimumSize(middleButtonSize).build(),
            horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
            verticalAlignment = VERTICAL_ALIGN_CENTER,
            contents = arrayOf(
                playerButtonContent,
                circularProgressIndicator(
                    staticProgress = actualPercent,
                    dynamicProgress = if (state.playbackState == PlaybackState.PLAYING) {
                        val durationFloat =
                            state.positionState.durationMs.toFloat() / 1000f

                        val positionFractional =
                            DynamicInstant.withSecondsPrecision(
                                Instant.ofEpochMilli(
                                    state.positionState.currentTimeMs
                                )
                            ).durationUntil(
                                DynamicInstant.platformTimeWithSecondsPrecision()
                            )
                                .toIntSeconds()
                                .asFloat()
                                .times(state.positionState.playbackSpeed)
                                .plus(state.positionState.currentPositionMs.toFloat() / 1000f)

                        val predictedPercent =
                            DynamicFloat.onCondition(
                                positionFractional.gt(
                                    durationFloat
                                )
                            )
                                .use(
                                    durationFloat
                                )
                                .elseUse(
                                    positionFractional
                                )
                                .div(
                                    durationFloat
                                )

                        DynamicFloat.onCondition(
                            predictedPercent.gt(
                                0f
                            )
                        )
                            .use(
                                predictedPercent
                            )
                            .elseUse(0f)
                            .animate()
                    } else {
                        null
                    },
                    startAngleDegrees = 0f,
                    endAngleDegrees = 360f,
                    strokeWidth = 4f,
                    colors = ProgressIndicatorColors(
                        colorScheme.onSecondaryContainer,
                        colorScheme.outline
                    )
                )
            )
        )
    } else {
        playerButtonContent
    }
}

private fun MaterialScope.VolumeButton(
    action: PlayerAction
): LayoutElement {
    val resource = getResourceForPlayerAction(action)

    return box(
        width = weight(1f),
        height = expand(),
        horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
        verticalAlignment = if (deviceConfiguration.screenShape == SCREEN_SHAPE_ROUND || deviceConfiguration.squareNotSupported()) {
            VERTICAL_ALIGN_TOP
        } else {
            VERTICAL_ALIGN_CENTER
        },
        contents = arrayOf(
            box(
                icon(
                    resource = imageResource(androidImage = androidImageResource(resource.second)),
                    protoLayoutResourceId = resource.first,
                    width = dp(20f),
                    height = dp(20f),
                    tintColor = colorScheme.onSurface
                ),
                width = getSettingsIconWidth(),
                height = getSettingsIconHeight(),
                modifier = LayoutModifier
                    .background(
                        ColorUtils.setAlphaComponent(
                            colorScheme.onSurface.staticArgb,
                            (0xFF * 0.24f).toInt()
                        ).argb
                    )
                    .clip(
                        Corner.Builder()
                            .setRadius(dp(22f))
                            .build()
                    )
                    .clickable(
                        id = action.name,
                        action = loadAction()
                    )
            )
        )
    )
}

private fun MaterialScope.BrandIcon(
    compressedBytes: ByteArray? = byteArrayOf()
): LayoutElement {
    val size = context.dpToPx(24f).toInt()

    return box(
        width = weight(1f),
        height = expand(),
        modifier = if (deviceConfiguration.screenShape == SCREEN_SHAPE_ROUND || deviceConfiguration.squareNotSupported()) {
            LayoutModifier.padding(bottom = deviceConfiguration.screenHeightDp * 0.03f)
        } else {
            null
        },
        verticalAlignment = if (deviceConfiguration.screenShape == SCREEN_SHAPE_ROUND || deviceConfiguration.squareNotSupported()) {
            VERTICAL_ALIGN_BOTTOM
        } else {
            VERTICAL_ALIGN_UNDEFINED
        },
        contents = arrayOf(
            icon(
                resource = imageResource(
                    inlineImage = inlineImageResource(
                        compressedBytes = compressedBytes ?: byteArrayOf(),
                        widthPx = size,
                        heightPx = size
                    )
                ),
                protoLayoutResourceId = ID_APPICON,
                width = getSettingsIconHeight(),
                height = getSettingsIconHeight()
            )
        )
    )
}

private fun MaterialScope.getSettingsIconHeight(): DimensionBuilders.DpProp {
    return if (!deviceConfiguration.isSmallWatch()) {
        dp(32f)
    } else {
        dp(24f)
    }
}

private fun MaterialScope.getSettingsIconWidth(): DimensionBuilders.DpProp {
    return if (!deviceConfiguration.isSmallWatch()) {
        dp(40f)
    } else {
        dp(32f)
    }
}

private fun getResourceForPlayerAction(action: PlayerAction): Pair<String, Int> {
    return when (action) {
        PlayerAction.PLAY -> ID_PLAY to sharedRes.drawable.ic_play_arrow_white_24dp
        PlayerAction.PAUSE -> ID_PAUSE to sharedRes.drawable.ic_baseline_pause_24
        PlayerAction.PREVIOUS -> ID_PREVIOUS to sharedRes.drawable.ic_baseline_skip_previous_24
        PlayerAction.NEXT -> ID_SKIP to sharedRes.drawable.ic_baseline_skip_next_24
        PlayerAction.VOL_UP -> ID_VOL_UP to sharedRes.drawable.ic_volume_up_white_24dp
        PlayerAction.VOL_DOWN -> ID_VOL_DOWN to sharedRes.drawable.ic_baseline_volume_down_24
    }
}

@WearPreviewDevices
private fun MediaPlayerTilePreview(context: Context): TilePreviewData {
    val state = MediaPlayerTileState(
        connectionStatus = WearConnectionStatus.CONNECTED,
        title = "Title",
        artist = "Artist",
        playbackState = PlaybackState.PAUSED,
        audioStreamState = AudioStreamState(3, 0, 5, AudioStreamType.MUSIC),
        positionState = PositionState(100, 50),
        artwork = runBlocking {
            ContextCompat.getDrawable(
                context,
                gmsBaseRes.drawable.common_google_signin_btn_icon_dark_normal
            )?.toBitmapOrNull()
                ?.toByteArray()
        },
        appIcon = runBlocking {
            ContextCompat.getDrawable(context, sharedRes.drawable.ic_play_circle_simpleblue)
                ?.toBitmapOrNull()
                ?.toByteArray()
        }
    )
    val renderer = MediaPlayerTileRenderer(context, debugResourceMode = true)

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
private fun MediaPlayerEmptyTilePreview(context: Context): TilePreviewData {
    val state = MediaPlayerTileState(
        connectionStatus = WearConnectionStatus.DISCONNECTED,
        title = null,
        artist = null,
        playbackState = null,
        audioStreamState = null,
        artwork = null
    )
    val renderer = MediaPlayerTileRenderer(context, debugResourceMode = true)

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
private fun MediaPlayerNotPlayingTilePreview(context: Context): TilePreviewData {
    val state = MediaPlayerTileState(
        connectionStatus = WearConnectionStatus.CONNECTED,
        title = null,
        artist = null,
        playbackState = PlaybackState.NONE,
        audioStreamState = AudioStreamState(3, 0, 5, AudioStreamType.MUSIC),
        artwork = null,
        appIcon = runBlocking {
            ContextCompat.getDrawable(context, sharedRes.drawable.ic_play_circle_simpleblue)
                ?.toBitmapOrNull()
                ?.toByteArray()
        }
    )
    val renderer = MediaPlayerTileRenderer(context, debugResourceMode = true)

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