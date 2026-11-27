@file:OptIn(ExperimentalHorologistApi::class)

package com.thewizrd.simplewear.ui.simplewear

import android.content.Intent
import android.graphics.Bitmap
import android.hardware.input.InputManager
import android.widget.Toast
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbUpOffAlt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOn
import androidx.compose.material.icons.rounded.RepeatOneOn
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.ShuffleOn
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.InputDeviceCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.LocalAmbientModeManager
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ButtonGroup
import androidx.wear.compose.material3.ButtonGroupDefaults
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.CompactButtonDefaults
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.PageIndicatorDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureAction
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureClickIndicator
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureClickIndicatorState
import androidx.wear.compose.material3.onehandedgesture.oneHandedGesture
import androidx.wear.compose.material3.onehandedgesture.rememberOneHandedGestureConfiguration
import androidx.wear.compose.material3.touchTargetAwareSize
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.audio.ui.VolumeUiState
import com.google.android.horologist.audio.ui.VolumeViewModel
import com.google.android.horologist.audio.ui.material3.VolumeLevelIndicator
import com.google.android.horologist.audio.ui.material3.components.actions.SettingsButton
import com.google.android.horologist.audio.ui.material3.components.actions.SettingsButtonDefaults
import com.google.android.horologist.audio.ui.material3.volumeRotaryBehavior
import com.google.android.horologist.compose.layout.ColumnItemType
import com.google.android.horologist.compose.layout.rememberResponsiveColumnPadding
import com.google.android.horologist.images.base.paintable.BitmapPaintable.Companion.asPaintable
import com.google.android.horologist.media.model.PlaybackStateEvent
import com.google.android.horologist.media.model.TimestampProvider
import com.google.android.horologist.media.ui.components.controls.SeekButtonIncrement
import com.google.android.horologist.media.ui.material3.components.ButtonGroupLayout
import com.google.android.horologist.media.ui.material3.components.ButtonGroupLayoutDefaults
import com.google.android.horologist.media.ui.material3.components.ambient.AmbientMediaControlButtons
import com.google.android.horologist.media.ui.material3.components.ambient.AmbientMediaInfoDisplay
import com.google.android.horologist.media.ui.material3.components.ambient.AmbientSeekToNextButton
import com.google.android.horologist.media.ui.material3.components.ambient.AmbientSeekToPreviousButton
import com.google.android.horologist.media.ui.material3.components.animated.AnimatedMediaInfoDisplay
import com.google.android.horologist.media.ui.material3.components.animated.AnimatedPlayPauseButton
import com.google.android.horologist.media.ui.material3.components.animated.AnimatedPlayPauseButtonContent
import com.google.android.horologist.media.ui.material3.components.animated.AnimatedPlayPauseProgressButton
import com.google.android.horologist.media.ui.material3.components.animated.AnimatedSeekToNextButton
import com.google.android.horologist.media.ui.material3.components.animated.AnimatedSeekToPreviousButton
import com.google.android.horologist.media.ui.material3.components.background.ArtworkImageBackground
import com.google.android.horologist.media.ui.material3.components.controls.MediaButtonDefaults
import com.google.android.horologist.media.ui.material3.components.display.TextMediaDisplay
import com.google.android.horologist.media.ui.material3.screens.player.PlayerScreen
import com.google.android.horologist.media.ui.state.LocalTimestampProvider
import com.google.android.horologist.media.ui.state.mapper.TrackPositionUiModelMapper
import com.google.android.horologist.media.ui.state.model.MediaUiModel
import com.google.android.horologist.media.ui.state.model.TrackPositionUiModel
import com.thewizrd.shared_resources.actions.ActionStatus
import com.thewizrd.shared_resources.actions.Actions
import com.thewizrd.shared_resources.actions.AudioStreamState
import com.thewizrd.shared_resources.actions.AudioStreamType
import com.thewizrd.shared_resources.helpers.MediaHelper
import com.thewizrd.shared_resources.helpers.WearConnectionStatus
import com.thewizrd.shared_resources.media.MediaUtils
import com.thewizrd.shared_resources.media.PlaybackState
import com.thewizrd.shared_resources.media.PlayerActions
import com.thewizrd.shared_resources.media.RatingType
import com.thewizrd.shared_resources.media.RepeatMode
import com.thewizrd.shared_resources.utils.JSONParser
import com.thewizrd.shared_resources.utils.getSerializableCompat
import com.thewizrd.simplewear.PhoneSyncActivity
import com.thewizrd.simplewear.R
import com.thewizrd.simplewear.controls.AppItemViewModel
import com.thewizrd.simplewear.media.Media
import com.thewizrd.simplewear.media.MediaItemModel
import com.thewizrd.simplewear.media.MediaPageType
import com.thewizrd.simplewear.media.MediaPlayerUiController
import com.thewizrd.simplewear.media.MediaPlayerUiState
import com.thewizrd.simplewear.media.MediaPlayerViewModel
import com.thewizrd.simplewear.media.MediaVolumeViewModel
import com.thewizrd.simplewear.media.NoopPlayerUiController
import com.thewizrd.simplewear.media.PlayerState
import com.thewizrd.simplewear.media.PlayerUiController
import com.thewizrd.simplewear.media.toPlaybackStateEvent
import com.thewizrd.simplewear.ui.ambient.ambientMode
import com.thewizrd.simplewear.ui.ambient.isAmbient
import com.thewizrd.simplewear.ui.ambient.isInteractive
import com.thewizrd.simplewear.ui.components.ConfirmationOverlay
import com.thewizrd.simplewear.ui.components.HorizontalPagerScreen
import com.thewizrd.simplewear.ui.components.LoadingContent
import com.thewizrd.simplewear.ui.compose.tools.WearPreviewDevices
import com.thewizrd.simplewear.ui.navigation.Screen
import com.thewizrd.simplewear.ui.theme.activityViewModel
import com.thewizrd.simplewear.ui.theme.findActivity
import com.thewizrd.simplewear.ui.utils.DynamicThemePrimaryColorsFromImage
import com.thewizrd.simplewear.ui.utils.MinContrastOfPrimaryVsBackground
import com.thewizrd.simplewear.ui.utils.contrastAgainst
import com.thewizrd.simplewear.ui.utils.rememberDominantColorState
import com.thewizrd.simplewear.ui.utils.rememberFocusRequester
import com.thewizrd.simplewear.utils.isInputSourceExists
import com.thewizrd.simplewear.utils.wrapBitmap
import com.thewizrd.simplewear.viewmodels.ConfirmationData
import com.thewizrd.simplewear.viewmodels.ConfirmationViewModel
import com.thewizrd.simplewear.viewmodels.WearableListenerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import com.google.android.gms.base.R as gmsBaseRes
import com.google.android.horologist.audio.ui.model.R as horologistAudioUiRes
import com.google.android.horologist.media.ui.model.R as horologistMediaUiRes
import com.thewizrd.shared_resources.R as sharedRes

