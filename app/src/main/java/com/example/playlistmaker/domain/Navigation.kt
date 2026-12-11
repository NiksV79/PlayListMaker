package com.example.playlistmaker.domain

interface Navigation {
    fun search()
    fun mediateka()
    fun settings()
    fun player(track: Track)
}
