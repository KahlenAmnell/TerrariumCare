package com.example.terrariumcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.terrariumcare.data.preferences.SettingsRepository
import com.example.terrariumcare.data.preferences.ThemeMode
import com.example.terrariumcare.ui.screens.MainContainerScreen
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AddTerrariumViewModel
import com.example.terrariumcare.ui.viewmodel.TerrariumListViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val terrariumListViewModel: TerrariumListViewModel by viewModels()
    private val addTerrariumViewModel: AddTerrariumViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode by settingsRepository.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            TerrariumCareTheme(darkTheme = darkTheme) {
                MainContainerScreen(
                    terrariumListViewModel = terrariumListViewModel,
                    addTerrariumViewModel = addTerrariumViewModel
                )
            }
        }
    }
}