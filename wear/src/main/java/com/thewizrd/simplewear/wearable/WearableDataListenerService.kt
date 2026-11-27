package com.thewizrd.simplewear.wearable

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertisingSetCallback
import android.bluetooth.le.AdvertisingSetParameters
import android.content.Intent
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.LocusIdCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.wear.ongoing.OngoingActivity
import androidx.wear.ongoing.Status
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.CapabilityInfo
import com.google.android.gms.wearable.ChannelClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Node
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.WearableListenerService
import com.thewizrd.shared_resources.actions.Action
import com.thewizrd.shared_resources.actions.Actions
import com.thewizrd.shared_resources.actions.AudioStreamState
import com.thewizrd.shared_resources.actions.BatteryStatus
import com.thewizrd.shared_resources.actions.ToggleAction
import com.thewizrd.shared_resources.appLib
import com.thewizrd.shared_resources.data.AppItemData
import com.thewizrd.shared_resources.data.CallState
import com.thewizrd.shared_resources.helpers.InCallUIHelper
import com.thewizrd.shared_resources.helpers.MediaHelper
import com.thewizrd.shared_resources.helpers.WearableHelper
import com.thewizrd.shared_resources.media.MediaMetaData
import com.thewizrd.shared_resources.media.MediaPlayerState
import com.thewizrd.shared_resources.media.PlaybackState
import com.thewizrd.shared_resources.utils.JSONParser
import com.thewizrd.shared_resources.utils.Logger
import com.thewizrd.shared_resources.utils.bytesToBool
import com.thewizrd.shared_resources.utils.bytesToString
import com.thewizrd.shared_resources.utils.stringToBytes
import com.thewizrd.simplewear.DashboardActivity
import com.thewizrd.simplewear.PhoneSyncActivity
import com.thewizrd.simplewear.R
import com.thewizrd.simplewear.datastore.dashboard.dashboardDataStore
import com.thewizrd.simplewear.datastore.media.appInfoDataStore
import com.thewizrd.simplewear.datastore.media.artworkDataStore
import com.thewizrd.simplewear.datastore.media.mediaDataStore
import com.thewizrd.simplewear.media.MediaPlayerActivity
import com.thewizrd.simplewear.preferences.Settings
import com.thewizrd.simplewear.viewmodels.WearableListenerViewModel
import com.thewizrd.simplewear.wearable.complications.NowPlayingComplicationService
import com.thewizrd.simplewear.wearable.tiles.DashboardTileProviderService
import com.thewizrd.simplewear.wearable.tiles.MediaPlayerTileProviderService
import com.thewizrd.simplewear.wearable.tiles.NowPlayingTileProviderService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.tasks.await
import java.io.File
import kotlin.time.Duration.Companion.seconds
import com.thewizrd.shared_resources.R as sharedRes

class WearableDataListenerService : WearableListenerService() {
    companion object {
        private const val TAG = "WearableDataListenerService"

        private const val MEDIA_NOT_CHANNEL_ID = "SimpleWear.Wear.mediacontrollerservice"
        private const val CALLS_NOT_CHANNEL_ID = "SimpleWear.Wear.callcontrollerservice"

        private const val MEDIA_LOCUS_ID = "media_ctrlr"
        private const val CALLS_LOCUS_ID = "call_ctrlr"
    }

    @Volatile
    private var mPhoneNodeWithApp: Node? = null

    private lateinit var mNotificationManager: NotificationManager
    private var mLegacyTilesEnabled: Boolean = false

