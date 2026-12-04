package com.example.terrariumcare.di

import com.example.terrariumcare.data.preferences.SettingsRepository
import com.example.terrariumcare.data.preferences.SharedPreferencesSettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SharedPreferencesSettingsRepository): SettingsRepository
}
