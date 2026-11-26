package com.thewizrd.simplewear.wearable.complications

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.NoDataComplicationData
import androidx.wear.watchface.complications.data.PhotoImageComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.thewizrd.shared_resources.appLib
import com.thewizrd.shared_resources.utils.ImageUtils.toBitmap
import com.thewizrd.shared_resources.utils.Logger
import com.thewizrd.simplewear.datastore.media.appInfoDataStore
import com.thewizrd.simplewear.datastore.media.artworkDataStore
import com.thewizrd.simplewear.datastore.media.mediaDataStore
import com.thewizrd.simplewear.wearable.tiles.MediaPlayerTileMessenger
import com.thewizrd.simplewear.wearable.tiles.MediaPlayerTileState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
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
import kotlin.time.Duration.Companion.seconds
import com.thewizrd.shared_resources.R as sharedRes

class NowPlayingComplicationService : SuspendingComplicationDataSourceService() {
    companion object {
        private const val TAG = "NowPlayingComplicationService"

        fun requestComplicationUpdate(context: Context, complicationInstanceId: Int? = null) {
            updateJob?.cancel()

            updateJob = appLib.appScope.launch {
                delay(1.seconds)
                if (isActive) {
                    Logger.debug(TAG, "requesting complication update")

                    ComplicationDataSourceUpdateRequester.create(
                        context,
                        ComponentName(context, this::class.java)
                    ).run {
                        if (complicationInstanceId != null) {
                            requestUpdate(complicationInstanceId)
                        } else {
                            requestUpdateAll()
                        }
                    }
                }
            }
        }

        private var updateJob: Job? = null
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private lateinit var tileMessenger: MediaPlayerTileMessenger
    private lateinit var tileStateFlow: StateFlow<MediaPlayerTileState?>

    private val supportedComplicationTypes: Set<ComplicationType> =
        setOf(
            //ComplicationType.SHORT_TEXT,
            ComplicationType.LONG_TEXT,
            ComplicationType.SMALL_IMAGE,
            ComplicationType.PHOTO_IMAGE,
        )

    override fun onCreate() {
        super.onCreate()
        Logger.debug(TAG, "creating service...")

        tileMessenger = MediaPlayerTileMessenger(this)

        tileMessenger.register(isNowPlayingTile = true)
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
                scope,
                started = SharingStarted.Eagerly,
                initialValue = null
            )
    }

    override fun onDestroy() {
        Logger.debug(TAG, "destroying service...")
        tileMessenger.unregister()
        super.onDestroy()
        scope.cancel()
    }

    override fun onComplicationActivated(complicationInstanceId: Int, type: ComplicationType) {
        super.onComplicationActivated(complicationInstanceId, type)
        requestComplicationUpdate(applicationContext, complicationInstanceId)
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData {
        if (!supportedComplicationTypes.contains(request.complicationType)) {
            return NoDataComplicationData()
        }

        return scope.async {
            val tileState = latestTileState() ?: return@async NoDataComplicationData()
            val artworkBitmap = tileState.artwork?.toBitmap()
            val icon = if (artworkBitmap != null) {
                Icon.createWithBitmap(artworkBitmap)
            } else {
                Icon.createWithResource(
                    applicationContext,
                    sharedRes.drawable.ic_music_note_white_scaled_down_24dp
                )
            }
            val imageType = if (artworkBitmap != null) {
                SmallImageType.PHOTO
            } else {
                SmallImageType.ICON
            }

            when (request.complicationType) {
                ComplicationType.SHORT_TEXT -> {
                    ShortTextComplicationData.Builder(
                        PlainComplicationText.Builder(tileState.title ?: "-").build(),
                        PlainComplicationText.Builder("${tileState.title} - ${tileState.artist}")
                            .build()
                    ).setSmallImage(
                        SmallImage.Builder(icon, imageType).build()
                    ).setTapAction(
                        getTapIntent()
                    ).build()
                }

                ComplicationType.LONG_TEXT -> {
                    LongTextComplicationData.Builder(
                        PlainComplicationText.Builder(tileState.artist ?: "-").build(),
                        PlainComplicationText.Builder("${tileState.title} - ${tileState.artist}")
                            .build()
                    ).setTitle(
                        PlainComplicationText.Builder(tileState.title ?: "-")
                            .build()
                    ).setSmallImage(
                        SmallImage.Builder(icon, imageType).build()
                    ).setTapAction(
                        getTapIntent()
                    ).build()
                }

                ComplicationType.SMALL_IMAGE -> {
                    SmallImageComplicationData.Builder(
                        SmallImage.Builder(icon, imageType).build(),
                        PlainComplicationText.Builder("${tileState.title} - ${tileState.artist}")
                            .build()
                    ).setTapAction(
                        getTapIntent()
                    ).build()
                }

                ComplicationType.PHOTO_IMAGE -> {
                    PhotoImageComplicationData.Builder(
                        icon,
                        PlainComplicationText.Builder("${tileState.title} - ${tileState.artist}")
                            .build()
                    ).setTapAction(
                        getTapIntent()
                    ).build()
                }

                else -> NoDataComplicationData()
            }
        }.await()
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData {
        if (!supportedComplicationTypes.contains(type)) {
            return NoDataComplicationData()
        }

        val complicationIconResId = sharedRes.drawable.ic_music_note_white_24dp

        return when (type) {
            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    PlainComplicationText.Builder("Title").build(),
                    PlainComplicationText.Builder("Title - Artist")
                        .build()
                ).setSmallImage(
                    SmallImage.Builder(
                        Icon.createWithResource(this, complicationIconResId),
                        SmallImageType.ICON
                    ).build()
                ).setTapAction(
                    getTapIntent()
                ).build()
            }

            ComplicationType.LONG_TEXT -> {
                LongTextComplicationData.Builder(
                    PlainComplicationText.Builder("Artist").build(),
                    PlainComplicationText.Builder("Title - Artist")
                        .build()
                ).setTitle(
                    PlainComplicationText.Builder("Title").build()
                ).setSmallImage(
                    SmallImage.Builder(
                        Icon.createWithResource(this, complicationIconResId),
                        SmallImageType.ICON
                    ).build()
                ).setTapAction(
                    getTapIntent()
                ).build()
            }

            ComplicationType.SMALL_IMAGE -> {
                SmallImageComplicationData.Builder(
                    SmallImage.Builder(
                        Icon.createWithResource(this, complicationIconResId),
                        SmallImageType.ICON
                    ).build(),
                    PlainComplicationText.Builder("Title - Artist")
                        .build()
                ).setTapAction(
                    getTapIntent()
                ).build()
            }

            ComplicationType.PHOTO_IMAGE -> {
                PhotoImageComplicationData.Builder(
                    Icon.createWithResource(this, complicationIconResId),
                    PlainComplicationText.Builder("Title - Artist")
                        .build()
                ).setTapAction(
                    getTapIntent()
                ).build()
            }

            else -> NoDataComplicationData()
        }
    }

    override fun onComplicationDeactivated(complicationInstanceId: Int) {
        super.onComplicationDeactivated(complicationInstanceId)
    }

    private fun getTapIntent(): PendingIntent {
        return with(
            Intent().setComponent(
                ComponentName(
                    this,
                    "com.thewizrd.simplewear.MediaControllerActivity"
                )
            )
        ) {
            PendingIntent.getActivity(
                applicationContext,
                0,
                this,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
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