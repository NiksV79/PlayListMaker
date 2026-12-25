package com.example.playlistmaker.di

import android.content.Context
import android.content.SharedPreferences
import android.media.MediaPlayer
import com.example.playlistmaker.App
import com.example.playlistmaker.data.ExternalNavigator
import com.example.playlistmaker.data.HistoryController
import com.example.playlistmaker.data.ITunesApi
import com.example.playlistmaker.data.ITunesApiConfig
import com.example.playlistmaker.data.ITunesRepo
import com.example.playlistmaker.data.Navigator
import com.example.playlistmaker.data.PrefsKeys
import com.example.playlistmaker.data.SharingLauncher
import com.example.playlistmaker.data.Templates
import com.example.playlistmaker.data.ThemeController
import com.example.playlistmaker.data.TracksController
import com.example.playlistmaker.domain.HistoryUseCase
import com.example.playlistmaker.domain.Navigation
import com.example.playlistmaker.domain.SettingsInteractor
import com.example.playlistmaker.domain.SharingInteractor
import com.example.playlistmaker.domain.TracksUseCase
import com.example.playlistmaker.ui.MainViewModel
import com.example.playlistmaker.ui.MtFavoritesFragmentViewModel
import com.example.playlistmaker.ui.MtPlaylistsFragmentViewModel
import com.example.playlistmaker.ui.PlayerViewModel
import com.example.playlistmaker.ui.SearchViewModel
import com.example.playlistmaker.ui.SettingsViewModel
import com.google.gson.Gson
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val koinData = module {
    single { Gson() }

    single {
        Retrofit.Builder()
            .baseUrl(ITunesApiConfig.URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<ITunesApi> { get<Retrofit>().create(ITunesApi::class.java) }
    single<ITunesRepo> { ITunesRepo(get()) }
    single<SharedPreferences> { androidContext().getSharedPreferences(PrefsKeys.NAME, Context.MODE_PRIVATE) }

}

val koinMain = module {
    single<App> { androidContext() as App }

    single<Templates> { Templates(get()) }

    single<SettingsInteractor> { ThemeController(get()) }
    single<SharingInteractor> { SharingLauncher(get(),get(), get()) }

    single<Navigation> { Navigator(get()) }
    single<ExternalNavigator> { ExternalNavigator(get()) }

    single<HistoryUseCase> { HistoryController(get(),get()) }
    single<TracksUseCase> { TracksController(get()) }

    factory<MediaPlayer> { MediaPlayer() }
}

val koinUi = module {
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { MainViewModel(get()) }
    viewModel { SearchViewModel(get(), get(), get()) }
    viewModel { PlayerViewModel(get(),get()) }
    viewModel { MtFavoritesFragmentViewModel() }
    viewModel { MtPlaylistsFragmentViewModel() }
}