    override fun onCreate() {
        super.onCreate()

        mNotificationManager = getSystemService(NotificationManager::class.java)
        mLegacyTilesEnabled = resources.getBoolean(R.bool.enable_unofficial_tiles)
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        when {
            messageEvent.path == WearableHelper.StartActivityPath -> {
                val startIntent = Intent(this, PhoneSyncActivity::class.java)
                this.startActivity(startIntent)
            }

            messageEvent.path == WearableHelper.BtDiscoverPath -> {
                startBTDiscovery()

                appLib.appScope.launch(Dispatchers.Default) {
                    sendMessage(
                        messageEvent.sourceNodeId,
                        messageEvent.path,
                        Build.MODEL.stringToBytes()
                    )
                }
            }

            messageEvent.path == MediaHelper.MediaPlayerStateBridgePath -> {
                val jsonData = messageEvent.data?.bytesToString()
                val metadata = jsonData?.let {
                    JSONParser.deserializer(it, MediaMetaData::class.java)
                }

                if (metadata != null) {
                    createMediaOngoingActivity(metadata)
                } else {
                    dismissMediaOngoingActivity()
                }
            }

            messageEvent.path == InCallUIHelper.CallStateBridgePath -> {
                val enable = messageEvent.data.bytesToBool()
                val callState = messageEvent.data.takeIf { it.size > 1 }?.let {
                    JSONParser.deserializer(
                        it.copyOfRange(1, it.size).bytesToString(),
                        CallState::class.java
                    )
                }

                if (enable) {
                    createCallOngoingActivity(callState)
                } else {
                    dismissCallOngoingActivity()
                }
            }

            messageEvent.path == WearableHelper.AudioStatusPath || messageEvent.path == MediaHelper.MediaVolumeStatusPath -> {
                val status = messageEvent.data?.let {
                    JSONParser.deserializer(
                        it.bytesToString(),
                        AudioStreamState::class.java
                    )
                }

                appLib.appScope.launch {
                    runCatching {
                        Logger.debug(TAG, "saving audio state...")
                        appLib.context.mediaDataStore.updateData { cache ->
                            cache.copy(audioStreamState = status)
                        }
                    }.onFailure {
                        Logger.error(TAG, it)
                    }
                }
            }

            messageEvent.path == MediaHelper.MediaPlayerStatePath -> {
                val playerState = messageEvent.data?.let {
                    JSONParser.deserializer(it.bytesToString(), MediaPlayerState::class.java)
                }

                appLib.appScope.launch {
                    runCatching {
                        Logger.debug(TAG, "saving media state - ${playerState?.key}...")

                        val mediaDataStore = appLib.context.mediaDataStore
                        val currentState = mediaDataStore.data.firstOrNull()

                        mediaDataStore.updateData { cache ->
                            cache.copy(mediaPlayerState = playerState)
                        }

                        if (!mLegacyTilesEnabled && (playerState?.key != currentState?.mediaPlayerState?.key || (playerState?.playbackState == PlaybackState.PLAYING && playerState.mediaMetaData?.positionState != currentState?.mediaPlayerState?.mediaMetaData?.positionState))) {
                            MediaPlayerTileProviderService.requestTileUpdate(appLib.context)
                            NowPlayingTileProviderService.requestTileUpdate(appLib.context)
                            NowPlayingComplicationService.requestComplicationUpdate(appLib.context)
                        }
                    }.onFailure {
                        Logger.error(TAG, it)
                    }
                }
            }

            messageEvent.path == MediaHelper.MediaPlayerArtPath -> {
                val artworkBytes = messageEvent.data

                appLib.appScope.launch {
                    runCatching {
                        Logger.debug(TAG, "saving art - ${artworkBytes.size}bytes...")

                        val artworkCache = appLib.context.artworkDataStore
                        val currentState = artworkCache.data.firstOrNull()

                        artworkCache.updateData { artworkBytes }

                        if (!mLegacyTilesEnabled && !artworkBytes.contentEquals(currentState)) {
                            MediaPlayerTileProviderService.requestTileUpdate(appLib.context)
                            NowPlayingTileProviderService.requestTileUpdate(appLib.context)
                            NowPlayingComplicationService.requestComplicationUpdate(appLib.context)
                        }
                    }.onFailure {
                        Logger.error(TAG, it)
                    }
                }
            }

            messageEvent.path == MediaHelper.MediaPlayerAppInfoPath -> {
                val appInfo = messageEvent.data?.let {
                    JSONParser.deserializer(it.bytesToString(), AppItemData::class.java)
                }

                appLib.appScope.launch {
                    runCatching {
                        Logger.debug(TAG, "saving app info - ${appInfo?.label}...")

                        val appInfoDataStore = appLib.context.appInfoDataStore
                        val currentState = appInfoDataStore.data.firstOrNull()

                        appInfoDataStore.updateData { cache ->
                            cache.copy(
                                label = appInfo?.label,
                                packageName = appInfo?.packageName,
                                activityName = appInfo?.activityName,
                                iconBitmap = appInfo?.iconBitmap
                            )
                        }

                        if (!mLegacyTilesEnabled && appInfo?.key != currentState?.key) {
                            MediaPlayerTileProviderService.requestTileUpdate(appLib.context)
                            NowPlayingTileProviderService.requestTileUpdate(appLib.context)
                            NowPlayingComplicationService.requestComplicationUpdate(appLib.context)
                        }
                    }.onFailure {
                        Logger.error(TAG, it)
                    }
                }
            }

            messageEvent.path.contains(WearableHelper.WifiPath) -> {
                messageEvent.data?.let { data ->
                    val wifiStatus = data[0].toInt()
                    var enabled = false

                    when (wifiStatus) {
                        WifiManager.WIFI_STATE_DISABLING,
                        WifiManager.WIFI_STATE_DISABLED,
                        WifiManager.WIFI_STATE_UNKNOWN -> enabled = false

                        WifiManager.WIFI_STATE_ENABLING,
                        WifiManager.WIFI_STATE_ENABLED -> enabled = true
                    }

                    appLib.appScope.launch {
                        runCatching {
                            Logger.debug(TAG, "wifi state changed - ${enabled}...")

                            val dashboardDataStore = appLib.context.dashboardDataStore
                            val currentState = dashboardDataStore.data.firstOrNull()
                            val currentAction =
                                currentState?.actions?.get(Actions.WIFI) as? ToggleAction

                            dashboardDataStore.updateData { cache ->
                                cache.copy(
                                    actions = cache.actions.toMutableMap().apply {
                                        this[Actions.WIFI] = ToggleAction(Actions.WIFI, enabled)
                                    }
                                )
                            }

                            if (!mLegacyTilesEnabled && currentAction?.isEnabled != enabled) {
                                DashboardTileProviderService.requestTileUpdate(appLib.context)
                            }
                        }
                    }
                }
            }

            messageEvent.path.contains(WearableHelper.BluetoothPath) -> {
                messageEvent.data?.let { data ->
                    val btStatus = data[0].toInt()
                    var enabled = false

                    when (btStatus) {
                        BluetoothAdapter.STATE_OFF,
                        BluetoothAdapter.STATE_TURNING_OFF -> enabled = false

                        BluetoothAdapter.STATE_ON,
                        BluetoothAdapter.STATE_TURNING_ON -> enabled = true
                    }

                    appLib.appScope.launch {
                        runCatching {
                            val dashboardDataStore = appLib.context.dashboardDataStore
                            val currentState = dashboardDataStore.data.firstOrNull()
                            val currentAction =
                                currentState?.actions?.get(Actions.BLUETOOTH) as? ToggleAction

                            Logger.debug(TAG, "bluetooth state changed - ${enabled}...")

                            dashboardDataStore.updateData { cache ->
                                cache.copy(
                                    actions = cache.actions.toMutableMap().apply {
                                        this[Actions.BLUETOOTH] =
                                            ToggleAction(Actions.BLUETOOTH, enabled)
                                    }
                                )
                            }

                            if (!mLegacyTilesEnabled && currentAction?.isEnabled != enabled) {
                                DashboardTileProviderService.requestTileUpdate(appLib.context)
                            }
                        }
                    }
                }
            }

            messageEvent.path == WearableHelper.BatteryPath -> {
                val status = messageEvent.data?.let {
                    JSONParser.deserializer(it.bytesToString(), BatteryStatus::class.java)
                }

                appLib.appScope.launch {
                    runCatching {
                        Logger.debug(
                            TAG,
                            "battery state updated - ${status?.batteryLevel}|${status?.isCharging}..."
                        )

                        val dashboardDataStore = appLib.context.dashboardDataStore
                        val currentState = dashboardDataStore.data.firstOrNull()

                        dashboardDataStore.updateData { cache ->
                            cache.copy(batteryStatus = status)
                        }

                        if (currentState?.batteryStatus != status) {
                            if (!mLegacyTilesEnabled) {
                                DashboardTileProviderService.requestTileUpdate(appLib.context)
                            }
                        }
                    }
                }
            }

            messageEvent.path == WearableHelper.ActionsPath -> {
                val jsonData = messageEvent.data?.bytesToString()
                val action = JSONParser.deserializer(jsonData, Action::class.java)

                when (action?.actionType) {
                    Actions.WIFI,
                    Actions.BLUETOOTH,
                    Actions.TORCH,
                    Actions.DONOTDISTURB,
                    Actions.RINGER,
                    Actions.MOBILEDATA,
                    Actions.LOCATION,
                    Actions.LOCKSCREEN,
                    Actions.PHONE,
                    Actions.HOTSPOT,
                    Actions.NFC,
                    Actions.BATTERYSAVER -> {
                        appLib.appScope.launch {
                            runCatching {
                                val dashboardDataStore = appLib.context.dashboardDataStore
                                val currentState = dashboardDataStore.data.firstOrNull()
                                val currentAction = currentState?.actions?.get(action.actionType)

                                Logger.debug(TAG, "action changed - ${action.actionType}...")

                                dashboardDataStore.updateData { cache ->
                                    cache.copy(
                                        actions = cache.actions.toMutableMap().apply {
                                            this[action.actionType] = action
                                        }
                                    )
                                }

                                if (!mLegacyTilesEnabled && currentAction != action) {
                                    DashboardTileProviderService.requestTileUpdate(appLib.context)
                                }
                            }
                        }
                    }

                    else -> {
                        // ignore unsupported action
                    }
                }
            }
        }
    }

