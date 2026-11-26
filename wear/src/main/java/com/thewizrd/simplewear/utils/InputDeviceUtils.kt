package com.thewizrd.simplewear.utils

import android.hardware.input.InputManager

fun InputManager.isInputSourceExists(source: Int): Boolean {
    inputDeviceIds.forEach { deviceId ->
        getInputDevice(deviceId)?.apply {
            motionRanges
                .find { it.source == source }
                ?.let {
                    return true
                }
        }
    }

    return false
}