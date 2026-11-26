package com.thewizrd.shared_resources.media

data class RatingState(
    val ratingType: RatingType = RatingType.NONE,
    val isHeartedOrThumbsUp: Boolean? = null,
    val starOrPercentageRating: Float? = null
)

enum class RatingType(val value: Int) {
    NONE(0),
    HEART(1),
    THUMB_UP_DOWN(2),
    THREE_STARS(3),
    FOUR_STARS(4),
    FIVE_STARS(5),
    PERCENTAGE(6);

    companion object {
        fun valueOf(value: Int): RatingType {
            return RatingType.entries.find { it.value == value } ?: NONE
        }
    }
}