@Composable
fun MediaPlayerUi(
    modifier: Modifier = Modifier,
    navController: NavController,
    app: AppItemViewModel? = null,
    autoLaunch: Boolean = (app == null),
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val lifecycleOwner = LocalLifecycleOwner.current
    val ambientMode = LocalAmbientModeManager.current?.currentAmbientMode

    val mediaPlayerViewModel = activityViewModel<MediaPlayerViewModel>()
    val volumeViewModel = remember(context, mediaPlayerViewModel) {
        MediaVolumeViewModel(
            context,
            mediaPlayerViewModel
        )
    }
    val uiState by mediaPlayerViewModel.uiState.collectAsStateWithLifecycle()
    val mediaPagerState = remember(uiState) { uiState.pagerState }

    val confirmationViewModel = viewModel<ConfirmationViewModel>()
    val confirmationData by confirmationViewModel.confirmationEventsFlow.collectAsStateWithLifecycle()

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { mediaPagerState.pageCount }
    )

    val keyFunc: (Int) -> String = remember(mediaPagerState, ambientMode) {
        pagerKey@{ pageIdx ->
            if (ambientMode.isAmbient)
                return@pagerKey MediaPageType.Player.name + "-Ambient"

            if (pageIdx == 1) {
                if (mediaPagerState.supportsCustomActions) {
                    return@pagerKey MediaPageType.CustomControls.name
                }
                if (mediaPagerState.supportsQueue) {
                    return@pagerKey MediaPageType.Queue.name
                }
                if (mediaPagerState.supportsBrowser) {
                    return@pagerKey MediaPageType.Browser.name
                }
            } else if (pageIdx == 2) {
                if (mediaPagerState.supportsQueue) {
                    return@pagerKey MediaPageType.Queue.name
                }
                if (mediaPagerState.supportsBrowser) {
                    return@pagerKey MediaPageType.Browser.name
                }
            } else if (pageIdx == 3) {
                return@pagerKey MediaPageType.Browser.name
            }

            MediaPageType.Player.name
        }
    }

    PlayerDynamicTheme(
        uiState = uiState
    ) {
        HorizontalPagerScreen(
            modifier = modifier,
            pagerState = pagerState,
            hidePagerIndicator = ambientMode.isAmbient || uiState.isLoading || !uiState.isPlayerAvailable,
            pagerKey = keyFunc,
            pagerIndicatorBackgroundColor = PageIndicatorDefaults.backgroundColor.copy(alpha = 0.5f)
        ) { pageIdx ->
            val key = keyFunc(pageIdx)

            when {
                key.startsWith(MediaPageType.Player.name, ignoreCase = true) -> {
                    MediaPlayerControlsPage(
                        mediaPlayerViewModel = mediaPlayerViewModel,
                        volumeViewModel = volumeViewModel,
                        navController = navController
                    )
                }

                key.startsWith(MediaPageType.CustomControls.name, ignoreCase = true) -> {
                    MediaCustomControlsPage(
                        mediaPlayerViewModel = mediaPlayerViewModel
                    )
                }

                key.startsWith(MediaPageType.Browser.name, ignoreCase = true) -> {
                    MediaBrowserPage(
                        mediaPlayerViewModel = mediaPlayerViewModel
                    )
                }

                key.startsWith(MediaPageType.Queue.name, ignoreCase = true) -> {
                    MediaQueuePage(
                        mediaPlayerViewModel = mediaPlayerViewModel
                    )
                }
            }

            LaunchedEffect(pagerState, pagerState.targetPage, pagerState.currentPage) {
                val targetPageKey = keyFunc(pagerState.targetPage)
                if (mediaPagerState.currentPageKey != targetPageKey) {
                    mediaPlayerViewModel.updateCurrentPage(targetPageKey)
                }
            }
        }
    }

    ConfirmationOverlay(
        confirmationData = confirmationData,
        onTimeout = { confirmationViewModel.clearFlow() },
        showDialog = ambientMode.isInteractive && confirmationData != null
    )

    LaunchedEffect(context) {
        mediaPlayerViewModel.initActivityContext(activity)
    }

    LaunchedEffect(app, autoLaunch) {
        if (autoLaunch) {
            mediaPlayerViewModel.autoLaunch()
            return@LaunchedEffect
        }

        if (app != null) {
            mediaPlayerViewModel.updateMediaPlayerDetails(app)
        }
    }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycleScope.launch {
            mediaPlayerViewModel.eventFlow.collect { event ->
                when (event.eventType) {
                    WearableListenerViewModel.ACTION_UPDATECONNECTIONSTATUS -> {
                        val connectionStatus = WearConnectionStatus.valueOf(
                            event.data.getInt(
                                WearableListenerViewModel.EXTRA_CONNECTIONSTATUS,
                                0
                            )
                        )

                        when (connectionStatus) {
                            WearConnectionStatus.DISCONNECTED -> {
                                // Navigate
                                activity.startActivity(
                                    Intent(
                                        activity,
                                        PhoneSyncActivity::class.java
                                    )
                                )
                                activity.finishAffinity()
                            }

                            WearConnectionStatus.APPNOTINSTALLED -> {
                                // Open store on remote device
                                mediaPlayerViewModel.openPlayStore()

                                // Navigate
                                activity.startActivity(
                                    Intent(
                                        activity,
                                        PhoneSyncActivity::class.java
                                    )
                                )
                                activity.finishAffinity()
                            }

                            else -> {}
                        }
                    }

                    MediaHelper.MediaPlayerConnectPath,
                    MediaHelper.MediaPlayerAutoLaunchPath -> {
                        val actionStatus =
                            event.data.getSerializableCompat(
                                WearableListenerViewModel.EXTRA_STATUS,
                                ActionStatus::class.java
                            )

                        if (actionStatus == ActionStatus.PERMISSION_DENIED) {
                            confirmationViewModel.showOpenOnPhoneForFailure(
                                messageResId = R.string.error_permissiondenied_wear
                            )

                            mediaPlayerViewModel.openAppOnPhone(false)
                        }
                    }

                    MediaHelper.MediaPlayPath -> {
                        val actionStatus =
                            event.data.getSerializableCompat(
                                WearableListenerViewModel.EXTRA_STATUS,
                                ActionStatus::class.java
                            )

                        if (actionStatus == ActionStatus.TIMEOUT) {
                            confirmationViewModel.showFailure(messageResId = R.string.error_playback_failed)
                        }
                    }

                    WearableListenerViewModel.ACTION_SHOWCONFIRMATION -> {
                        val jsonData =
                            event.data.getString(WearableListenerViewModel.EXTRA_ACTIONDATA)

                        JSONParser.deserializer(jsonData, ConfirmationData::class.java)?.let {
                            confirmationViewModel.showConfirmation(it)
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        // Update statuses
        mediaPlayerViewModel.refreshStatus()
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayerViewModel.requestPlayerDisconnect()
        }
    }
}

@Composable
private fun MediaPlayerControlsPage(
    mediaPlayerViewModel: MediaPlayerViewModel,
    volumeViewModel: VolumeViewModel,
    navController: NavController,
    focusRequester: FocusRequester = rememberFocusRequester()
) {
    val context = LocalContext.current
    val ambientMode = LocalAmbientModeManager.current?.currentAmbientMode

    val uiState by mediaPlayerViewModel.uiState.collectAsStateWithLifecycle()
    val mediaState by mediaPlayerViewModel.mediaState.collectAsStateWithLifecycle()
    val playerState by mediaPlayerViewModel.playerState.collectAsStateWithLifecycle()
    val playbackStateEvent by mediaPlayerViewModel.playbackStateEvent.collectAsStateWithLifecycle()

    val playerUiController =
        remember(mediaPlayerViewModel) { MediaPlayerUiController(mediaPlayerViewModel) }
    val volumeUiState by volumeViewModel.volumeUiState.collectAsStateWithLifecycle()

    MediaPlayerControlsPage(
        modifier = Modifier
            .ambientMode()
            .rotaryScrollable(
                focusRequester = focusRequester,
                behavior = volumeRotaryBehavior(
                    volumeUiStateProvider = { volumeUiState },
                    onRotaryVolumeInput = { newVolume -> volumeViewModel.setVolume(newVolume) }
                )
            ),
        uiState = uiState,
        mediaState = mediaState,
        playerState = playerState,
        playbackStateEvent = playbackStateEvent,
        volumeUiState = volumeUiState,
        ambientMode = ambientMode,
        onRefresh = {
            mediaPlayerViewModel.refreshStatus()
        },
        onOpenPlayerList = {
            navController.navigate(
                Screen.MediaPlayerList.route,
                NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(Screen.MediaPlayerList.route, true)
                    .build()
            )
        },
        onOpenVolume = {
            navController.navigate(
                Screen.ValueAction.getRoute(Actions.VOLUME, AudioStreamType.MUSIC)
            )
        },
        onVolumeUp = {
            volumeViewModel.increaseVolume()
        },
        onVolumeDown = {
            volumeViewModel.decreaseVolume()
        },
        playerUiController = playerUiController,
        displayVolumeIndicatorEvents = volumeViewModel.displayIndicatorEvents,
        focusRequester = focusRequester
    )

    LaunchedEffect(context) {
        mediaPlayerViewModel.refreshPlayerState()
    }
}

@Composable
private fun MediaPlayerControlsPage(
    modifier: Modifier = Modifier,
    uiState: MediaPlayerUiState,
    mediaState: Media = uiState.media,
    playerState: PlayerState = uiState.playerState,
    playbackStateEvent: PlaybackStateEvent = uiState.playerState.toPlaybackStateEvent(),
    volumeUiState: VolumeUiState = VolumeUiState(),
    ambientMode: AmbientMode? = AmbientMode.Interactive,
    onRefresh: () -> Unit = {},
    onOpenPlayerList: () -> Unit = {},
    onOpenVolume: () -> Unit = {},
    onVolumeUp: () -> Unit = {},
    onVolumeDown: () -> Unit = {},
    playerUiController: PlayerUiController = NoopPlayerUiController(),
    displayVolumeIndicatorEvents: Flow<Unit> = emptyFlow(),
    focusRequester: FocusRequester = rememberFocusRequester()
) {
    val context = LocalContext.current
    // Progress
    val timestampProvider = remember { TimestampProvider { System.currentTimeMillis() } }
    val rewindCustomAction = uiState.mediaCustomItems.firstOrNull {
        (it.id.contains("SEEK", ignoreCase = true) && it.id.contains(
            "BACK",
            ignoreCase = true
        )) || it.id.contains("REWIND", ignoreCase = true)
    }
    val fastFwdCustomAction = uiState.mediaCustomItems.firstOrNull {
        (it.id.contains("SEEK", ignoreCase = true) && it.id.contains(
            "FORWARD",
            ignoreCase = true
        )) || it.id.contains("FORWARD", ignoreCase = true)
    }
    val skipBackSupported =
        remember(playerState) { playerState.playerActions.contains(PlayerActions.SKIP_TO_PREVIOUS) }
    val skipForwardSupported =
        remember(playerState) { playerState.playerActions.contains(PlayerActions.SKIP_TO_NEXT) }
    val supportsRotary = remember(context) {
        val inputMgr = context.getSystemService<InputManager>()
        inputMgr?.isInputSourceExists(InputDeviceCompat.SOURCE_ROTARY_ENCODER) ?: true
    }
    val heartRatingSupported = remember(playerState) {
        playerState.playerActions.contains(PlayerActions.SET_RATING) && mediaState.ratingState?.ratingType == RatingType.HEART
    }
    val thumbsRatingSupported = remember(playerState) {
        playerState.playerActions.contains(PlayerActions.SET_RATING) && mediaState.ratingState?.ratingType == RatingType.THUMB_UP_DOWN
    }
    val shuffleSupported = remember(playerState) {
        playerState.playerActions.contains(PlayerActions.SET_SHUFFLE_MODE) && playerState.isShuffleEnabled != null
    }
    val repeatSupported = remember(playerState) {
        playerState.playerActions.contains(PlayerActions.SET_REPEAT_MODE) && playerState.repeatMode != null
    }
    val seekSupported = remember(playerState) {
        playerState.playerActions.contains(PlayerActions.SEEK_TO)
    }
    val stopSupported = remember(playerState) {
        playerState.playerActions.contains(PlayerActions.STOP)
    }

    ScreenScaffold(
        modifier = Modifier.fillMaxSize(),
        scrollIndicator = {
            VolumeLevelIndicator(
                volumeUiState = { volumeUiState },
                displayIndicatorEvents = displayVolumeIndicatorEvents
            )
        }
    ) { contentPadding ->
        LoadingContent(
            empty = !uiState.isPlayerAvailable && ambientMode.isInteractive,
            emptyContent = {
                Box(
                    modifier = Modifier
                        .padding(contentPadding)
                        .fillMaxSize()
                        .wrapContentHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            text = stringResource(id = R.string.error_nomusicplayers),
                            textAlign = TextAlign.Center
                        )
                        CompactButton(
                            label = {
                                Text(text = stringResource(id = R.string.action_retry))
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(id = R.string.action_retry)
                                )
                            },
                            onClick = onRefresh
                        )
                    }
                }
            },
            loading = uiState.isLoading && ambientMode.isInteractive
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                PlayerScreen(
                    modifier = modifier,
                    mediaDisplay = {
                        val mediaUiModel = remember(mediaState, uiState.isPlaybackLoading) {
                            if (!mediaState.isEmpty() && !uiState.isPlaybackLoading) {
                                MediaUiModel.Ready(
                                    id = "",
                                    title = mediaState.title ?: "",
                                    subtitle = mediaState.artist ?: ""
                                )
                            } else {
                                MediaUiModel.Loading
                            }
                        }

                        if (ambientMode.isInteractive) {
                            AnimatedMediaInfoDisplay(
                                media = mediaUiModel,
                                loading = uiState.isPlaybackLoading
                            )
                        } else {
                            AmbientMediaInfoDisplay(
                                media = mediaUiModel,
                                loading = uiState.isPlaybackLoading
                            )
                        }
                    },
                    controlButtons = {
                        if (ambientMode.isInteractive) {
                            CompositionLocalProvider(LocalTimestampProvider provides timestampProvider) {
                                AnimatedMediaControlButtonsWithOneHandedGestures(
                                    onPlayButtonClick = playerUiController::play,
                                    onPauseButtonClick = playerUiController::pause,
                                    playPauseButtonEnabled = !uiState.isPlaybackLoading || playerState.playbackState > PlaybackState.LOADING,
                                    playing = playerState.playbackState == PlaybackState.PLAYING,
                                    onSeekToPreviousButtonClick = {
                                        if (rewindCustomAction != null) {
                                            playerUiController.customAction(rewindCustomAction.id)
                                        } else {
                                            playerUiController.skipToPreviousMedia()
                                        }
                                    },
                                    seekToPreviousButtonEnabled = (!uiState.isPlaybackLoading || playerState.playbackState > PlaybackState.LOADING) && !playerState.isLiveOrRadio && (skipBackSupported || rewindCustomAction != null),
                                    seekToPreviousButtonContent = if (rewindCustomAction != null) {
                                        {
                                            rewindCustomAction.icon?.bitmap?.let {
                                                Icon(
                                                    bitmap = it.asImageBitmap(),
                                                    contentDescription = rewindCustomAction.title,
                                                    modifier = Modifier
                                                        .size(IconButtonDefaults.DefaultIconSize)
                                                        .align(Alignment.Center),
                                                )
                                            } ?: run {
                                                Icon(
                                                    imageVector = MediaButtonDefaults.seekBackIcon(
                                                        SeekButtonIncrement.Unknown
                                                    ),
                                                    contentDescription = stringResource(id = horologistMediaUiRes.string.horologist_seek_back_button_content_description),
                                                    modifier = Modifier
                                                        .size(IconButtonDefaults.DefaultIconSize)
                                                        .align(Alignment.Center),
                                                )
                                            }
                                        }
                                    } else {
                                        null
                                    },
                                    onSeekToNextButtonClick = {
                                        if (fastFwdCustomAction != null) {
                                            playerUiController.customAction(fastFwdCustomAction.id)
                                        } else {
                                            playerUiController.skipToNextMedia()
                                        }
                                    },
                                    seekToNextButtonEnabled = (!uiState.isPlaybackLoading || playerState.playbackState > PlaybackState.LOADING) && !playerState.isLiveOrRadio && (skipForwardSupported || fastFwdCustomAction != null),
                                    seekToNextButtonContent = if (fastFwdCustomAction != null) {
                                        {
                                            fastFwdCustomAction.icon?.bitmap?.let {
                                                Icon(
                                                    bitmap = it.asImageBitmap(),
                                                    contentDescription = fastFwdCustomAction.title,
                                                    modifier = Modifier
                                                        .size(IconButtonDefaults.DefaultIconSize)
                                                        .align(Alignment.Center),
                                                )
                                            } ?: run {
                                                Icon(
                                                    imageVector = MediaButtonDefaults.seekForwardIcon(
                                                        SeekButtonIncrement.Unknown
                                                    ),
                                                    contentDescription = stringResource(id = horologistMediaUiRes.string.horologist_seek_forward_button_content_description),
                                                    modifier = Modifier
                                                        .size(IconButtonDefaults.DefaultIconSize)
                                                        .align(Alignment.Center),
                                                )
                                            }
                                        }
                                    } else {
                                        null
                                    },
                                    trackPositionUiModel = TrackPositionUiModelMapper.map(
                                        playbackStateEvent
                                    )
                                )
                            }
                        } else {
                            val leftButtonPadding =
                                ButtonGroupLayoutDefaults.getSideButtonsPadding(isLeftButton = true)
                            val rightButtonPadding =
                                ButtonGroupLayoutDefaults.getSideButtonsPadding(isLeftButton = false)

                            AmbientMediaControlButtons(
                                onPlayButtonClick = playerUiController::play,
                                onPauseButtonClick = playerUiController::pause,
                                playPauseButtonEnabled = !uiState.isPlaybackLoading || playerState.playbackState > PlaybackState.LOADING,
                                playing = playerState.playbackState == PlaybackState.PLAYING,
                                leftButton = {
                                    AmbientSeekToPreviousButton(
                                        onClick = playerUiController::skipToPreviousMedia,
                                        buttonPadding = leftButtonPadding,
                                        enabled = (!uiState.isPlaybackLoading || playerState.playbackState > PlaybackState.LOADING) && !playerState.isLiveOrRadio,
                                    )
                                },
                                rightButton = {
                                    AmbientSeekToNextButton(
                                        onClick = playerUiController::skipToNextMedia,
                                        buttonPadding = rightButtonPadding,
                                        enabled = (!uiState.isPlaybackLoading || playerState.playbackState > PlaybackState.LOADING) && !playerState.isLiveOrRadio,
                                    )
                                }
                            )
                        }
                    },
                    buttons = {
                        SettingsButtonsLayout(
                            modifier = Modifier.fillMaxSize(),
                            isAmbient = ambientMode.isAmbient,
                            leftButton = if (supportsRotary && heartRatingSupported && mediaState.ratingState != null) {
                                SettingsButtonData(
                                    onClick = {
                                        val isFavorited =
                                            mediaState.ratingState.isHeartedOrThumbsUp == true
                                        playerUiController.setRating(
                                            mediaState.ratingState.copy(
                                                isHeartedOrThumbsUp = if (isFavorited) null else true
                                            )
                                        )
                                    },
                                    imageVector = if (mediaState.ratingState.isHeartedOrThumbsUp == true) {
                                        Icons.Rounded.Favorite
                                    } else {
                                        Icons.Rounded.FavoriteBorder
                                    },
                                    contentDescription = if (mediaState.ratingState.isHeartedOrThumbsUp == true) {
                                        stringResource(id = sharedRes.string.label_favorited)
                                    } else {
                                        stringResource(id = sharedRes.string.label_favorite)
                                    }
                                )
                            } else if (supportsRotary && thumbsRatingSupported && mediaState.ratingState != null) {
                                SettingsButtonData(
                                    onClick = {
                                        val isFavorited =
                                            mediaState.ratingState.isHeartedOrThumbsUp == true
                                        playerUiController.setRating(
                                            mediaState.ratingState.copy(
                                                isHeartedOrThumbsUp = if (isFavorited) null else true
                                            )
                                        )
                                    },
                                    imageVector = if (mediaState.ratingState.isHeartedOrThumbsUp == true) {
                                        Icons.Filled.ThumbUp
                                    } else if (mediaState.ratingState.isHeartedOrThumbsUp == false) {
                                        Icons.Filled.ThumbDown
                                    } else {
                                        Icons.Filled.ThumbUpOffAlt
                                    },
                                    contentDescription = if (mediaState.ratingState.isHeartedOrThumbsUp == true) {
                                        stringResource(id = sharedRes.string.label_thumbsup)
                                    } else if (mediaState.ratingState.isHeartedOrThumbsUp == false) {
                                        stringResource(id = sharedRes.string.label_thumbsdown)
                                    } else {
                                        stringResource(id = sharedRes.string.label_thumbs_unrated)
                                    }
                                )
                            } else if (supportsRotary && shuffleSupported) {
                                SettingsButtonData(
                                    onClick = {
                                        val shuffleEnabled = playerState.isShuffleEnabled == true
                                        playerUiController.setShuffleMode(!shuffleEnabled)
                                    },
                                    imageVector = if (playerState.isShuffleEnabled == true) {
                                        Icons.Rounded.ShuffleOn
                                    } else {
                                        Icons.Rounded.Shuffle
                                    },
                                    contentDescription = if (playerState.isShuffleEnabled == true) {
                                        stringResource(horologistMediaUiRes.string.horologist_shuffle_button_on_content_description)
                                    } else {
                                        stringResource(horologistMediaUiRes.string.horologist_shuffle_button_off_content_description)
                                    }
                                )
                            } else if (supportsRotary && repeatSupported && playerState.repeatMode != null) {
                                SettingsButtonData(
                                    onClick = {
                                        val newRepeatMode = when (playerState.repeatMode) {
                                            RepeatMode.NONE -> if (MediaUtils.supportsRepeatOne(
                                                    uiState.mediaPlayerDetails.packageName
                                                )
                                            ) {
                                                RepeatMode.ONE
                                            } else {
                                                RepeatMode.ALL
                                            }

                                            RepeatMode.ONE -> RepeatMode.ALL
                                            RepeatMode.ALL -> RepeatMode.NONE
                                        }
                                        playerUiController.setRepeatMode(newRepeatMode)
                                    },
                                    imageVector = when (playerState.repeatMode) {
                                        RepeatMode.NONE -> Icons.Rounded.Repeat
                                        RepeatMode.ONE -> Icons.Rounded.RepeatOneOn
                                        RepeatMode.ALL -> Icons.Rounded.RepeatOn
                                    },
                                    contentDescription = when (playerState.repeatMode) {
                                        RepeatMode.NONE -> stringResource(id = sharedRes.string.label_repeat)
                                        RepeatMode.ONE -> stringResource(id = sharedRes.string.label_repeatone)
                                        RepeatMode.ALL -> stringResource(id = sharedRes.string.label_repeatall)
                                    }
                                )
                            } else if (supportsRotary && stopSupported) {
                                SettingsButtonData(
                                    onClick = playerUiController::stop,
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = stringResource(id = sharedRes.string.label_stop)
                                )
                            } else if (supportsRotary && seekSupported) {
                                SettingsButtonData(
                                    onClick = {
                                        playerUiController.seekBack(10)
                                    },
                                    imageVector = MediaButtonDefaults.seekBackIcon(
                                        SeekButtonIncrement.Ten
                                    ),
                                    contentDescription = stringResource(
                                        id = horologistMediaUiRes.string.horologist_seek_back_button_seconds_content_description,
                                        10,
                                    )
                                )
                            } else {
                                SettingsButtonData(
                                    onClick = onVolumeDown,
                                    imageVector = ImageVector.vectorResource(id = sharedRes.drawable.ic_baseline_volume_down_24),
                                    contentDescription = stringResource(horologistAudioUiRes.string.horologist_volume_screen_volume_down_content_description)
                                )
                            },
                            brandImage = BrandImageData(
                                bitmap = uiState.mediaPlayerDetails.bitmapIcon?.bitmap,
                                onClick = onOpenPlayerList
                            ),
                            rightButton = if (supportsRotary) {
                                SettingsButtonData(
                                    onClick = onOpenVolume,
                                    imageVector = ImageVector.vectorResource(id = sharedRes.drawable.ic_volume_up_white_24dp),
                                    badgeImageVector = ImageVector.vectorResource(id = sharedRes.drawable.ic_music_note_white_scaled_down_24dp),
                                    contentDescription = stringResource(horologistAudioUiRes.string.horologist_set_volume_content_description)
                                )
                            } else {
                                SettingsButtonData(
                                    onClick = onVolumeUp,
                                    imageVector = ImageVector.vectorResource(id = sharedRes.drawable.ic_volume_up_white_24dp),
                                    contentDescription = stringResource(horologistAudioUiRes.string.horologist_volume_screen_volume_up_content_description)
                                )
                            }
                        )
                    },
                    background = {
                        val artwork = remember(mediaState.artworkBitmap) {
                            mediaState.artworkBitmap?.bitmap?.asPaintable()
                        }

                        ArtworkImageBackground(
                            artwork = if (ambientMode.isInteractive) artwork else null
                        )
                    }
                )

                LaunchedEffect(uiState, uiState.pagerState) {
                    if (uiState.pagerState.currentPageKey.startsWith(
                            MediaPageType.Player.name,
                            ignoreCase = true
                        )
                    ) {
                        delay(500.milliseconds)
                        focusRequester.requestFocus()
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedMediaControlButtonsWithOneHandedGestures(
    modifier: Modifier = Modifier,
    onPlayButtonClick: () -> Unit,
    onPauseButtonClick: () -> Unit,
    playPauseButtonEnabled: Boolean,
    playing: Boolean,
    onSeekToPreviousButtonClick: () -> Unit,
    seekToPreviousButtonEnabled: Boolean,
    seekToPreviousButtonContent: @Composable (BoxScope.() -> Unit)? = null,
    onSeekToNextButtonClick: () -> Unit,
    seekToNextButtonEnabled: Boolean,
    seekToNextButtonContent: @Composable (BoxScope.() -> Unit)? = null,
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
    onSeekToPreviousRepeatableClick: (() -> Unit)? = null,
    onSeekToPreviousRepeatableClickEnd: (() -> Unit)? = null,
    onSeekToNextRepeatableClick: (() -> Unit)? = null,
    onSeekToNextRepeatableClickEnd: (() -> Unit)? = null,
    trackPositionUiModel: TrackPositionUiModel,
    rotateProgressIndicator: Flow<Unit> = flowOf(),
) {
    val interactionSources = remember { Array(3) { MutableInteractionSource() } }
    val buttonPressedStateList = interactionSources.map { it.collectIsPressedAsState() }
    val isAnyButtonPressed = remember {
        derivedStateOf { buttonPressedStateList.any { it.value } }
    }

    val leftButtonPadding = ButtonGroupLayoutDefaults.getSideButtonsPadding(isLeftButton = true)
    val rightButtonPadding = ButtonGroupLayoutDefaults.getSideButtonsPadding(isLeftButton = false)

    val indicatorState = remember { OneHandedGestureClickIndicatorState() }
    val gestureConfig = rememberOneHandedGestureConfiguration(
        action = OneHandedGestureAction.Primary
    )

    val coroutineScope = rememberCoroutineScope()

    ButtonGroupLayout(
        modifier = modifier,
        interactionSources = interactionSources,
        leftButton = {
            AnimatedSeekToPreviousButton(
                modifier = Modifier
                    .animateWidth(it)
                    .fillMaxSize(),
                onClick = onSeekToPreviousButtonClick,
                enabled = seekToPreviousButtonEnabled,
                interactionSource = it,
                buttonPadding = leftButtonPadding,
                onRepeatableClick = onSeekToPreviousRepeatableClick,
                onRepeatableClickEnd = onSeekToPreviousRepeatableClickEnd,
                content = seekToPreviousButtonContent
            )
        },
        middleButton = {
            if (trackPositionUiModel.showProgress) {
                AnimatedPlayPauseProgressButton(
                    onPlayClick = onPlayButtonClick,
                    onPauseClick = onPauseButtonClick,
                    enabled = playPauseButtonEnabled,
                    playing = playing,
                    interactionSource = it,
                    trackPositionUiModel = trackPositionUiModel,
                    modifier = Modifier
                        .minWidth(ButtonGroupLayoutDefaults.middleButtonSize)
                        .animateWidth(it)
                        .fillMaxSize()
                        .oneHandedGesture(
                            gestureConfiguration = gestureConfig,
                            interactionSource = it,
                            onGestureLabel = stringResource(
                                if (playing) {
                                    horologistMediaUiRes.string.horologist_pause_button_content_description
                                } else {
                                    horologistMediaUiRes.string.horologist_play_button_content_description
                                }
                            ),
                            enabledInAmbient = true,
                            onGestureAvailable = {
                                coroutineScope.launch { indicatorState.showIndicator() }
                            },
                            onGesture = {
                                if (playing) {
                                    onPauseButtonClick()
                                } else {
                                    onPlayButtonClick()
                                }
                            }
                        ),
                    colorScheme = colorScheme,
                    rotateProgressIndicator = rotateProgressIndicator,
                    isAnyButtonPressed = isAnyButtonPressed,
                ) {
                    OneHandedGestureClickIndicator(
                        gestureConfiguration = gestureConfig,
                        state = indicatorState
                    ) {
                        AnimatedPlayPauseButtonContent(playing)
                    }
                }
            } else {
                AnimatedPlayPauseButton(
                    onPlayClick = onPlayButtonClick,
                    onPauseClick = onPauseButtonClick,
                    enabled = playPauseButtonEnabled,
                    colorScheme = colorScheme,
                    playing = playing,
                    interactionSource = it,
                    modifier = Modifier
                        .minWidth(ButtonGroupLayoutDefaults.middleButtonSize)
                        .animateWidth(it)
                        .fillMaxSize()
                        .oneHandedGesture(
                            gestureConfiguration = gestureConfig,
                            interactionSource = it,
                            onGestureLabel = stringResource(
                                if (playing) {
                                    horologistMediaUiRes.string.horologist_pause_button_content_description
                                } else {
                                    horologistMediaUiRes.string.horologist_play_button_content_description
                                }
                            ),
                            enabledInAmbient = true,
                            onGestureAvailable = {
                                coroutineScope.launch { indicatorState.showIndicator() }
                            },
                            onGesture = {
                                if (playing) {
                                    onPauseButtonClick()
                                } else {
                                    onPlayButtonClick()
                                }
                            }
                        ),
                ) {
                    OneHandedGestureClickIndicator(
                        gestureConfiguration = gestureConfig,
                        state = indicatorState
                    ) {
                        AnimatedPlayPauseButtonContent(playing)
                    }
                }
            }
        },
        rightButton = {
            AnimatedSeekToNextButton(
                modifier = Modifier
                    .animateWidth(it)
                    .fillMaxSize(),
                onClick = onSeekToNextButtonClick,
                interactionSource = it,
                buttonPadding = rightButtonPadding,
                onRepeatableClick = onSeekToNextRepeatableClick,
                onRepeatableClickEnd = onSeekToNextRepeatableClickEnd,
                enabled = seekToNextButtonEnabled,
                content = seekToNextButtonContent
            )
        },
    )
}

private data class SettingsButtonData(
    val imageVector: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit,
    val badgeImageVector: ImageVector? = null
)

private data class BrandImageData(
    val imageVector: ImageVector? = null,
    val painter: Painter? = null,
    val bitmap: Bitmap? = null,
    val onClick: () -> Unit
)

@Composable
private fun SettingsButtonsLayout(
    modifier: Modifier = Modifier,
    isAmbient: Boolean,
    leftButton: SettingsButtonData,
    brandImage: BrandImageData,
    rightButton: SettingsButtonData
) {
    val isRound = LocalConfiguration.current.isScreenRound

    if (isRound) {
        RoundSettingsButtonsLayout(
            modifier = modifier,
            isAmbient = isAmbient,
            leftButton = leftButton,
            brandImage = brandImage,
            rightButton = rightButton
        )
    } else {
        SimpleSettingsButtonsLayout(
            modifier = modifier,
            isAmbient = isAmbient,
            leftButton = leftButton,
            brandImage = brandImage,
            rightButton = rightButton
        )
    }
}

@Composable
private fun SimpleSettingsButtonsLayout(
    modifier: Modifier = Modifier,
    isAmbient: Boolean,
    leftButton: SettingsButtonData,
    brandImage: BrandImageData,
    rightButton: SettingsButtonData,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.fillMaxWidth(0.11f))
            SettingsButton(
                modifier = Modifier.weight(1f),
                onClick = leftButton.onClick,
                imageVector = leftButton.imageVector,
                contentDescription = leftButton.contentDescription,
                iconSize = CompactButtonDefaults.ExtraSmallIconSize,
                buttonColors = if (!isAmbient) {
                    SettingsButtonDefaults.buttonColors()
                } else {
                    SettingsButtonDefaults.ambientButtonColors()
                },
                border = if (!isAmbient) {
                    null
                } else {
                    SettingsButtonDefaults.ambientButtonBorder(true)
                },
                badgeVector = leftButton.badgeImageVector
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable(onClick = brandImage.onClick),
                contentAlignment = Alignment.Center
            ) {
                BrandImage(brandImage)
            }
            SettingsButton(
                modifier = Modifier.weight(1f),
                onClick = rightButton.onClick,
                imageVector = rightButton.imageVector,
                contentDescription = rightButton.contentDescription,
                iconSize = CompactButtonDefaults.ExtraSmallIconSize,
                buttonColors = if (!isAmbient) {
                    SettingsButtonDefaults.buttonColors()
                } else {
                    SettingsButtonDefaults.ambientButtonColors()
                },
                border = if (!isAmbient) {
                    null
                } else {
                    SettingsButtonDefaults.ambientButtonBorder(true)
                },
                badgeVector = rightButton.badgeImageVector
            )
            Spacer(modifier = Modifier.fillMaxWidth(0.11f))
        }
    }
}

@Composable
private fun RoundSettingsButtonsLayout(
    modifier: Modifier = Modifier,
    isAmbient: Boolean,
    leftButton: SettingsButtonData,
    brandImage: BrandImageData,
    rightButton: SettingsButtonData
) {
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val isLargeWidth = LocalConfiguration.current.screenWidthDp >= 225
    val horizontalSpacerFraction = if (isLargeWidth) 0.11f else 0.145f

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(bottom = (maxHeight * 0.012f)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.fillMaxWidth(horizontalSpacerFraction))
            SettingsButton(
                modifier = Modifier.weight(1f),
                alignment = Alignment.TopCenter,
                onClick = leftButton.onClick,
                imageVector = leftButton.imageVector,
                contentDescription = leftButton.contentDescription,
                iconSize = if (isLargeWidth) {
                    CompactButtonDefaults.ExtraSmallIconSize
                } else {
                    ButtonDefaults.IconSize
                },
                buttonColors = if (isLargeWidth) {
                    if (!isAmbient) {
                        SettingsButtonDefaults.buttonColors()
                    } else {
                        SettingsButtonDefaults.ambientButtonColors()
                    }
                } else {
                    if (!isAmbient) {
                        IconButtonDefaults.iconButtonColors()
                    } else {
                        IconButtonDefaults.outlinedIconButtonColors()
                    }
                },
                border = if (isLargeWidth) {
                    if (!isAmbient) {
                        null
                    } else {
                        SettingsButtonDefaults.ambientButtonBorder(true)
                    }
                } else {
                    null
                },
                badgeVector = leftButton.badgeImageVector
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(
                        bottom = if (isLargeWidth) {
                            (screenHeightDp * 0.03f).dp
                        } else {
                            0.dp
                        }
                    )
                    .clickable(
                        onClick = brandImage.onClick,
                        indication = null,
                        interactionSource = null,
                        role = Role.Button
                    ),
                contentAlignment = Alignment.BottomCenter
            ) {
                BrandImage(brandImage)
            }
            SettingsButton(
                modifier = Modifier.weight(1f),
                alignment = Alignment.TopCenter,
                onClick = rightButton.onClick,
                imageVector = rightButton.imageVector,
                contentDescription = rightButton.contentDescription,
                iconSize = if (isLargeWidth) {
                    CompactButtonDefaults.ExtraSmallIconSize
                } else {
                    CompactButtonDefaults.SmallIconSize
                },
                buttonColors = if (isLargeWidth) {
                    if (!isAmbient) {
                        SettingsButtonDefaults.buttonColors()
                    } else {
                        SettingsButtonDefaults.ambientButtonColors()
                    }
                } else {
                    if (!isAmbient) {
                        IconButtonDefaults.iconButtonColors()
                    } else {
                        IconButtonDefaults.outlinedIconButtonColors()
                    }
                },
                border = if (isLargeWidth) {
                    if (!isAmbient) {
                        null
                    } else {
                        SettingsButtonDefaults.ambientButtonBorder(true)
                    }
                } else {
                    null
                },
                badgeVector = rightButton.badgeImageVector
            )
            Spacer(modifier = Modifier.fillMaxWidth(horizontalSpacerFraction))
        }
    }
}

