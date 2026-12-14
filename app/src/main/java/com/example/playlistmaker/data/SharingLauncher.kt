package com.example.playlistmaker.data

import com.example.playlistmaker.App
import com.example.playlistmaker.domain.SharingInteractor

class SharingLauncher(val app: App) : SharingInteractor {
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
