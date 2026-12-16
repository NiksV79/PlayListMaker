package com.example.playlistmaker.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.databinding.ActivityMainBinding
import com.example.playlistmaker.domain.Navigation
import com.example.playlistmaker.utils.activateEdgeToEdge
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainViewModel(
    val navigation: Navigation
) : ViewModel() {
    fun search() { navigation.search() }
    fun mediateka() { navigation.mediateka() }
    fun settings() { navigation.settings() }
}

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val vm: MainViewModel by viewModel()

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