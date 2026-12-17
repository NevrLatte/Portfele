package com.kacper.portfele.data.sensor

import kotlin.math.sqrt

/**
 * Rozpoznaje potrząśnięcie z odczytów akcelerometru.
 * Potrząśnięcie to 2 szarpnięcia powyżej 2,7 g w ciągu sekundy. Po nim przez 1,5 s kolejne się nie liczy.
 */
class ShakeDetector(
    private val thresholdG: Float = 1.0f,
    private val windowMs: Long = 1_000L,
    private val minPeakGapMs: Long = 100L,
    private val cooldownMs: Long = 1_500L,
    private val requiredPeaks: Int = 2
) {

    private var isAboveThreshold = false
    private var firstPeakAt: Long? = null
    private var lastPeakAt: Long? = null
    private var peakCount = 0
    private var lastShakeAt: Long? = null

    /** Wywoływana dla każdego odczytu akcelerometru. Zwraca true, gdy właśnie wykryto potrząśnięcie. */
    fun onSample(x: Float, y: Float, z: Float, timeMs: Long): Boolean {
        val gForce = sqrt(x * x + y * y + z * z) / GRAVITY
        if (gForce < thresholdG) {
            isAboveThreshold = false
            return false
        }
        if (isAboveThreshold) return false
        isAboveThreshold = true

        val lastShake = lastShakeAt
        if (lastShake != null && timeMs - lastShake < cooldownMs) return false

        val lastPeak = lastPeakAt
        if (lastPeak != null && timeMs - lastPeak < minPeakGapMs) return false

        val firstPeak = firstPeakAt
        if (firstPeak == null || timeMs - firstPeak > windowMs) {
            firstPeakAt = timeMs
            peakCount = 1
        } else {
            peakCount++
        }
        lastPeakAt = timeMs

        if (peakCount >= requiredPeaks) {
            lastShakeAt = timeMs
            firstPeakAt = null
            lastPeakAt = null
            peakCount = 0
            return true
        }
        return false
    }

    fun reset() {
        isAboveThreshold = false
        firstPeakAt = null
        lastPeakAt = null
        peakCount = 0
        lastShakeAt = null
    }

    private companion object {
        const val GRAVITY = 9.80665f
    }
}
