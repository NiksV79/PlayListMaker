package com.example.playlistmaker.data

import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.playlistmaker.AppPrefKeys
import com.example.playlistmaker.domain.SearchResult
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.TracksRepository
import com.example.playlistmaker.misc.Utils
import com.example.playlistmaker.presentation.SearchActivity.Companion.MAX_TRACKS_IN_HISTORY

data class TrackDTO  (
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
)
{
    fun asTrack():Track {
        return Track(
            this.trackId,
            this.trackName,
            this.artistName,
            this.trackTimeMillis,
            this.artworkUrl100,
            this.collectionName,
            this.primaryGenreName,
            this.releaseDate,
            this.country,
            this.previewUrl
            )
    }
}

class ITunesTracks(val prefs: SharedPreferences) : TracksRepository {
    override fun search(term: String): SearchResult {
        val r = NetWork.search(term)
        var status: SearchResult.SearchResultStatus
        var tracks: List<Track>

        if (r.code == 200) {
            tracks = r.results.map { it.asTrack() }
            if (tracks.isNotEmpty()) {
                status = SearchResult.SearchResultStatus.OK
            } else {
                status = SearchResult.SearchResultStatus.NODATA
            }
        } else {
            status = SearchResult.SearchResultStatus.ERROR
            tracks = emptyList()
        }
        return SearchResult(status,tracks)
    }

    override fun history(): ArrayList<Track> {
        val res = arrayListOf<Track>()

        val json = prefs.getString(AppPrefKeys.KEY_TRACKS_HISTORY, null)
        if (!json.isNullOrEmpty()) {
            res.addAll(Utils.gson.fromJson(json, Array<Track>::class.java))
        }
        return res
    }

    override fun historySave(tracks: ArrayList<Track>) {
        val json = Utils.gson.toJson(tracks)
        prefs.edit {
            putString(AppPrefKeys.KEY_TRACKS_HISTORY, json)
        }
    }

    override fun historyAdd(track:Track,tracks: ArrayList<Track>) {
        val index = tracks.indexOf(track)
        if (index != -1) {
            tracks.removeAt(index)
        }
        tracks.add(0, track)
        while (tracks.size > MAX_TRACKS_IN_HISTORY) {
            tracks.removeAt(tracks.size - 1)
        }
        historySave(tracks)
    }

}