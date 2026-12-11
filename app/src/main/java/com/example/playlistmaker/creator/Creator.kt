package com.example.playlistmaker.creator

import com.example.playlistmaker.App
import com.example.playlistmaker.data.HistoryControllerImpl
import com.example.playlistmaker.data.Navigator
import com.example.playlistmaker.data.TracksControllerImpl
import com.example.playlistmaker.domain.HistoryController
import com.example.playlistmaker.domain.Navigation
import com.example.playlistmaker.domain.SettingsInteractor
import com.example.playlistmaker.domain.SettingsInteractorImpl
import com.example.playlistmaker.domain.SharingImpl
import com.example.playlistmaker.domain.SharingInteractor
import com.example.playlistmaker.domain.TracksController

object Creator {

    fun tracksController(): TracksController {
        return TracksControllerImpl()
    }

    fun historyController(app: App): HistoryController {
        return HistoryControllerImpl(app.prefs)
    }

    fun interactorSharing(app: App) : SharingInteractor {
        return SharingImpl(app)
    }

    fun interactorSettings(app: App): SettingsInteractor {
        return SettingsInteractorImpl(app)
    }

    fun navigation(app: App): Navigation {
        return Navigator(app)
    }

}