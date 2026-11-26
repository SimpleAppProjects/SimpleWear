package com.thewizrd.shared_resources.media

data class MediaMetaData(
    val title: String? = null,
    val artist: String? = null,
    val positionState: PositionState = PositionState(),
    val ratingState: RatingState? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MediaMetaData) return false

        if (title != other.title) return false
        if (artist != other.artist) return false
        if (positionState != other.positionState) return false
        if (ratingState != other.ratingState) return false

        return true
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + artist.hashCode()
        result = 31 * result + positionState.hashCode()
        result = 31 * result + ratingState.hashCode()
        return result
    }
}