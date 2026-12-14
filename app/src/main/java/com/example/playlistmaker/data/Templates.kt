package com.example.playlistmaker.data

import com.example.playlistmaker.App
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Mail
import com.example.playlistmaker.domain.ShareAppLink

object Templates {
    fun ShareAppLink(app: App): ShareAppLink {
        val link = ShareAppLink(
            app.getString(R.string.st_share_app_weblink),
            app.getString(R.string.st_share_app))
        return link
    }

    fun mailSupport(app: App): Mail {
        val mail = Mail(
            app.getString(R.string.st_mail_support_sender),
            app.getString(R.string.st_mail_support_subject),
            app.getString(R.string.st_mail_support_text))
        return mail
    }

    fun termsUrl(app: App): String {
        val url = app.getString(R.string.st_open_terms_weblink)
        return url
    }
}