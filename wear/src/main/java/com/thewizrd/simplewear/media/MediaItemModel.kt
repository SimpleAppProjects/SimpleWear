package com.thewizrd.simplewear.media

import com.thewizrd.simplewear.utils.BitmapWrapper

data class MediaItemModel(val id: String) {
    var icon: BitmapWrapper? = null
    var title: String? = null
    var subTitle: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as MediaItemModel

        if (id != other.id) return false
        if (icon != other.icon) return false
        if (title != other.title) return false
        if (subTitle != other.subTitle) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + icon.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + subTitle.hashCode()
        return result
    }
}