    override fun onChannelOpened(channel: ChannelClient.Channel) {
        Logger.debug(TAG, "onChannelOpened - path: ${channel.path}")

        if (channel.path.startsWith(WearableHelper.DebugLogsPath + "/")) {
            runCatching {
                val fileName = channel.path.removePrefix(WearableHelper.DebugLogsPath + "/")
                val logsDirectory =
                    File(applicationContext.getExternalFilesDir(null).toString() + "/logs")
                val file = File(logsDirectory, fileName)

                if (file.exists()) {
                    val channelClient = Wearable.getChannelClient(applicationContext)
                    channelClient.sendFile(channel, Uri.fromFile(file))
                } else {
                    Wearable.getChannelClient(applicationContext).close(channel)
                }
            }.onFailure {
                Logger.error(TAG, it, "Error transferring file; path - ${channel.path}")

                runCatching {
                    Wearable.getChannelClient(applicationContext).close(channel)
                }
            }
        }
    }

    override fun onRequest(nodeId: String, path: String, request: ByteArray): Task<ByteArray?> {
        if (path == WearableHelper.DebugLogsPath) {
            val tcs = TaskCompletionSource<ByteArray?>()

            appLib.appScope.launch(Dispatchers.Default) {
                try {
                    val logsDirectory =
                        File(applicationContext.getExternalFilesDir(null).toString() + "/logs")
                    val logFiles = logsDirectory.listFiles()

                    if (logFiles != null && logFiles.isNotEmpty()) {
                        logFiles.sortByDescending { it.name }
                        val logs =
                            logFiles.joinToString(separator = ",") { "${it.name}:${it.length()}" }
                        tcs.setResult(logs.stringToBytes())
                    } else {
                        tcs.setResult(null)
                    }
                } catch (e: Exception) {
                    tcs.setException(e)
                }
            }

            return tcs.task
        }

        return Tasks.forResult(null)
    }

