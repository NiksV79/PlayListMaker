package com.example.playlistmaker.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.databinding.ActivitySettingsBinding
import com.example.playlistmaker.domain.SettingsInteractor
import com.example.playlistmaker.domain.SharingInteractor
import com.example.playlistmaker.utils.activateEdgeToEdge
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsViewModel(
    private val interactorSettings: SettingsInteractor,
    private val interactorSharing: SharingInteractor
    ) : ViewModel()
{
    private val _isDarkTheme = MutableLiveData(interactorSettings.isDarkTheme())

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
}

class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private val vm: SettingsViewModel by viewModel()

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