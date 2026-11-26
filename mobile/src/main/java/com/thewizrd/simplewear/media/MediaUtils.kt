@file:Suppress("DEPRECATION")

package com.thewizrd.simplewear.media

import android.os.Build
import android.support.v4.media.session.PlaybackStateCompat
import com.thewizrd.shared_resources.media.PlaybackState
import com.thewizrd.shared_resources.media.PlayerActions

fun PlaybackStateCompat.isPlaybackStateActive(): Boolean {
    return when (state) {
        PlaybackStateCompat.STATE_BUFFERING,
        PlaybackStateCompat.STATE_CONNECTING,
        PlaybackStateCompat.STATE_FAST_FORWARDING,
        PlaybackStateCompat.STATE_PLAYING,
        PlaybackStateCompat.STATE_REWINDING,
        PlaybackStateCompat.STATE_SKIPPING_TO_NEXT,
        PlaybackStateCompat.STATE_SKIPPING_TO_PREVIOUS,
        PlaybackStateCompat.STATE_SKIPPING_TO_QUEUE_ITEM -> {
            true
        }

        else -> false
    }
}

fun android.media.session.PlaybackState.isPlaybackStateActive(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.isActive
    } else {
        when (state) {
            android.media.session.PlaybackState.STATE_FAST_FORWARDING,
            android.media.session.PlaybackState.STATE_REWINDING,
            android.media.session.PlaybackState.STATE_SKIPPING_TO_PREVIOUS,
            android.media.session.PlaybackState.STATE_SKIPPING_TO_NEXT,
            android.media.session.PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM,
            android.media.session.PlaybackState.STATE_BUFFERING,
            android.media.session.PlaybackState.STATE_CONNECTING,
            android.media.session.PlaybackState.STATE_PLAYING -> true

            else -> false
        }
    }
}

fun PlaybackStateCompat.toPlaybackState(): PlaybackState {
    return when (state) {
        PlaybackStateCompat.STATE_NONE -> {
            PlaybackState.NONE
        }

        PlaybackStateCompat.STATE_BUFFERING,
        PlaybackStateCompat.STATE_CONNECTING -> {
            PlaybackState.LOADING
        }

        PlaybackStateCompat.STATE_PLAYING,
        PlaybackStateCompat.STATE_FAST_FORWARDING,
        PlaybackStateCompat.STATE_REWINDING,
        PlaybackStateCompat.STATE_SKIPPING_TO_NEXT,
        PlaybackStateCompat.STATE_SKIPPING_TO_PREVIOUS,
        PlaybackStateCompat.STATE_SKIPPING_TO_QUEUE_ITEM -> {
            PlaybackState.PLAYING
        }

        PlaybackStateCompat.STATE_PAUSED,
        PlaybackStateCompat.STATE_STOPPED -> {
            PlaybackState.PAUSED
        }

        else -> {
            PlaybackState.NONE
        }
    }
}

fun PlaybackStateCompat.getSupportedActions(): List<PlayerActions> {
    val supportedActions = mutableListOf<PlayerActions>()

    if ((actions and PlaybackStateCompat.ACTION_STOP) != 0L) {
        supportedActions.add(PlayerActions.STOP)
    }
    if ((actions and PlaybackStateCompat.ACTION_PAUSE) != 0L) {
        supportedActions.add(PlayerActions.PAUSE)
    }
    if ((actions and PlaybackStateCompat.ACTION_PLAY) != 0L) {
        supportedActions.add(PlayerActions.PLAY)
    }
    if ((actions and PlaybackStateCompat.ACTION_REWIND) != 0L) {
        supportedActions.add(PlayerActions.REWIND)
    }
    if ((actions and PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS) != 0L) {
        supportedActions.add(PlayerActions.SKIP_TO_PREVIOUS)
    }
    if ((actions and PlaybackStateCompat.ACTION_SKIP_TO_NEXT) != 0L) {
        supportedActions.add(PlayerActions.SKIP_TO_NEXT)
    }
    if ((actions and PlaybackStateCompat.ACTION_FAST_FORWARD) != 0L) {
        supportedActions.add(PlayerActions.FAST_FORWARD)
    }
    if ((actions and PlaybackStateCompat.ACTION_SET_RATING) != 0L) {
        supportedActions.add(PlayerActions.SET_RATING)
    }
    if ((actions and PlaybackStateCompat.ACTION_SEEK_TO) != 0L) {
        supportedActions.add(PlayerActions.SEEK_TO)
    }
    if ((actions and PlaybackStateCompat.ACTION_PLAY_PAUSE) != 0L) {
        supportedActions.add(PlayerActions.PLAY_PAUSE)
    }
    if ((actions and PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH) != 0L) {
        supportedActions.add(PlayerActions.PLAY_FROM_SEARCH)
    }
    if ((actions and PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM) != 0L) {
        supportedActions.add(PlayerActions.SKIP_TO_QUEUE_ITEM)
    }
    if ((actions and PlaybackStateCompat.ACTION_SET_REPEAT_MODE) != 0L) {
        supportedActions.add(PlayerActions.SET_REPEAT_MODE)
    }
    if ((actions and PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE) != 0L) {
        supportedActions.add(PlayerActions.SET_SHUFFLE_MODE)
    }

    return supportedActions
}