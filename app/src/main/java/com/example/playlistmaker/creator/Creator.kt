package com.example.playlistmaker.creator

import com.example.playlistmaker.App
import com.example.playlistmaker.data.HistoryController
import com.example.playlistmaker.data.Navigator
import com.example.playlistmaker.data.SharingLauncher
import com.example.playlistmaker.data.ThemeController
import com.example.playlistmaker.data.TracksController
import com.example.playlistmaker.domain.HistoryUseCase
import com.example.playlistmaker.domain.Navigation
import com.example.playlistmaker.domain.SettingsInteractor
import com.example.playlistmaker.domain.SharingInteractor
import com.example.playlistmaker.domain.TracksUseCase

object Creator {

    fun tracksUseCase(): TracksUseCase {
        return TracksController()
    }

    fun historyUseCase(app: App): HistoryUseCase {
        return HistoryController(app.prefs)
    }

    fun interactorSharing(app: App) : SharingInteractor {
        return SharingLauncher(app)
    }

    fun interactorSettings(app: App): SettingsInteractor {
        return ThemeController(app)
    }

    fun navigation(app: App): Navigation {
        return Navigator(app)
    }

}