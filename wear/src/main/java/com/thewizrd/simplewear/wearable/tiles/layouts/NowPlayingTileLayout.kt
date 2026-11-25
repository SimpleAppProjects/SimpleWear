@file:Suppress("FunctionName")
package com.thewizrd.simplewear.wearable.tiles.layouts

import android.annotation.SuppressLint
import android.content.Context
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmapOrNull
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.LayoutElementBuilders.CONTENT_SCALE_MODE_CROP
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.expression.ProtoLayoutExperimental
import androidx.wear.protolayout.layout.androidImageResource
import androidx.wear.protolayout.layout.imageResource
import androidx.wear.protolayout.layout.inlineImageResource
import androidx.wear.protolayout.material3.CardDefaults.filledTonalCardColors
import androidx.wear.protolayout.material3.DataCardStyle
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.TitleCardStyle
import androidx.wear.protolayout.material3.Typography.BODY_MEDIUM
import androidx.wear.protolayout.material3.backgroundImage
import androidx.wear.protolayout.material3.icon
import androidx.wear.protolayout.material3.iconEdgeButton
import androidx.wear.protolayout.material3.materialScopeWithResources
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textDataCard
import androidx.wear.protolayout.material3.textEdgeButton
import androidx.wear.protolayout.material3.titleCard
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.modifiers.contentDescription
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
import com.thewizrd.simplewear.wearable.tiles.ID_PHONEDISCONNECTED
import com.thewizrd.simplewear.wearable.tiles.ID_PLAYINGICON
import com.thewizrd.simplewear.wearable.tiles.MediaPlayerTileMessenger.PlayerAction
import com.thewizrd.simplewear.wearable.tiles.MediaPlayerTileState
import com.thewizrd.simplewear.wearable.tiles.NowPlayingTileRenderer
import kotlinx.coroutines.runBlocking
import com.google.android.gms.base.R as gmsBaseRes
import com.thewizrd.shared_resources.R as sharedRes

@SuppressLint("ProtoLayoutPrimaryLayoutResponsive")
@OptIn(ProtoLayoutExperimental::class)
internal fun MaterialScope.NowPlayingTileLayout(
    context: Context,
    state: MediaPlayerTileState
): LayoutElement =
    if (state.connectionStatus != WearConnectionStatus.CONNECTED) {
        when (state.connectionStatus) {
            WearConnectionStatus.APPNOTINSTALLED -> {
                primaryLayout(
                    titleSlot = {
                        text(text = context.getString(R.string.title_nowplaying).layoutString)
                    },
                    mainSlot = {
                        textDataCard(
                            onClick = clickable(
                                action = NowPlayingTileRenderer.getTapAction(context)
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
                        text(text = context.getString(R.string.title_nowplaying).layoutString)
                    },
                    mainSlot = {
                        textDataCard(
                            onClick = clickable(
                                action = NowPlayingTileRenderer.getTapAction(context)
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
                text(text = context.getString(R.string.title_nowplaying).layoutString)
            },
            mainSlot = {
                textDataCard(
                    onClick = clickable(
                        action = NowPlayingTileRenderer.getTapAction(context)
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
        primaryLayout(
            titleSlot = {
                text(text = context.getString(R.string.title_nowplaying).layoutString)
            },
            mainSlot = {
                titleCard(
                    onClick = clickable(NowPlayingTileRenderer.getTapAction(context)),
                    height = expand(),
                    backgroundContent = {
                        backgroundImage(
                            resource = imageResource(
                                inlineImage = inlineImageResource(
                                    widthPx = 300,
                                    heightPx = 300,
                                    compressedBytes = state.artwork ?: byteArrayOf()
                                )
                            ),
                            protoLayoutResourceId = ID_ARTWORK,
                            width = expand(),
                            height = expand(),
                            contentScaleMode = CONTENT_SCALE_MODE_CROP
                        )
                    },
                    title = {
                        text(
                            text = (state.title ?: "").layoutString,
                            color = colorScheme.onSurface
                        )
                    },
                    content = state.artist?.let {
                        {
                            text(
                                text = it.layoutString,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    time = state.appIcon?.let {
                        {
                            val size = context.dpToPx(24f).toInt()

                            icon(
                                resource = imageResource(
                                    inlineImage = inlineImageResource(
                                        compressedBytes = it,
                                        widthPx = size,
                                        heightPx = size
                                    )
                                ),
                                protoLayoutResourceId = ID_APPICON,
                                width = dp(24f),
                                height = dp(24f)
                            )
                        }
                    },
                    style = TitleCardStyle.largeTitleCardStyle()
                )
            },
            bottomSlot = {
                if (state.playbackState == PlaybackState.PLAYING) {
                    iconEdgeButton(
                        onClick = clickable(id = PlayerAction.PAUSE.name),
                        iconContent = {
                            icon(
                                resource = imageResource(
                                    androidImage = androidImageResource(
                                        sharedRes.drawable.equalizer_animated
                                    )
                                ),
                                protoLayoutResourceId = ID_PLAYINGICON
                            )
                        }
                    )
                } else {
                    textEdgeButton(
                        onClick = clickable(id = PlayerAction.PLAY.name),
                        labelContent = {
                            text(context.getString(R.string.action_play).layoutString)
                        }
                    )
                }
            }
        )
    }

@WearPreviewDevices
private fun NowPlayingPausedTilePreview(context: Context): TilePreviewData {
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
    val renderer = NowPlayingTileRenderer(context, debugResourceMode = true)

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
private fun NowPlayingTilePreview(context: Context): TilePreviewData {
    val state = MediaPlayerTileState(
        connectionStatus = WearConnectionStatus.CONNECTED,
        title = "Title",
        artist = "Artist",
        playbackState = PlaybackState.PLAYING,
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
    val renderer = NowPlayingTileRenderer(context, debugResourceMode = true)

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
private fun NowPlayingEmptyTilePreview(context: Context): TilePreviewData {
    val state = MediaPlayerTileState(
        connectionStatus = WearConnectionStatus.DISCONNECTED,
        title = null,
        artist = null,
        playbackState = null,
        audioStreamState = null,
        artwork = null
    )
    val renderer = NowPlayingTileRenderer(context, debugResourceMode = true)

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
private fun NotPlayingTilePreview(context: Context): TilePreviewData {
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
    val renderer = NowPlayingTileRenderer(context, debugResourceMode = true)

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