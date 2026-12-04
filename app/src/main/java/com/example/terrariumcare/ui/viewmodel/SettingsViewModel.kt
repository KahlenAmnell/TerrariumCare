package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.terrariumcare.data.preferences.SettingsRepository
import com.example.terrariumcare.data.preferences.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode

    fun onThemeModeSelected(mode: ThemeMode) {
        settingsRepository.setThemeMode(mode)
    }
}
