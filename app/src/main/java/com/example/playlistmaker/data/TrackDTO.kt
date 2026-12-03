package com.example.playlistmaker.data

import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.playlistmaker.AppPrefKeys
import com.example.playlistmaker.domain.SearchResult
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.TracksRepository
import com.example.playlistmaker.misc.Utils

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

    companion object {
        fun fromTrack(track:Track): TrackDTO {
            return TrackDTO(
                track.trackId,
                track.trackName,
                track.artistName,
                track.trackTimeMillis,
                track.artworkUrl100,
                track.collectionName,
                track.primaryGenreName,
                track.releaseDate,
                track.country,
                track.previewUrl
            )
        }
    }
}

class ITunesTracks(val prefs: SharedPreferences) : TracksRepository {

    override fun search(term: String): SearchResult {
        val r = NetWork.search(term)
        var status: SearchResult.SearchResultStatus
        var tracks: List<Track>

        if (r.isSuccessful) {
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
        val json = prefs.getString(AppPrefKeys.KEY_TRACKS_HISTORY, null)
        val res = if (json.isNullOrEmpty()) {
            arrayListOf()
        }  else {
            Utils.gson.fromJson(json, Array<TrackDTO>::class.java)
                .map { it.asTrack() }
                .toCollection(ArrayList())
        }
        return res
    }

    override fun historySave(tracks: ArrayList<Track>) {
        val tracksDTO = tracks.map { TrackDTO.fromTrack(it) }.toCollection(ArrayList())
        val json = Utils.gson.toJson(tracksDTO)
        prefs.edit {
            putString(AppPrefKeys.KEY_TRACKS_HISTORY, json)
        }
    }

}