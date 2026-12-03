package com.example.playlistmaker.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.Executors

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

    companion object {
        const val MAX_TRACKS_IN_HISTORY = 10
    }

    val artworkUrl512: String
        get() = artworkUrl100.replaceAfterLast('/',"512x512bb.jpg")
    val year: String?
        get() = releaseDate?.take(4)
}

class SearchResult(val status:SearchResultStatus,val tracks:List<Track>) {
    enum class SearchResultStatus { OK, NODATA, ERROR }
}

interface TracksRepository {
    fun search(term:String) : SearchResult
    fun history():ArrayList<Track>
    fun historySave(tracks:ArrayList<Track>)
}

interface TracksInteractor {
    fun search(term:String, consumer: TracksConsumer)
    fun history():ArrayList<Track>
    fun historySave(tracks: ArrayList<Track>)
    fun historyAdd(track:Track, tracks: ArrayList<Track>)

    interface TracksConsumer {
        fun consume(searchResult: SearchResult)
    }
}

class TracksInteractorImpl(val repo:TracksRepository) : TracksInteractor {
    private val executor = Executors.newCachedThreadPool()
    override fun search(
        term: String,
        consumer: TracksInteractor.TracksConsumer
    )
    {
        executor.execute {
            var searchResult: SearchResult
            try {
                searchResult = repo.search(term)

            } catch (e: Exception) {
                searchResult = SearchResult(SearchResult.SearchResultStatus.ERROR,arrayListOf())
            }
            consumer.consume(searchResult)
        }
    }

    override fun history(): ArrayList<Track> {
        return repo.history()
    }

    override fun historySave(tracks:ArrayList<Track>) {
        return repo.historySave(tracks)
    }

    override fun historyAdd(track:Track, tracks: ArrayList<Track>) {
        val index = tracks.indexOf(track)
        if (index != -1) {
            tracks.removeAt(index)
        }
        tracks.add(0, track)
        while (tracks.size > Track.MAX_TRACKS_IN_HISTORY) {
            tracks.removeAt(tracks.size - 1)
        }
        repo.historySave(tracks)
    }
}


fun Long.toTrackTime(): String {
    return SimpleDateFormat("mm:ss", Locale.getDefault()).format(this)
}

fun Int.toTrackTime(): String {
    return SimpleDateFormat("mm:ss", Locale.getDefault()).format(this)
}

