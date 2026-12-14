package com.example.playlistmaker.domain

interface SettingsInteractor {
    fun isDarkTheme(): Boolean
    fun setTheme(isDarkTheme: Boolean)
    fun applyTheme()
}
