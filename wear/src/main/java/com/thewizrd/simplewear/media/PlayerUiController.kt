package com.thewizrd.simplewear.media

import com.thewizrd.shared_resources.media.RatingState
import com.thewizrd.shared_resources.media.RepeatMode
import kotlin.math.absoluteValue

interface PlayerUiController {
    fun play()
    fun pause()
    fun stop()
    fun skipToPreviousMedia()
    fun skipToNextMedia()
    fun customAction(id: String)
    fun seekBack(seconds: Int)
    fun seekForward(seconds: Int)
    fun setRating(rating: RatingState)
    fun setShuffleMode(enabled: Boolean)
    fun setRepeatMode(mode: RepeatMode)
}

class NoopPlayerUiController : PlayerUiController {
    override fun play() {}
    override fun pause() {}
    override fun stop() {}
    override fun skipToPreviousMedia() {}
    override fun skipToNextMedia() {}
    override fun customAction(id: String) {}
    override fun seekBack(seconds: Int) {}
    override fun seekForward(seconds: Int) {}
    override fun setRating(rating: RatingState) {}
    override fun setShuffleMode(enabled: Boolean) {}
    override fun setRepeatMode(mode: RepeatMode) {}
}

class MediaPlayerUiController(private val mediaPlayerViewModel: MediaPlayerViewModel) :
    PlayerUiController {
    override fun play() = mediaPlayerViewModel.requestPlayPauseAction(play = true)

    override fun pause() = mediaPlayerViewModel.requestPlayPauseAction(play = false)

    override fun stop() = mediaPlayerViewModel.requestStopAction()

    override fun skipToPreviousMedia() = mediaPlayerViewModel.requestSkipToPreviousAction()

    override fun skipToNextMedia() = mediaPlayerViewModel.requestSkipToNextAction()

    override fun customAction(id: String) = mediaPlayerViewModel.requestCustomMediaActionItem(id)

    override fun seekBack(seconds: Int) = mediaPlayerViewModel.requestSeek(-(seconds.absoluteValue))

    override fun seekForward(seconds: Int) = mediaPlayerViewModel.requestSeek(seconds.absoluteValue)

    override fun setRating(rating: RatingState) = mediaPlayerViewModel.requestSetRating(rating)

    override fun setShuffleMode(enabled: Boolean) =
        mediaPlayerViewModel.requestSetShuffleMode(enabled)

    override fun setRepeatMode(mode: RepeatMode) = mediaPlayerViewModel.requestSetRepeatMode(mode)
}