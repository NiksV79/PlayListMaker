package com.example.playlistmaker.data

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

object Network {
    private val retrofit = Retrofit.Builder()
        .baseUrl(ITunesApiConfig.URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val iTunesService = retrofit.create(ITunesApi::class.java)

    fun search(term: String) : ITunesResponseSongs {
        val r = iTunesService.search(term).execute()
        if (r.body() != null) {
            val body = r.body()
            return body!!.apply {
                code = r.code()
                isSuccessful = r.isSuccessful
            }
        } else {
            return ITunesResponseSongs(0,emptyList()).apply {
                code = r.code()
                isSuccessful = r.isSuccessful
            }
        }
    }
}

open class HttpResponse {
    var code: Int = 0
    var isSuccessful: Boolean = false
}

object ITunesApiConfig {
    const val URL = "https://itunes.apple.com/"
}

interface ITunesApi {
    @GET("search?entity=song")
    fun search(@Query("term") term: String): Call<ITunesResponseSongs>
}

class ITunesResponseSongs(
    val resultCount: Int,
    val results: List<TrackDTO>
) : HttpResponse()

