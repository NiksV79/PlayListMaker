package com.example.playlistmaker.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.playlistmaker.App
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.databinding.ActivitySettingsBinding
import com.example.playlistmaker.misc.activateEdgeToEdge

class SettingsViewModel(val app: App) : ViewModel() {
    private val interactorSharing by lazy { Creator.interactorSharing(app) }
    private val interactorSettings by lazy { Creator.interactorSettings(app) }

    private val _isDarkTheme = MutableLiveData<Boolean>(interactorSettings.isDarkTheme())

    val isDarkTheme:LiveData<Boolean>
        get() = _isDarkTheme

    fun shareApp() { interactorSharing.shareApp() }
    fun mailSupport() { interactorSharing.mailSupport() }
    fun openTerms() { interactorSharing.openTerms() }

    fun setDarkTheme(isDarkThemeNew: Boolean) {
        if (_isDarkTheme.value == isDarkThemeNew) return

        _isDarkTheme.value = isDarkThemeNew
        interactorSettings.setTheme(isDarkThemeNew)
    }

    companion object {
        fun factory(app: App) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(app) as T
            }
        }
    }
}

class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private val vm: SettingsViewModel by viewModels { SettingsViewModel.factory(application as App) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        activateEdgeToEdge(binding.root)
        setContentView(binding.root)

        binding.stBack.setOnClickListener { finish() }
        binding.stShareApp.setOnClickListener { vm.shareApp() }
        binding.stMailSupport.setOnClickListener { vm.mailSupport() }
        binding.stOpenTerms.setOnClickListener { vm.openTerms() }

        vm.isDarkTheme.observe(this) { isDarkTheme ->
            binding.stTheme.isChecked = isDarkTheme
        }
        binding.stTheme.setOnCheckedChangeListener { _,isChecked ->  vm.setDarkTheme(isChecked)}
    }
}