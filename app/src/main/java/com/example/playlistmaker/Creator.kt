package com.example.playlistmaker

import com.example.playlistmaker.data.ITunesTracks
import com.example.playlistmaker.domain.TracksInteractor
import com.example.playlistmaker.domain.TracksInteractorImpl
import com.example.playlistmaker.domain.TracksRepository

object Creator {
    private fun repo(app: App): TracksRepository {
        return ITunesTracks(app.prefs)
    }

    fun interactor(app: App): TracksInteractor {
        return TracksInteractorImpl(repo(app))
    }
}