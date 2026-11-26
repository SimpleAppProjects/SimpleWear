package com.thewizrd.shared_resources.media

data class CustomControls(
    val actions: List<ActionItem> = emptyList(),
    val playerActions: List<PlayerActions> = emptyList()
)

enum class PlayerActions(val value: Int) {
    UNKNOWN(-1),
    STOP(0),
    PAUSE(1),
    PLAY(2),
    REWIND(3),
    SKIP_TO_PREVIOUS(4),
    SKIP_TO_NEXT(5),
    FAST_FORWARD(6),
    SET_RATING(7),
    SEEK_TO(8),
    PLAY_PAUSE(9),
    PLAY_FROM_SEARCH(11),
    SKIP_TO_QUEUE_ITEM(12),
    SET_REPEAT_MODE(18),
    SET_SHUFFLE_MODE(21);

    companion object {
        fun valueOf(value: Int): PlayerActions {
            return entries.find { it.value == value } ?: UNKNOWN
        }
    }
}

data class ActionItem(
    val action: String,
    val title: String,
    val icon: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ActionItem) return false

        if (action != other.action) return false
        if (title != other.title) return false
        if (icon != null) {
            if (other.icon == null) return false
            if (!icon.contentEquals(other.icon)) return false
        } else if (other.icon != null) return false

        return true
    }

    override fun hashCode(): Int {
        var result = action.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + (icon?.contentHashCode() ?: 0)
        return result
    }
}
