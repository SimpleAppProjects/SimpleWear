package com.thewizrd.shared_resources.media

enum class RepeatMode(val value: Int) {
    NONE(0),
    ONE(1),
    ALL(2);

    companion object {
        fun valueOf(value: Int): RepeatMode {
            return RepeatMode.entries.find { it.value == value } ?: NONE
        }
    }
}