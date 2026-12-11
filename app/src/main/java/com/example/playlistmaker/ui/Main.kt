package com.example.playlistmaker.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.playlistmaker.App
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.databinding.ActivityMainBinding
import com.example.playlistmaker.misc.activateEdgeToEdge

class MainViewModel(val app: App) : ViewModel() {
    private val navigation by lazy { Creator.navigation(app) }

    fun search() { navigation.search() }
    fun mediateka() { navigation.mediateka() }
    fun settings() { navigation.settings() }

    companion object {
        fun factory(app: App) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(app) as T
            }
        }
    }
}

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val vm: MainViewModel by viewModels { MainViewModel.factory(application as App) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        activateEdgeToEdge(binding.root)
        setContentView(binding.root)

        binding.mnSearch.setOnClickListener { vm.search() }
        binding.mnMediateka.setOnClickListener { vm.mediateka() }
        binding.mnSettings.setOnClickListener { vm.settings() }
    }
}