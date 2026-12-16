package com.example.playlistmaker.data

import com.example.playlistmaker.App
import com.example.playlistmaker.domain.SharingInteractor

class SharingLauncher(
    val app: App,
    val externalNavigator: ExternalNavigator,
    val templates: Templates) : SharingInteractor {

    override fun shareApp() {
        externalNavigator.share(templates.ShareAppLink())
    }

    override fun mailSupport() {
        externalNavigator.mail(templates.mailSupport())
    }

    override fun openTerms() {
        externalNavigator.openTerms(templates.termsUrl())
    }

}
