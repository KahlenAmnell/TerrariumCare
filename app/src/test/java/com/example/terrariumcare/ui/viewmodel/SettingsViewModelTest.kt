package com.example.terrariumcare.ui.viewmodel

import com.example.terrariumcare.data.preferences.ThemeMode
import com.example.terrariumcare.testing.FakeSettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsViewModelTest {

    @Test
    fun themeMode_startsWithStoredValue() {
        val viewModel = SettingsViewModel(FakeSettingsRepository(ThemeMode.DARK))

        assertEquals(ThemeMode.DARK, viewModel.themeMode.value)
    }

    @Test
    fun onThemeModeSelected_updatesRepository() {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)

        viewModel.onThemeModeSelected(ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, repository.themeMode.value)
        assertEquals(ThemeMode.LIGHT, viewModel.themeMode.value)
    }
}
