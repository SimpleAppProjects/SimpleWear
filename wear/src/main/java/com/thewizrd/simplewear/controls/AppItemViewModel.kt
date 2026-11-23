package com.thewizrd.simplewear.controls

import androidx.lifecycle.ViewModel
import com.thewizrd.simplewear.utils.BitmapWrapper
import java.util.Locale

class AppItemViewModel : ViewModel() {
    var bitmapIcon: BitmapWrapper? = null
    var appLabel: String? = null
    var packageName: String? = null
    var activityName: String? = null
    val key: String?
        get() {
            return if (packageName != null && activityName != null) {
                String.format(Locale.ROOT, "%s/%s", packageName, activityName)
            } else {
                null
            }
        }
    var appType: AppType = AppType.APP

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as AppItemViewModel

        if (bitmapIcon != other.bitmapIcon) return false
        if (appLabel != other.appLabel) return false
        if (packageName != other.packageName) return false
        if (activityName != other.activityName) return false
        if (appType != other.appType) return false

        return true
    }

    override fun hashCode(): Int {
        var result = bitmapIcon.hashCode()
        result = 31 * result + appLabel.hashCode()
        result = 31 * result + packageName.hashCode()
        result = 31 * result + activityName.hashCode()
        result = 31 * result + appType.hashCode()
        return result
    }

    enum class AppType {
        APP,
        MUSIC_PLAYER
    }
}