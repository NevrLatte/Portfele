package com.kacper.portfele

import com.kacper.portfele.data.sensor.isPrivacyActive
import com.kacper.portfele.data.settings.AppSettings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyStateTest {

    @Test
    fun hideAmountsOn_hidesRegardlessOfSensor() {
        assertTrue(isPrivacyActive(AppSettings(hideAmounts = true, proximitySensorEnabled = false), isCovered = false))
    }

    @Test
    fun coveredWithSensorOn_hides() {
        assertTrue(isPrivacyActive(AppSettings(hideAmounts = false, proximitySensorEnabled = true), isCovered = true))
    }

    @Test
    fun coveredWithSensorOff_showsAmounts() {
        assertFalse(isPrivacyActive(AppSettings(hideAmounts = false, proximitySensorEnabled = false), isCovered = true))
    }

    @Test
    fun notCovered_showsAmounts() {
        assertFalse(isPrivacyActive(AppSettings(hideAmounts = false, proximitySensorEnabled = true), isCovered = false))
    }
}
