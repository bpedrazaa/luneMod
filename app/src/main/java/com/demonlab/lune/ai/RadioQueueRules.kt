package com.demonlab.lune.ai

import com.demonlab.lune.tools.Song

/**
 * Walks a radio forward from the tail of the queue. The history window is
 * handed to the picker so it can skip recent songs; the picker chooses the
 * next one.
 */
fun buildRadioExtension(
    lastQueued: Song,
    history: List<Song>,
    candidates: List<Song>,
    count: Int,
    historyLimit: Int = 50,
    pick: (Song, List<Song>, List<Song>) -> Song?,
): List<Song> {
    if (count <= 0) return emptyList()
    val generated = ArrayList<Song>(count)
    val retained = ArrayDeque<Song>()
    history.takeLast(historyLimit).forEach { retained.addLast(it) }
    var current = lastQueued
    repeat(count) {
        val next = pick(current, retained.toList(), candidates) ?: return generated
        generated.add(next)
        retained.addLast(current)
        if (retained.size > historyLimit) retained.removeFirst()
        current = next
    }
    return generated
}
