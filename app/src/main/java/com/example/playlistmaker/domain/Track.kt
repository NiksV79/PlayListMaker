package com.example.playlistmaker.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.text.SimpleDateFormat
import java.util.Locale

@Parcelize
data class Track (
    val trackId: String, //ИД аудио трека
    val trackName: String, // Название  аудио трека
    val artistName: String, // Артист
    val trackTimeMillis: Long, // Длительность
    val artworkUrl100: String, // url изображения
    val collectionName: String?, //Альбом
    val primaryGenreName: String?, //Жанр
    val releaseDate:String?, //дата трека
    val country: String?, //Страна
    val previewUrl: String? //URL контента
) : Parcelable {

    val artworkUrl512: String
        get() = artworkUrl100.replaceAfterLast('/',"512x512bb.jpg")
    val year: String?
        get() = releaseDate?.take(4)
}

class SearchResult(val status:SearchResultStatus,val tracks:ArrayList<Track>) {
    enum class SearchResultStatus { OK, NODATA, ERROR }
}

interface TracksController {
    suspend fun search(term:String) : SearchResult
}

interface HistoryController {
    fun history(): ArrayList<Track>
    fun save(tracks: ArrayList<Track>)
    fun clear()
    fun add(track: Track)
}

fun Number.toTrackTime(): String {
    return SimpleDateFormat("mm:ss", Locale.getDefault()).format(this)
}