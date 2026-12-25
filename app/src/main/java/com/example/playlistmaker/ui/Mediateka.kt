package com.example.playlistmaker.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.ActivityMediatekaBinding
import com.example.playlistmaker.databinding.FragmentMtFavoritesBinding
import com.example.playlistmaker.databinding.FragmentMtPlaylistsBinding
import com.example.playlistmaker.utils.activateEdgeToEdge
import com.google.android.material.tabs.TabLayoutMediator
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class MediatekaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMediatekaBinding
    private lateinit var tabMediator: TabLayoutMediator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMediatekaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        activateEdgeToEdge(binding.root)

        binding.mtBack.setOnClickListener { finish() }

        binding.mtPager.adapter = PagerAdapter(
            fragmentManager = supportFragmentManager,
            lifecycle = lifecycle)

        tabMediator = TabLayoutMediator(binding.mtTab, binding.mtPager) { tab, position ->
            when(position) {
                0 -> tab.text = getString(R.string.mt_favorites)
                1 -> tab.text = getString(R.string.mt_playlists)
            }
        }
        tabMediator.attach()
    }

    override fun onDestroy() {
        tabMediator.detach()
        super.onDestroy()
    }

}

class PagerAdapter(
    fragmentManager: FragmentManager,
    lifecycle: Lifecycle
    ) : FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount(): Int {
        return 2
    }

    override fun createFragment(position: Int): Fragment {
        return when(position) {
            0 -> MtFavoritesFragment.newInstance()
            else -> MtPlaylistsFragment.newInstance()
        }
    }
}

class MtFavoritesFragmentViewModel : ViewModel() {
    fun check() { Log.d(TAG,"$TAG check()") }

    companion object {
        private const val TAG = "Mediateka.Favorites.ViewModel"
    }
}

class MtFavoritesFragment : Fragment() {
    private lateinit var binding: FragmentMtFavoritesBinding
    private val vm: MtFavoritesFragmentViewModel by viewModel { parametersOf() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentMtFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        vm.check()
    }

    companion object {
        fun newInstance() = MtFavoritesFragment()
    }
}

class MtPlaylistsFragmentViewModel : ViewModel() {
    fun check() { Log.d(TAG,"$TAG check()") }

    companion object {
        private const val TAG = "Mediateka.Playlists.ViewModel"
    }
}


class MtPlaylistsFragment : Fragment() {
    private lateinit var binding: FragmentMtPlaylistsBinding
    private val vm: MtPlaylistsFragmentViewModel by viewModel { parametersOf() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMtPlaylistsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        vm.check()
    }

    companion object {
        fun newInstance() = MtPlaylistsFragment()
    }
}