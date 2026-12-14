package com.example.playlistmaker.ui

import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.App
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Entities
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.toTrackTime
import com.example.playlistmaker.databinding.ActivityPlayerBinding
import com.example.playlistmaker.misc.Utils
import com.example.playlistmaker.misc.activateEdgeToEdge
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlayerViewModel(val app: App) : ViewModel() {

    enum class States { INIT, PREPARED, ERROR, PLAYING, PAUSED }
    private val mediaPlayer = MediaPlayer()
    private var tickerJob: Job? = null

    data class State(
        val track: Track,
        val state: States = States.INIT,
        val text: String = "")

    private val _state = MutableLiveData<State>()
    val state: LiveData<State> get() = _state

    override fun onCleared() {
        stopTicker()
        mediaPlayer.release()
        super.onCleared()
    }

    fun setTrack(track:Track) {
        if (_state.value?.track == track) return

        _state.value = State(track,States.INIT,app.getString(R.string.lpl_loading_text))

        mediaPlayer.setOnPreparedListener { onPrepared() }
        mediaPlayer.setOnCompletionListener { onComplete() }
        mediaPlayer.setOnErrorListener { _, what, extra -> onError(what,extra) }
        
        try {
            mediaPlayer.setDataSource(track.previewUrl)
            mediaPlayer.prepareAsync()
        } catch (e: Exception) {
            _state.value = _state.value?.copy(
                state = States.ERROR,
                text = app.getString(R.string.pl_mp_error,e.toString()))
        }
    }

    fun toggle() {
        val cState = _state.value ?: return
        var newState: State? = null

        stopTicker()

        when (cState.state) {
            States.PREPARED -> {
                mediaPlayer.seekTo(0)
                mediaPlayer.start()
                newState = cState.copy(state = States.PLAYING, text = 0L.toTrackTime())
            }
            States.PLAYING -> {
                mediaPlayer.pause()
                newState = cState.copy(state = States.PAUSED, text = mediaPlayer.trackTime())
            }
            States.PAUSED -> {
                mediaPlayer.start()
                newState = cState.copy(state = States.PLAYING, text = mediaPlayer.trackTime())

            }
            else -> {} //do nothing
        }

        if (newState != null) {
            _state.value = newState
            if (newState.state == States.PLAYING) startTicker()
        }
    }

    fun pause() {
        if (_state.value?.state == States.PLAYING) {
            stopTicker()
            mediaPlayer.pause()
            _state.value = _state.value?.copy(state = States.PAUSED,text = mediaPlayer.trackTime()) }
    }

    private fun onPrepared() {
        _state.value = _state.value?.copy(
            state = States.PREPARED,
            text = 0L.toTrackTime())
    }

    private fun onComplete() {
        stopTicker()

        mediaPlayer.seekTo(0)
        _state.value = _state.value?.copy(
            state = States.PREPARED,
            text = 0L.toTrackTime())
    }

    private fun onError(what: Int, extra: Int) : Boolean {
        stopTicker()
        _state.value = _state.value?.copy(
            state = States.ERROR,
            text = app.getString(R.string.pl_mp_error, "$what/$extra"))
        return true
    }

    private fun startTicker() {
        val currentState = _state.value ?: return

        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val txt = mediaPlayer.trackTime()
                if (currentState.text != txt) { _state.value = currentState.copy(text = txt) }
                delay(TICK_INTERVAL)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    companion object {
        const val TICK_INTERVAL = 250L
        fun factory(app: App) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PlayerViewModel(app) as T
            }
        }
    }
}

class PlayerActivity : AppCompatActivity() {
    private val vm: PlayerViewModel by viewModels { PlayerViewModel.factory(application as App) }
    private lateinit var binding: ActivityPlayerBinding
    lateinit var img: ImageView

    var cState: PlayerViewModel.State? = null
    var artworkUrl512CornerRadius:Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        activateEdgeToEdge(binding.root)
        setContentView(binding.root)
        img = binding.lplBtnPlay

        val track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Entities.TRACK, Track::class.java)!!
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Entities.TRACK)!!
        }
        vm.setTrack(track)

        artworkUrl512CornerRadius = Utils.dpToPx(this,16F)

        binding.lplBack.setOnClickListener { finish() }

        binding.lplBtnAdd.setImageResource(R.drawable.btn_add)
        binding.lplBtnLike.setImageResource(R.drawable.btn_like)

        img.setOnClickListener { vm.toggle() }

        vm.state.observe(this) { state -> onChanges(state) }
    }

    override fun onPause() {
        super.onPause()
        if (!isChangingConfigurations) vm.pause()
    }

    fun onChanges(state: PlayerViewModel.State) {
        if (cState == null || cState!!.track != state.track) {
            updateTrack(state.track)
        }

        if (cState == null || cState!!.state != state.state) {
            when (state.state) {
                PlayerViewModel.States.INIT -> {
                    img.isEnabled = false
                    img.setImageResource(R.drawable.btn_play)
                }
                PlayerViewModel.States.PREPARED -> {
                    img.isEnabled = true
                    img.setImageResource(R.drawable.btn_play)
                }
                PlayerViewModel.States.ERROR -> {
                    img.isEnabled = false
                    img.setImageResource(R.drawable.btn_play)
                }
                PlayerViewModel.States.PLAYING -> {
                    img.setImageResource(R.drawable.btn_pause)
                }
                PlayerViewModel.States.PAUSED -> {
                    img.setImageResource(R.drawable.btn_play)
                }
            }
        }

        val txt = binding.lplPlaytime
        if (cState == null || cState!!.text != state.text) {
            txt.text = state.text
        }

        cState = state
    }

    private fun updateTrack(track: Track) {
        binding.lplTrack.text = track.trackName
        binding.lplArtist.text = track.artistName
        binding.lplTrackTime.text = track.trackTimeMillis.toTrackTime()

        binding.lplCollectionName.setOrHide(track.collectionName,binding.lplCollectionNameCaption)
        binding.lplYear.setOrHide(track.year,binding.lplYearCaption)
        binding.lplPrimaryGenreName.setOrHide(track.primaryGenreName,binding.lplPrimaryGenreNameCaption)
        binding.lplCountry.setOrHide(track.country,binding.lplCountryCaption)

        Glide.with(this).
        load(track.artworkUrl512).
        fitCenter().
        placeholder(R.drawable.ic_placeholder_312).
        transform(RoundedCorners(artworkUrl512CornerRadius)).
        into(binding.lplTrackImg)
    }
}
fun TextView.setOrHide(text:String?,captionTextView:TextView) {
    if(text.isNullOrEmpty()) {
        captionTextView.visibility = View.GONE
        this.visibility = View.GONE
        this.text = ""
    } else {
        captionTextView.visibility = View.VISIBLE
        this.visibility = View.VISIBLE
        this.text = text
    }
}

fun MediaPlayer.trackTime(): String {
    return this.currentPosition.toTrackTime()
}