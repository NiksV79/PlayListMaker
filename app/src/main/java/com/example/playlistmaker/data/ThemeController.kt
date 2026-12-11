package com.example.playlistmaker.data

import android.content.Context.MODE_PRIVATE
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import com.example.playlistmaker.App

class ThemeController(val app:App) {
    val prefs = app.prefs

    fun isDarkTheme(): Boolean {
        return prefs.getBoolean(PrefsKeys.KEY_DARKTHEME, false)
    }

    fun setTheme(isDarkTheme: Boolean) {
        prefs.edit {
            putBoolean(PrefsKeys.KEY_DARKTHEME, isDarkTheme)
        }
        applyTheme()
    }

    fun applyTheme() {
        val isDarkTheme = isDarkTheme()
        val mode = if (isDarkTheme) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        AppCompatDelegate.setDefaultNightMode(mode)
    }

}


