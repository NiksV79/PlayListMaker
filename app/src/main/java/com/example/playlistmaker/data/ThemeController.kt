package com.example.playlistmaker.data

import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import com.example.playlistmaker.domain.SettingsInteractor

class ThemeController(val prefs: SharedPreferences) : SettingsInteractor {

    override fun isDarkTheme(): Boolean {
        return prefs.getBoolean(PrefsKeys.KEY_DARKTHEME, false)
    }

    override fun setTheme(isDarkTheme: Boolean) {
        prefs.edit {
            putBoolean(PrefsKeys.KEY_DARKTHEME, isDarkTheme)
        }
        applyTheme()
    }

    override fun applyTheme() {
        val isDarkTheme = isDarkTheme()
        val mode = if (isDarkTheme) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        AppCompatDelegate.setDefaultNightMode(mode)
    }
}


