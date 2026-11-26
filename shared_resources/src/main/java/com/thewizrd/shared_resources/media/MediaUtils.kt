package com.thewizrd.shared_resources.media

object MediaUtils {
    fun supportsRepeatOne(packageName: String?): Boolean {
        return packageName != "com.spotify.music"
    }
}