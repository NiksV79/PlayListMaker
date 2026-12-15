package com.example.playlistmaker

import android.app.Application
import android.content.SharedPreferences
import com.example.playlistmaker.di.koinData
import com.example.playlistmaker.di.koinMain
import com.example.playlistmaker.di.koinUi
import com.example.playlistmaker.domain.SettingsInteractor
import org.koin.android.ext.android.getKoin
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {
    lateinit var prefs: SharedPreferences

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            modules(koinData,koinMain,koinUi) }

        getKoin().get<SettingsInteractor>().applyTheme()
    }
}