    @SuppressLint("MissingPermission")
    private fun startBTDiscovery() {
        val btService = applicationContext.getSystemService(BluetoothManager::class.java)
        val adapter = btService.adapter

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && adapter.isMultipleAdvertisementSupported) {
            val advertiser = adapter.bluetoothLeAdvertiser

            appLib.appScope.launch(Dispatchers.Default) {
                val params = AdvertisingSetParameters.Builder()
                    .setLegacyMode(true)
                    .setConnectable(false)
                    .setInterval(AdvertisingSetParameters.INTERVAL_HIGH)
                    .setTxPowerLevel(AdvertisingSetParameters.TX_POWER_ULTRA_LOW)
                    .setScannable(true)
                    .build()

                val data = AdvertiseData.Builder()
                    .setIncludeDeviceName(true)
                    .addServiceUuid(WearableHelper.getBLEServiceUUID())
                    .build()

                val callback = object : AdvertisingSetCallback() {}

                supervisorScope {
                    runCatching {
                        Logger.writeLine(Log.DEBUG, "${TAG}: starting BLE advertising")

                        val startedAdv = runCatching {
                            if (advertiser != null) {
                                advertiser.startAdvertisingSet(
                                    params,
                                    data,
                                    null,
                                    null,
                                    null,
                                    callback
                                )
                                true
                            } else {
                                false
                            }
                        }.getOrDefault(false)

                        if (startedAdv) {
                            delay(10.seconds)
                            Logger.writeLine(Log.DEBUG, "${TAG}: stopping BLE advertising")
                            advertiser?.stopAdvertisingSet(callback)
                        }
                    }.onFailure {
                        Logger.writeLine(Log.ERROR, it, "Error with BT discovery")
                    }
                }
            }
        } else {
            runCatching {
                this.startActivity(
                    Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE)
                        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        .putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 20)
                )
            }.onFailure {
                Logger.writeLine(Log.ERROR, it, "Error requesting BT discovery")
            }
        }
    }

    protected suspend fun sendMessage(nodeID: String, path: String, data: ByteArray?) {
        try {
            Wearable.getMessageClient(this@WearableDataListenerService)
                .sendMessage(nodeID, path, data).await()
        } catch (e: Exception) {
            Logger.writeLine(Log.ERROR, e)
        }
    }

    protected suspend fun sendRequest(nodeID: String, path: String, data: ByteArray?): ByteArray {
        try {
            return Wearable.getMessageClient(this@WearableDataListenerService)
                .sendRequest(nodeID, path, data).await()
        } catch (e: Exception) {
            Logger.writeLine(Log.ERROR, e)
        }

        return byteArrayOf()
    }

    override fun onDataChanged(dataEventBuffer: DataEventBuffer) {
        super.onDataChanged(dataEventBuffer)

        for (event in dataEventBuffer) {
            if (event.type == DataEvent.TYPE_CHANGED) {
                val item = event.dataItem
                if (item.uri.path == WearableHelper.AppsIconSettingsPath) {
                    runCatching {
                        val dataMap = DataMapItem.fromDataItem(item).dataMap
                        if (dataMap.containsKey(WearableHelper.KEY_ICON)) {
                            val loadIcons = dataMap.getBoolean(WearableHelper.KEY_ICON)
                            Settings.setLoadAppIcons(loadIcons)
                        }
                    }
                } else if (item.uri.path == WearableHelper.DebugLoggingPath) {
                    runCatching {
                        val dataMap = DataMapItem.fromDataItem(item).dataMap
                        if (dataMap.containsKey(WearableHelper.KEY_DEBUG_MODE_ENABLED)) {
                            val debugModeEnabled =
                                dataMap.getBoolean(WearableHelper.KEY_DEBUG_MODE_ENABLED)
                            Logger.enableDebugLogger(applicationContext, debugModeEnabled)
                        }
                    }
                }
            }
        }
    }

    private fun createCallOngoingActivity(callState: CallState? = null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            initCallControllerNotifChannel()
        }

        val notifTitle: String = callState?.callerName?.takeIf { it.isNotEmpty() }
            ?: getString(sharedRes.string.message_callactive)

        val notifBuilder = NotificationCompat.Builder(this, CALLS_NOT_CHANNEL_ID)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(notifTitle)
            )
            .setContentTitle(notifTitle)
            .setSmallIcon(sharedRes.drawable.ic_icon)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSound(null)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(
                sharedRes.drawable.ic_phone_24dp,
                getString(R.string.action_launchcontroller),
                getCallControllerIntent()
            )
            .setLocusId(LocusIdCompat(CALLS_LOCUS_ID))
            .apply {
                callState?.callStartTime?.takeIf { it > 0 }?.let { callStartTime ->
                    this.setUsesChronometer(true)
                        .setWhen(callStartTime)
                        .setShowWhen(false)
                }
            }

        val ongoingActivityStatus = Status.Builder()
            .addTemplate(notifTitle)
            .build()

        val ongoingActivity = OngoingActivity.Builder(applicationContext, 1000, notifBuilder)
            .setStaticIcon(sharedRes.drawable.ic_phone_24dp)
            .setTouchIntent(getCallControllerIntent())
            .setStatus(ongoingActivityStatus)
            .setLocusId(LocusIdCompat(CALLS_LOCUS_ID))
            .build()

        ongoingActivity.apply(applicationContext)

        createCallControllerShortcut()
        mNotificationManager.notify(1000, notifBuilder.build())
    }

    private fun createMediaOngoingActivity(mediaMetaData: MediaMetaData) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            initMediaControllerNotifChannel()
        }

        val songTitle = mediaMetaData.title
        val notifTitle = getString(R.string.title_nowplaying)

        val notifBuilder = NotificationCompat.Builder(this, MEDIA_NOT_CHANNEL_ID)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(songTitle)
                    .setBigContentTitle(notifTitle)
            )
            .setContentTitle(notifTitle)
            .setContentText(songTitle)
            .setSmallIcon(sharedRes.drawable.ic_icon)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSound(null)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(
                sharedRes.drawable.ic_music_note_white_24dp,
                getString(R.string.action_launchcontroller),
                getMediaControllerIntent()
            )
            .setLocusId(LocusIdCompat(MEDIA_LOCUS_ID))

        /*
        val ongoingActivityStatus = Status.Builder()
            .addTemplate(songTitle)
            .build()
         */

        val ongoingActivity = OngoingActivity.Builder(applicationContext, 1001, notifBuilder)
            .setStaticIcon(sharedRes.drawable.ic_music_note_white_24dp)
            .setAnimatedIcon(sharedRes.drawable.music_note_bounce_animated)
            .setTouchIntent(getMediaControllerIntent())
            //.setStatus(ongoingActivityStatus) // Uses content text from notif
            .setTitle(notifTitle)
            .setLocusId(LocusIdCompat(MEDIA_LOCUS_ID))
            .build()

        ongoingActivity.apply(applicationContext)

        createMediaControllerShortcut()
        mNotificationManager.notify(1001, notifBuilder.build())
    }

    private fun dismissCallOngoingActivity() {
        NotificationManagerCompat.from(this)
            .cancel(1000)
        removeCallControllerShortcut()
    }

    private fun dismissMediaOngoingActivity() {
        NotificationManagerCompat.from(this)
            .cancel(1001)
        removeMediaControllerShortcut()
    }

    private fun getCallControllerIntent(): PendingIntent {
        return PendingIntent.getActivity(
            this, 1000,
            Intent(this, DashboardActivity::class.java).apply {
                putExtra(WearableListenerViewModel.EXTRA_ACTION, Actions.PHONE.value)
            },
            PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun getMediaControllerIntent(): PendingIntent {
        return PendingIntent.getActivity(
            this, 1001,
            MediaPlayerActivity.buildAutoLaunchIntent(this),
            PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createMediaControllerShortcut() {
        val shortcut = ShortcutInfoCompat.Builder(this, MEDIA_LOCUS_ID)
            .setShortLabel(getString(R.string.title_nowplaying))
            .setIcon(
                IconCompat.createWithResource(
                    this,
                    sharedRes.drawable.ic_play_circle_simpleblue
                )
            )
            .setIntent(
                MediaPlayerActivity.buildAutoLaunchIntent(this).setAction(Intent.ACTION_VIEW)
            )
            .setLocusId(LocusIdCompat(MEDIA_LOCUS_ID))
            .build()

        ShortcutManagerCompat.pushDynamicShortcut(this, shortcut)
    }

    private fun removeMediaControllerShortcut() {
        ShortcutManagerCompat.removeDynamicShortcuts(this, listOf(MEDIA_LOCUS_ID))
    }

    private fun createCallControllerShortcut() {
        val shortcut = ShortcutInfoCompat.Builder(this, CALLS_LOCUS_ID)
            .setShortLabel(getString(sharedRes.string.title_callcontroller))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_phone_simpleblue))
            .setIntent(
                Intent(this, DashboardActivity::class.java)
                    .setAction(Intent.ACTION_VIEW).apply {
                        putExtra(WearableListenerViewModel.EXTRA_ACTION, Actions.PHONE.value)
                    }
            )
            .setLocusId(LocusIdCompat(CALLS_LOCUS_ID))
            .build()

        ShortcutManagerCompat.pushDynamicShortcut(this, shortcut)
    }

    private fun removeCallControllerShortcut() {
        ShortcutManagerCompat.removeDynamicShortcuts(this, listOf(CALLS_LOCUS_ID))
    }

    override fun onCapabilityChanged(capabilityInfo: CapabilityInfo) {
        mPhoneNodeWithApp = pickBestNodeId(capabilityInfo.nodes)
        if (mPhoneNodeWithApp == null) {
            // Disconnect or dismiss any ongoing activity
            dismissMediaOngoingActivity()
            dismissCallOngoingActivity()
        } else {
            if (DashboardTileProviderService.isInFocus) {
                DashboardTileProviderService.requestTileUpdate(this)
            }
            if (MediaPlayerTileProviderService.isInFocus) {
                MediaPlayerTileProviderService.requestTileUpdate(this)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initCallControllerNotifChannel() {
        var channel = mNotificationManager.getNotificationChannel(CALLS_NOT_CHANNEL_ID)
        val notChannelName = getString(sharedRes.string.title_callcontroller)
        if (channel == null) {
            channel = NotificationChannel(
                CALLS_NOT_CHANNEL_ID, notChannelName, NotificationManager.IMPORTANCE_DEFAULT
            )
        }

        // Configure channel
        channel.name = notChannelName
        mNotificationManager.createNotificationChannel(channel)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initMediaControllerNotifChannel() {
        var channel = mNotificationManager.getNotificationChannel(MEDIA_NOT_CHANNEL_ID)
        val notChannelName = getString(sharedRes.string.title_media_controller)
        if (channel == null) {
            channel = NotificationChannel(
                MEDIA_NOT_CHANNEL_ID, notChannelName, NotificationManager.IMPORTANCE_DEFAULT
            )
        }

        // Configure channel
        channel.name = notChannelName
        mNotificationManager.createNotificationChannel(channel)
    }

    /*
     * There should only ever be one phone in a node set (much less w/ the correct capability), so
     * I am just grabbing the first one (which should be the only one).
    */
    private fun pickBestNodeId(nodes: Collection<Node>): Node? {
        var bestNode: Node? = null

        // Find a nearby node/phone or pick one arbitrarily. Realistically, there is only one phone.
        for (node in nodes) {
            if (node.isNearby) {
                return node
            }
            bestNode = node
        }
        return bestNode
    }
}