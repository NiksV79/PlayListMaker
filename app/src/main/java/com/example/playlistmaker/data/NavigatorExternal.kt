package com.example.playlistmaker.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.playlistmaker.domain.Mail
import com.example.playlistmaker.domain.ShareAppLink

class ExternalNavigator(val app: Context) {

    fun share(link: ShareAppLink) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.putExtra(Intent.EXTRA_TEXT,link.link)
        intent.type = "text/plain"
        val chooser = Intent.createChooser(intent, link.title)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(chooser)
    }

    fun mail(mail: Mail) {
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = Uri.parse("mailto:")
        intent.putExtra(Intent.EXTRA_EMAIL,arrayOf(mail.sender))
        intent.putExtra(Intent.EXTRA_SUBJECT, mail.subject)
        intent.putExtra(Intent.EXTRA_TEXT, mail.content)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(intent)
    }

    fun openTerms(url:String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(intent)
    }

}