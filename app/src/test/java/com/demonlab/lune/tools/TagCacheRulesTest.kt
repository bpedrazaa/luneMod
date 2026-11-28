package com.demonlab.lune.tools

import com.demonlab.lune.data.FileTagCache
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TagCacheRulesTest {

    private val pending = PendingTag("/music/a/01.mp3", 1000L, 2000L, "mp3")

    private fun row(
        epoch: Int = MusicProvider.TAG_CACHE_VERSION,
        fileSize: Long = 1000L,
        lastModified: Long = 2000L,
        title: String? = "Track"
    ) = FileTagCache(
        path = pending.path,
        fileSize = fileSize,
        lastModified = lastModified,
        tagTitle = title,
        epoch = epoch
    )

    @Test
    fun testCurrentRowForTheSameFileAnswersTheRead() {
        val rows = mapOf(pending.path to row())
        assertTrue(rows.getValue(pending.path).answers(pending))
        assertTrue(listOf(pending).stillUnread(rows).isEmpty())
    }

    @Test
    fun testFileModifiedAfterItsRowWasWrittenIsReadAgain() {
        val rows = mapOf(pending.path to row(lastModified = 1500L))
        assertEquals(listOf(pending), listOf(pending).stillUnread(rows))
    }

    @Test
    fun testFileReplacedWithTheSameTimestampIsReadAgain() {
        val rows = mapOf(pending.path to row(fileSize = 900L))
        assertEquals(listOf(pending), listOf(pending).stillUnread(rows))
    }

    @Test
    fun testRowFromAnOlderReaderIsReadAgain() {
        val rows = mapOf(pending.path to row(epoch = MusicProvider.TAG_CACHE_VERSION - 1))
        assertEquals(listOf(pending), listOf(pending).stillUnread(rows))
    }

    @Test
    fun testFileWithoutARowIsRead() {
        assertEquals(listOf(pending), listOf(pending).stillUnread(emptyMap()))
    }

    @Test
    fun testBlankReadKeepsTheValuesOfAMatchingRow() {
        val stored = blankTagRow(pending, row(epoch = MusicProvider.TAG_CACHE_VERSION - 1))
        assertEquals("Track", stored.tagTitle)
        assertEquals(MusicProvider.TAG_CACHE_VERSION, stored.epoch)
    }

    @Test
    fun testBlankReadReplacesTheRowOfAChangedFile() {
        val stored = blankTagRow(pending, row(lastModified = 1500L))
        assertNull(stored.tagTitle)
        assertEquals(pending.fileSize, stored.fileSize)
        assertEquals(pending.lastModified, stored.lastModified)
        assertEquals(MusicProvider.TAG_CACHE_VERSION, stored.epoch)
    }

    @Test
    fun testBlankReadStampsAFileWithoutARow() {
        val stored = blankTagRow(pending, null)
        assertEquals(pending.path, stored.path)
        assertEquals(MusicProvider.TAG_CACHE_VERSION, stored.epoch)
    }
}
