package com.kacper.portfele

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kacper.portfele.data.settings.AppSettings
import com.kacper.portfele.data.settings.SharedPreferencesSettingsRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsRepositoryTest {

    private val fileName = "portfele_settings_test"
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        clear()
    }

    @After
    fun tearDown() {
        clear()
    }

    @Test
    fun defaults_areVisibleAmountsAndSensorsOn() {
        val repository = SharedPreferencesSettingsRepository(context, fileName)
        assertEquals(
            AppSettings(hideAmounts = false, proximitySensorEnabled = true, shakeEnabled = true),
            repository.settings.value
        )
    }

    @Test
    fun changes_surviveNewInstance() {
        val repository = SharedPreferencesSettingsRepository(context, fileName)
        repository.setHideAmounts(true)
        repository.setProximitySensorEnabled(false)
        repository.setShakeEnabled(false)
        val restarted = SharedPreferencesSettingsRepository(context, fileName)
        assertEquals(
            AppSettings(hideAmounts = true, proximitySensorEnabled = false, shakeEnabled = false),
            restarted.settings.value
        )
    }

    private fun clear() {
        context.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit().clear().commit()
    }
}
