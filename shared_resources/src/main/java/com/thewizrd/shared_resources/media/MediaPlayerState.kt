package com.thewizrd.shared_resources.media

data class MediaPlayerState(
    val playbackState: PlaybackState = PlaybackState.NONE,
    val mediaMetaData: MediaMetaData? = null,
    val isLiveOrRadio: Boolean = false,
    val isShuffleEnabled: Boolean? = null,
    val repeatMode: RepeatMode? = null
) {
    val key = "${playbackState}|${mediaMetaData?.title}|${mediaMetaData?.artist}"

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MediaPlayerState) return false

        if (playbackState != other.playbackState) return false
        if (mediaMetaData != other.mediaMetaData) return false
        if (isLiveOrRadio != other.isLiveOrRadio) return false
        if (isShuffleEnabled != other.isShuffleEnabled) return false
        if (repeatMode != other.repeatMode) return false

        return true
    }

    override fun hashCode(): Int {
        var result = playbackState.hashCode()
        result = 31 * result + mediaMetaData.hashCode()
        result = 31 * result + isLiveOrRadio.hashCode()
        result = 31 * result + isShuffleEnabled.hashCode()
        result = 31 * result + repeatMode.hashCode()
        return result
    }
}