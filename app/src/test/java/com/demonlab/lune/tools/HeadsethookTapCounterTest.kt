package com.demonlab.lune.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HeadsethookTapCounterTest {

    @Test
    fun singleTapResolvesToPlayPause() {
        val counter = HeadsethookTapCounter()
        assertNull(counter.tap())
        assertEquals(HeadsethookTapAction.PLAY_PAUSE, counter.timeout())
    }

    @Test
    fun twoTapsResolveToNext() {
        val counter = HeadsethookTapCounter()
        assertNull(counter.tap())
        assertNull(counter.tap())
        assertEquals(HeadsethookTapAction.NEXT, counter.timeout())
    }

    @Test
    fun threeTapsResolveImmediatelyToPrevious() {
        val counter = HeadsethookTapCounter()
        assertNull(counter.tap())
        assertNull(counter.tap())
        assertEquals(HeadsethookTapAction.PREVIOUS, counter.tap())
        assertNull(counter.timeout())
    }

    @Test
    fun aFourthTapStartsANewSequence() {
        val counter = HeadsethookTapCounter()
        assertNull(counter.tap())
        assertNull(counter.tap())
        assertEquals(HeadsethookTapAction.PREVIOUS, counter.tap())
        assertNull(counter.tap())
        assertEquals(HeadsethookTapAction.PLAY_PAUSE, counter.timeout())
    }

    @Test
    fun resetClearsPendingTaps() {
        val counter = HeadsethookTapCounter()
        assertNull(counter.tap())
        counter.reset()
        assertNull(counter.timeout())
    }
}
