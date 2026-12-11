package com.example.playlistmaker.domain

import com.example.playlistmaker.App
import com.example.playlistmaker.data.Navigator

interface Navigation {
    fun search()
    fun mediateka()
    fun settings()
    fun player(track: Track)
}
