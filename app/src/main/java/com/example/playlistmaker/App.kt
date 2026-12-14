package com.example.playlistmaker

import android.app.Application
import android.content.SharedPreferences
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.data.PrefsKeys

class App : Application() {
    lateinit var prefs: SharedPreferences

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences(PrefsKeys.NAME, MODE_PRIVATE)
        Creator.interactorSettings(this).applyTheme()
    }
}