@Composable
private fun BrandImage(data: BrandImageData) {
    val isLargeWidth = LocalConfiguration.current.screenWidthDp >= 225
    val iconSize = if (isLargeWidth) {
        IconButtonDefaults.LargeIconSize
    } else {
        IconButtonDefaults.DefaultIconSize
    }

    if (data.imageVector != null) {
        Image(
            modifier = Modifier.touchTargetAwareSize(iconSize),
            imageVector = data.imageVector,
            contentDescription = stringResource(R.string.desc_open_player_list)
        )
    } else if (data.painter != null) {
        Image(
            modifier = Modifier.touchTargetAwareSize(iconSize),
            painter = data.painter,
            contentDescription = stringResource(R.string.desc_open_player_list)
        )
    } else if (data.bitmap != null) {
        Image(
            modifier = Modifier.touchTargetAwareSize(iconSize),
            bitmap = data.bitmap.asImageBitmap(),
            contentDescription = stringResource(R.string.desc_open_player_list)
        )
    } else {
        Image(
            modifier = Modifier.touchTargetAwareSize(iconSize),
            painter = painterResource(sharedRes.drawable.ic_play_circle_filled_white_24dp),
            contentDescription = stringResource(R.string.desc_open_player_list)
        )
    }
}

@Composable
private fun MediaCustomControlsPage(
    mediaPlayerViewModel: MediaPlayerViewModel
) {
    val context = LocalContext.current
    val uiState by mediaPlayerViewModel.uiState.collectAsStateWithLifecycle()

    MediaCustomControlsPage(
        uiState = uiState,
        onItemClick = { item ->
            mediaPlayerViewModel.requestCustomMediaActionItem(item.id)
        }
    )

    LaunchedEffect(context) {
        mediaPlayerViewModel.requestUpdateCustomControls()
    }
}

