package com.demonlab.lune.tools

enum class HeadsethookTapAction {
    PLAY_PAUSE,
    NEXT,
    PREVIOUS,
}

/**
 * Counts presses of the wired headset hook button. A third press resolves
 * immediately; otherwise the caller resolves the pending count on timeout.
 */
class HeadsethookTapCounter {
    private var taps = 0

    fun tap(): HeadsethookTapAction? {
        taps++
        if (taps >= 3) {
            taps = 0
            return HeadsethookTapAction.PREVIOUS
        }
        return null
    }

    fun timeout(): HeadsethookTapAction? {
        val action = when (taps) {
            1 -> HeadsethookTapAction.PLAY_PAUSE
            2 -> HeadsethookTapAction.NEXT
            else -> null
        }
        taps = 0
        return action
    }

    fun reset() {
        taps = 0
    }
}
