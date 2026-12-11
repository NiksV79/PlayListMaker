package com.example.playlistmaker.domain

import com.example.playlistmaker.App
import com.example.playlistmaker.data.ExternalNavigator
import com.example.playlistmaker.data.Templates

interface SharingInteractor {
    fun shareApp()
    fun mailSupport()
    fun openTerms()
}

data class ShareAppLink(val link: String, val title: String)
data class Mail(val sender:String, val subject: String, val content: String)

class SharingImpl(val app: App) : SharingInteractor {
    val externalNavigator = ExternalNavigator(app)

    override fun shareApp() {
        externalNavigator.share(Templates.ShareAppLink(app))
    }

    override fun mailSupport() {
        externalNavigator.mail(Templates.mailSupport(app))
    }

    override fun openTerms() {
        externalNavigator.openTerms(Templates.termsUrl(app))
    }

}
