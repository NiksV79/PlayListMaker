package com.example.playlistmaker.domain

import com.example.playlistmaker.App
import com.example.playlistmaker.data.ThemeController

interface SettingsInteractor {
    fun isDarkTheme(): Boolean
    fun setTheme(isDarkTheme: Boolean)
    fun applyTheme()
}

class SettingsInteractorImpl(val app: App): SettingsInteractor {
    override fun isDarkTheme(): Boolean {
        return ThemeController(app).isDarkTheme()
    }

    override fun setTheme(isDarkTheme: Boolean) {
        return ThemeController(app).setTheme(isDarkTheme)
    }

    override fun applyTheme() {
        ThemeController(app).applyTheme()
    }
}
