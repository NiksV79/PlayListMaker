package com.example.playlistmaker.data

import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import com.example.playlistmaker.domain.HistoryUseCase
import com.example.playlistmaker.domain.SearchResult
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.TracksUseCase
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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


class HistoryController(
    val prefs: SharedPreferences,
    val gson: Gson
) : HistoryUseCase {

    override fun history(): ArrayList<Track> {
        val json = prefs.getString(PrefsKeys.KEY_TRACKS_HISTORY, null)
        val res = if (json.isNullOrEmpty()) {
            arrayListOf()
        }  else {
            gson.fromJson(json, Array<TrackDTO>::class.java)
                .map { it.asTrack() }
                .toCollection(ArrayList())
        }
        return res
    }

    override fun clear() {
        save(ArrayList())
    }

    override fun save(tracks: ArrayList<Track>) {
        val tracksDTO = tracks.map { TrackDTO.fromTrack(it) }.toCollection(ArrayList())
        val json = gson.toJson(tracksDTO)
        prefs.edit {
            putString(PrefsKeys.KEY_TRACKS_HISTORY, json)
        }
    }

    override fun add(
        track: Track
    ) {
        val tracks = history()

        val index = tracks.indexOf(track)
        if (index == 0)
            return
        else if (index != -1) {
            tracks.removeAt(index)
        }

        tracks.add(0, track)
        while (tracks.size > MAX_TRACKS_IN_HISTORY) {
            tracks.removeAt(tracks.size - 1)
        }
        save(tracks)
    }

    companion object {
        const val MAX_TRACKS_IN_HISTORY = 10
    }
}

class TracksController(val repo: ITunesRepo) : TracksUseCase {

    override suspend fun search(term: String): SearchResult {
        val r: SearchResult = try {
            withContext(Dispatchers.IO) {
                searchReal(term)
            }
        }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            Log.e(TAG,"search() $e")
            SearchResult(SearchResult.SearchResultStatus.ERROR, ArrayList())
        }
        return r
    }

    private fun searchReal(term: String): SearchResult {
        val r = repo.search(term)
        var status: SearchResult.SearchResultStatus
        var tracks: ArrayList<Track>

        if (r.isSuccessful) {
            tracks = r.results.map { it.asTrack() }.toCollection(ArrayList())
            status = if (tracks.isNotEmpty()) {
                SearchResult.SearchResultStatus.OK } else {
                SearchResult.SearchResultStatus.NODATA
            }
        } else {
            status = SearchResult.SearchResultStatus.ERROR
            tracks = ArrayList()
        }
        return SearchResult(status,tracks)
    }

    companion object {
        const val TAG = "TracksControllerImpl"
    }
}