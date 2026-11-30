package com.kacper.portfele

import com.kacper.portfele.data.sensor.ShakeDetector
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShakeDetectorTest {

    private val strong = 30f
    private val resting = 9.81f

    private fun ShakeDetector.peak(timeMs: Long): Boolean = onSample(strong, 0f, 0f, timeMs)

    private fun ShakeDetector.rest(timeMs: Long): Boolean = onSample(0f, resting, 0f, timeMs)

    @Test
    fun phoneLyingStill_neverShakes() {
        val detector = ShakeDetector()
        for (t in 0L..3_000L step 20L) {
            assertFalse(detector.rest(t))
        }
    }

    @Test
    fun singlePeak_isNotShake() {
        val detector = ShakeDetector()
        assertFalse(detector.peak(0))
        assertFalse(detector.rest(50))
        assertFalse(detector.rest(2_000))
    }

    @Test
    fun twoPeaksInWindow_isShake() {
        val detector = ShakeDetector()
        assertFalse(detector.peak(0))
        assertFalse(detector.rest(100))
        assertTrue(detector.peak(300))
    }

    @Test
    fun holdingStrongValue_countsAsOnePeak() {
        val detector = ShakeDetector()
        for (t in 0L..2_000L step 20L) {
            assertFalse(detector.peak(t))
        }
    }

    @Test
    fun peaksTooFarApart_startNewWindow() {
        val detector = ShakeDetector()
        assertFalse(detector.peak(0))
        detector.rest(100)
        assertFalse(detector.peak(1_500))
        detector.rest(1_600)
        assertTrue(detector.peak(1_800))
    }

    @Test
    fun peaksCloserThanMinGap_countAsOne() {
        val detector = ShakeDetector()
        assertFalse(detector.peak(0))
        detector.rest(20)
        assertFalse(detector.peak(40))
        detector.rest(60)
        assertTrue(detector.peak(200))
    }

    @Test
    fun cooldown_blocksSecondShake() {
        val detector = ShakeDetector()
        detector.peak(0)
        detector.rest(100)
        assertTrue(detector.peak(300))
        detector.rest(400)
        assertFalse(detector.peak(600))
        detector.rest(700)
        assertFalse(detector.peak(900))
        detector.rest(1_000)
        assertFalse(detector.peak(2_000))
        detector.rest(2_100)
        assertTrue(detector.peak(2_300))
    }

    @Test
    fun reset_forgetsFirstPeak() {
        val detector = ShakeDetector()
        detector.peak(0)
        detector.rest(100)
        detector.reset()
        assertFalse(detector.peak(300))
    }
}