@Composable
private fun MediaCustomControlsPage(
    uiState: MediaPlayerUiState,
    focusRequester: FocusRequester = rememberFocusRequester(),
    onItemClick: (MediaItemModel) -> Unit = {}
) {
    val context = LocalContext.current
    val compositionScope = rememberCoroutineScope()
    val rewindCustomAction = uiState.mediaCustomItems.firstOrNull {
        (it.id.contains("SEEK", ignoreCase = true) && it.id.contains(
            "BACK",
            ignoreCase = true
        )) || it.id.contains("REWIND", ignoreCase = true)
    }
    val fastFwdCustomAction = uiState.mediaCustomItems.firstOrNull {
        (it.id.contains("SEEK", ignoreCase = true) && it.id.contains(
            "FORWARD",
            ignoreCase = true
        )) || it.id.contains("FORWARD", ignoreCase = true)
    }
    val customItemActions = remember(uiState.mediaCustomItems) {
        uiState.mediaCustomItems.filterNot { it.id == rewindCustomAction?.id || it.id == fastFwdCustomAction?.id }
    }

    LoadingContent(
        empty = false,
        emptyContent = {},
        loading = uiState.isLoading
    ) {
        val columnState = rememberTransformingLazyColumnState()
        val contentPadding = rememberResponsiveColumnPadding(
            first = ColumnItemType.ListHeader,
            last = ColumnItemType.Button,
        )
        val transformationSpec = rememberTransformationSpec()

        val buttonGroupItems = remember(customItemActions) {
            if (customItemActions.size > 3) {
                customItemActions.filter { it.id != MediaHelper.ACTIONITEM_PLAY && it.icon != null }
                    .take(3)
            } else {
                emptyList()
            }
        }
        val listItems by remember(customItemActions) {
            derivedStateOf { customItemActions.filterNot { buttonGroupItems.contains(it) } }
        }

        ScreenScaffold(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            scrollState = columnState
        ) { contentPadding ->
            TransformingLazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .focusable()
                    .focusRequester(focusRequester),
                state = columnState,
                contentPadding = contentPadding
            ) {
                item {
                    ListHeader(
                        contentPadding = PaddingValues(
                            start = ListHeaderDefaults.ContentPadding.calculateStartPadding(
                                LocalLayoutDirection.current
                            ),
                            top = 0.dp,
                            end = ListHeaderDefaults.ContentPadding.calculateEndPadding(
                                LocalLayoutDirection.current
                            ),
                            bottom = ListHeaderDefaults.ContentPadding.calculateBottomPadding()
                        )
                    ) {
                        TextMediaDisplay(
                            title = uiState.media.title ?: "",
                            subtitle = uiState.media.artist ?: "",
                            titleIcon = uiState.mediaPlayerDetails.bitmapIcon?.bitmap?.asPaintable()
                        )
                    }
                }

                if (buttonGroupItems.isNotEmpty()) {
                    item {
                        Column {
                            ButtonGroup(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = ButtonGroupDefaults.fullWidthPaddings()
                            ) {
                                buttonGroupItems.forEach {
                                    val interactionSource = remember { MutableInteractionSource() }

                                    FilledIconButton(
                                        modifier = Modifier.animateWidth(interactionSource),
                                        onClick = {
                                            onItemClick(it)
                                        },
                                        interactionSource = interactionSource,
                                        content = {
                                            it.icon?.bitmap?.let { bmp ->
                                                Icon(
                                                    modifier = Modifier.size(ButtonDefaults.IconSize),
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = it.title
                                                )
                                            }
                                        },
                                        onLongClickLabel = it.title,
                                        onLongClick = {
                                            compositionScope.launch {
                                                if (isActive && !it.title.isNullOrEmpty()) {
                                                    Toast.makeText(
                                                        context,
                                                        it.title,
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }

                items(listItems) { item ->
                    FilledTonalButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
                        label = {
                            Text(text = item.title ?: "")
                        },
                        secondaryLabel = item.subTitle?.let {
                            { Text(text = it) }
                        },
                        icon = {
                            item.icon?.bitmap?.let { bmp ->
                                Icon(
                                    modifier = Modifier.size(ButtonDefaults.IconSize),
                                    bitmap = bmp.asImageBitmap(),
                                    tint = Color.White,
                                    contentDescription = item.title
                                )
                            }
                        },
                        onClick = {
                            onItemClick(item)
                        }
                    )
                }
            }

            LaunchedEffect(Unit) {
                columnState.scrollToItem(0)
            }

            LaunchedEffect(uiState, uiState.pagerState) {
                if (uiState.pagerState.currentPageKey.startsWith(
                        MediaPageType.CustomControls.name,
                        ignoreCase = true
                    )
                ) {
                    delay(500.milliseconds)
                    focusRequester.requestFocus()
                }
            }
        }
    }
}

@Composable
private fun MediaBrowserPage(
    mediaPlayerViewModel: MediaPlayerViewModel
) {
    val context = LocalContext.current
    val uiState by mediaPlayerViewModel.uiState.collectAsStateWithLifecycle()

    MediaBrowserPage(
        uiState = uiState,
        onItemClick = { item ->
            mediaPlayerViewModel.requestBrowserActionItem(item.id)
        }
    )

    LaunchedEffect(context) {
        mediaPlayerViewModel.requestUpdateBrowserItems()
    }
}

@Composable
private fun MediaBrowserPage(
    uiState: MediaPlayerUiState,
    focusRequester: FocusRequester = rememberFocusRequester(),
    onItemClick: (MediaItemModel) -> Unit = {}
) {
    val columnState = rememberTransformingLazyColumnState()
    val contentPadding = rememberResponsiveColumnPadding(
        first = ColumnItemType.ListHeader,
        last = ColumnItemType.Button,
    )
    val transformationSpec = rememberTransformationSpec()

    ScreenScaffold(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        scrollState = columnState
    ) { contentPadding ->
        LoadingContent(
            empty = false,
            emptyContent = {},
            loading = uiState.isLoading
        ) {
            TransformingLazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = columnState,
                contentPadding = contentPadding
            ) {
                item {
                    ListHeader(
                        contentPadding = PaddingValues(
                            start = ListHeaderDefaults.ContentPadding.calculateStartPadding(
                                LocalLayoutDirection.current
                            ),
                            top = 0.dp,
                            end = ListHeaderDefaults.ContentPadding.calculateEndPadding(
                                LocalLayoutDirection.current
                            ),
                            bottom = ListHeaderDefaults.ContentPadding.calculateBottomPadding()
                        )
                    ) {
                        TextMediaDisplay(
                            title = uiState.media.title ?: "",
                            subtitle = uiState.media.artist ?: "",
                            titleIcon = uiState.mediaPlayerDetails.bitmapIcon?.bitmap?.asPaintable()
                        )
                    }
                }

                items(uiState.mediaBrowserItems) { item ->
                    FilledTonalButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
                        label = {
                            Text(
                                text = if (item.id == MediaHelper.ACTIONITEM_BACK) {
                                    stringResource(id = R.string.label_back)
                                } else {
                                    item.title ?: ""
                                }
                            )
                        },
                        secondaryLabel = item.takeIf { it.id != MediaHelper.ACTIONITEM_BACK }?.subTitle?.let {
                            { Text(text = it) }
                        },
                        icon = {
                            if (item.id == MediaHelper.ACTIONITEM_BACK) {
                                Icon(
                                    modifier = Modifier.size(ButtonDefaults.IconSize),
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(id = R.string.label_back)
                                )
                            } else {
                                item.icon?.bitmap?.let { bmp ->
                                    Icon(
                                        modifier = Modifier.size(ButtonDefaults.IconSize),
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = item.title
                                    )
                                }
                            }
                        },
                        onClick = {
                            onItemClick(item)
                        }
                    )
                }
            }

            LaunchedEffect(Unit) {
                columnState.scrollToItem(0)
            }

            LaunchedEffect(uiState, uiState.pagerState) {
                if (uiState.pagerState.currentPageKey.startsWith(
                        MediaPageType.Browser.name,
                        ignoreCase = true
                    )
                ) {
                    delay(500.milliseconds)
                    focusRequester.requestFocus()
                }
            }
        }
    }
}

@Composable
private fun MediaQueuePage(
    mediaPlayerViewModel: MediaPlayerViewModel
) {
    val context = LocalContext.current
    val uiState by mediaPlayerViewModel.uiState.collectAsStateWithLifecycle()

    MediaQueuePage(
        uiState = uiState,
        onItemClick = { item ->
            mediaPlayerViewModel.requestQueueActionItem(item.id)
        }
    )

    LaunchedEffect(context) {
        mediaPlayerViewModel.requestUpdateQueueItems()
    }
}

@Composable
private fun MediaQueuePage(
    uiState: MediaPlayerUiState,
    focusRequester: FocusRequester = rememberFocusRequester(),
    onItemClick: (MediaItemModel) -> Unit = {}
) {
    val activeQueueItemIndex = remember(uiState.activeQueueItemId, uiState.mediaQueueItems) {
        (uiState.activeQueueItemId.takeIf { it > -1L }?.let { activeId ->
            uiState.mediaQueueItems.indexOfFirst { it.id.toLong() == activeId }.takeIf { it > 0 }
        } ?: 0) + 1
    }

    val columnState = rememberTransformingLazyColumnState(
        initialAnchorItemIndex = 1
    )
    val contentPadding = rememberResponsiveColumnPadding(
        first = ColumnItemType.ListHeader,
        last = ColumnItemType.Button,
    )
    val transformationSpec = rememberTransformationSpec()

    ScreenScaffold(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        scrollState = columnState
    ) { contentPadding ->
        LoadingContent(
            empty = false,
            emptyContent = {},
            loading = uiState.isLoading
        ) {
            TransformingLazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = columnState,
                contentPadding = contentPadding
            ) {
                item {
                    ListHeader(
                        contentPadding = PaddingValues(
                            start = ListHeaderDefaults.ContentPadding.calculateStartPadding(
                                LocalLayoutDirection.current
                            ),
                            top = 0.dp,
                            end = ListHeaderDefaults.ContentPadding.calculateEndPadding(
                                LocalLayoutDirection.current
                            ),
                            bottom = ListHeaderDefaults.ContentPadding.calculateBottomPadding()
                        )
                    ) {
                        TextMediaDisplay(
                            title = uiState.media.title ?: "",
                            subtitle = uiState.media.artist ?: "",
                            titleIcon = uiState.mediaPlayerDetails.bitmapIcon?.bitmap?.asPaintable()
                        )
                    }
                }

                items(uiState.mediaQueueItems) { item ->
                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
                        label = {
                            Text(text = item.title ?: "")
                        },
                        secondaryLabel = item.subTitle?.let {
                            { Text(text = it) }
                        },
                        icon = item.icon?.bitmap?.let { bmp ->
                            {
                                Image(
                                    modifier = Modifier
                                        .size(ButtonDefaults.IconSize)
                                        .clip(RoundedCornerShape(4.dp)),
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = item.title
                                )
                            }
                        } ?: run {
                            if (item.id.toLong() == uiState.activeQueueItemId) {
                                {
                                    val image =
                                        AnimatedImageVector.animatedVectorResource(sharedRes.drawable.equalizer_animated)
                                    var atEnd by remember { mutableStateOf(false) }

                                    Icon(
                                        modifier = Modifier.size(ButtonDefaults.IconSize),
                                        painter = rememberAnimatedVectorPainter(image, atEnd),
                                        contentDescription = item.title
                                    )

                                    LaunchedEffect(uiState.playerState) {
                                        atEnd =
                                            uiState.playerState.playbackState == PlaybackState.PLAYING
                                    }
                                }
                            } else {
                                null
                            }
                        },
                        onClick = {
                            onItemClick(item)
                        },
                        colors = if (item.id.toLong() == uiState.activeQueueItemId) {
                            ButtonDefaults.filledVariantButtonColors()
                        } else {
                            ButtonDefaults.filledTonalButtonColors()
                        }
                    )
                }
            }

            LaunchedEffect(uiState.activeQueueItemId, uiState.mediaQueueItems) {
                delay(500.milliseconds)

                if (isActive && !columnState.isScrollInProgress) {
                    columnState.animateScrollToItem(activeQueueItemIndex)
                }
            }

            LaunchedEffect(uiState, uiState.pagerState) {
                if (uiState.pagerState.currentPageKey.startsWith(
                        MediaPageType.Queue.name,
                        ignoreCase = true
                    )
                ) {
                    delay(500.milliseconds)
                    focusRequester.requestFocus()
                }
            }
        }
    }
}

/**
 * Theme that updates the colors dynamically depending on the image
 * Source: Jetcaster (https://github.com/android/compose-samples/blob/main/Jetcaster/app/src/main/java/com/example/jetcaster/ui/player/PlayerScreen.kt)
 */
@Composable
private fun PlayerDynamicTheme(
    uiState: MediaPlayerUiState,
    content: @Composable () -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.background
    val dominantColorState = rememberDominantColorState(
        defaultColor = MaterialTheme.colorScheme.background,
        defaultOnColor = MaterialTheme.colorScheme.onBackground
    ) { color ->
        // We want a color which has sufficient contrast against the surface color
        color.contrastAgainst(surfaceColor) >= MinContrastOfPrimaryVsBackground
    }
    DynamicThemePrimaryColorsFromImage(dominantColorState) {
        // Update the dominantColorState with colors coming from the image
        LaunchedEffect(uiState.media.artworkBitmap) {
            val key = uiState.media.key

            if (uiState.media.artworkBitmap != null) {
                dominantColorState.updateColorsFromImage(
                    key,
                    uiState.media.artworkBitmap.bitmap,
                    false
                )
            } else {
                dominantColorState.reset()
            }
        }
        content()
    }
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun PreviewNoMediaPlayer() {
    val uiState = remember {
        MediaPlayerUiState()
    }

    MediaPlayerControlsPage(
        uiState = uiState
    )
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun PreviewMediaControls() {
    val context = LocalContext.current

    val background = remember(context) {
        ContextCompat.getDrawable(
            context,
            gmsBaseRes.drawable.common_google_signin_btn_icon_dark_normal
        )?.toBitmap()
    }

    val uiState = remember {
        MediaPlayerUiState(
            isPlayerAvailable = true,
            playerState = PlayerState(
                playbackState = PlaybackState.PLAYING
            ),
            media = Media(
                title = "Title",
                artist = "Artist",
                artworkBitmap = background?.wrapBitmap()
            ),
            audioStreamState = AudioStreamState(5, 0, 10, AudioStreamType.MUSIC)
        )
    }

    MediaPlayerControlsPage(
        uiState = uiState
    )
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun PreviewMediaControlsInAmbientMode() {
    val context = LocalContext.current

    val background = remember(context) {
        ContextCompat.getDrawable(
            context,
            gmsBaseRes.drawable.common_google_signin_btn_icon_dark_normal
        )?.toBitmap()
    }

    val uiState = remember {
        MediaPlayerUiState(
            isPlayerAvailable = true,
            playerState = PlayerState(
                playbackState = PlaybackState.PLAYING
            ),
            media = Media(
                title = "Title",
                artist = "Artist",
                artworkBitmap = background?.wrapBitmap()
            ),
        )
    }

    MediaPlayerControlsPage(
        uiState = uiState,
        ambientMode = AmbientMode.Ambient(
            isBurnInProtectionRequired = true,
            isLowBitAmbientSupported = true
        )
    )
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun PreviewCustomControls() {
    val context = LocalContext.current

    val uiState = remember {
        MediaPlayerUiState(
            isPlayerAvailable = true,
            playerState = PlayerState(
                playbackState = PlaybackState.PLAYING,
            ),
            media = Media(
                title = "Title",
                artist = "Artist",
                artworkBitmap = ContextCompat.getDrawable(
                    context,
                    gmsBaseRes.drawable.common_google_signin_btn_icon_dark_normal
                )!!.toBitmap().wrapBitmap()
            ),
            mediaPlayerDetails = AppItemViewModel().apply {
                activityName = "Media Player"
                bitmapIcon =
                    ContextCompat.getDrawable(context, sharedRes.mipmap.ic_launcher_round)!!
                        .toBitmap().wrapBitmap()
            },
            mediaCustomItems = List(5) {
                MediaItemModel(it.toString()).apply {
                    title = "Item ${it + 1}"
                    icon =
                        ContextCompat.getDrawable(context, sharedRes.drawable.ic_icon)!!.toBitmap()
                            .wrapBitmap()
                }
            },
            activeQueueItemId = 0
        )
    }

    MediaCustomControlsPage(
        uiState = uiState
    )
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun PreviewMediaQueue() {
    val context = LocalContext.current

    val uiState = remember {
        MediaPlayerUiState(
            isPlayerAvailable = true,
            playerState = PlayerState(
                playbackState = PlaybackState.PLAYING,
            ),
            media = Media(
                title = "Title",
                artist = "Artist",
                artworkBitmap = ContextCompat.getDrawable(
                    context,
                    gmsBaseRes.drawable.common_google_signin_btn_icon_dark_normal
                )!!.toBitmap().wrapBitmap()
            ),
            mediaPlayerDetails = AppItemViewModel().apply {
                activityName = "Media Player"
                bitmapIcon =
                    ContextCompat.getDrawable(context, sharedRes.mipmap.ic_launcher_round)!!
                        .toBitmap().wrapBitmap()
            },
            mediaQueueItems = List(5) {
                MediaItemModel(it.toString()).apply {
                    title = "Item ${it + 1}"
                    icon = ContextCompat.getDrawable(
                        context,
                        gmsBaseRes.drawable.common_google_signin_btn_icon_dark_normal
                    )!!.toBitmap().wrapBitmap()
                }
            },
            activeQueueItemId = 0
        )
    }

    MediaQueuePage(
        uiState = uiState
    )
}