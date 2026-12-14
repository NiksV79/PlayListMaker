package com.example.playlistmaker.domain

interface SharingInteractor {
    fun shareApp()
    fun mailSupport()
    fun openTerms()
}

data class ShareAppLink(val link: String, val title: String)
data class Mail(val sender:String, val subject: String, val content: String)
