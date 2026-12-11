package com.example.playlistmaker.data

import android.content.Intent
import com.example.playlistmaker.App
import com.example.playlistmaker.domain.Entities
import com.example.playlistmaker.domain.Navigation
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.ui.PlayerActivity
import com.example.playlistmaker.ui.SearchActivity
import com.example.playlistmaker.ui.MediatekaActivity
import com.example.playlistmaker.ui.SettingsActivity

class Navigator(val app: App) : Navigation {

    override fun search() {
        val intent = Intent(app, SearchActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(intent)
    }

    override fun mediateka() {
        val intent = Intent(app, MediatekaActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(intent)
    }

    override fun settings() {
        val intent = Intent(app, SettingsActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(intent)
    }

    override fun player(track: Track) {
        val intent = Intent(app, PlayerActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.putExtra(Entities.TRACK, track)
        app.startActivity(intent)
    }

}