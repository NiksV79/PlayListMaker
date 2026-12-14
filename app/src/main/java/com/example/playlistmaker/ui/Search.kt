package com.example.playlistmaker.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.App
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.toTrackTime
import com.example.playlistmaker.databinding.ActivitySearchBinding
import com.example.playlistmaker.domain.SearchResult
import com.example.playlistmaker.misc.Utils
import com.example.playlistmaker.misc.activateEdgeToEdge
import com.example.playlistmaker.misc.isTouchInDrawableEnd
import com.example.playlistmaker.ui.SearchViewModel.States
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchViewModel(val app: App) : ViewModel() {

    enum class States { WAIT, LIST, HISTORY, NODATA, NOWIFI }

    data class State(
        val state: States = States.LIST,
        val term: String = "",
        val focused: Boolean = false,
        val tracks: ArrayList<Track> = ArrayList())

    private val _state = MutableLiveData(State())
    val state: LiveData<State> get() = _state

    private val historyUseCase by lazy { Creator.historyUseCase(app) }
    private val tracksUseCase by lazy { Creator.tracksUseCase() }
    private val navigation by lazy { Creator.navigation(app) }

    private var searchJob: Job? = null
    private var isPlayerReady = true

    fun refresh(useDelay: Boolean = true) { doSearch(null,null,useDelay) }
    fun termChanged(s:String) {
        if (_state.value?.term == s) return
        doSearch(s) }
    fun termClear() { termChanged("") }
    fun termFocused(focusedNew:Boolean) {
        if (_state.value?.focused  == focusedNew) return
        doSearch(null,focusedNew)
    }

    fun clearHistory() {
        historyUseCase.clear()
        doSearch()
    }

    private fun doSearch(termNew:String? = null, focusedNew: Boolean? = null, useDelay: Boolean = true) {
        if (_state.value == null)  return

        searchJob?.cancel()

        val termNewReal = termNew ?: _state.value?.term ?: ""
        val focusedNewReal  = focusedNew ?: _state.value?.focused ?: false

        lateinit var stateNew: States
        val tracks: ArrayList<Track> = ArrayList()

        if (termNewReal.isNotEmpty()) {
            stateNew = States.WAIT
        } else {
            if (focusedNewReal) {
                tracks.addAll(historyUseCase.history())
            }
            stateNew = if(tracks.isNotEmpty()) States.HISTORY else States.LIST
        }

        _state.value = State(stateNew,termNewReal,focusedNewReal,tracks)
        val delay = if (useDelay) SEARCH_DELAY else 0
        if (_state.value?.state == States.WAIT) {
            searchJob = viewModelScope.launch {
                delay(delay)
                val tcState = tracksUseCase.search(termNewReal)
                if (_state.value?.term == termNewReal) {
                    onSearch(tcState)
                }
            }
        }
    }

    private fun onSearch(tcState: SearchResult) {
        val currentState = _state.value ?: return

        val newState = when(tcState.status) {
            SearchResult.SearchResultStatus.OK -> States.LIST
            SearchResult.SearchResultStatus.NODATA -> States.NODATA
            SearchResult.SearchResultStatus.ERROR -> States.NOWIFI
        }

        _state.value = currentState.copy(state = newState, tracks = tcState.tracks)
    }

    fun openPlayer(track:Track) {
        if (!isPlayerReady) return

        isPlayerReady = false
        navigation.player(track)
        historyUseCase.add(track)

        viewModelScope.launch {
            delay(PLAYER_CLICK_INTERVAL)
            isPlayerReady = true
        }
    }

    companion object {
        const val PLAYER_CLICK_INTERVAL = 1000L
        const val SEARCH_DELAY = 2000L

        fun factory(app: App) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SearchViewModel(app) as T
            }
        }
    }
}

class SearchActivity : AppCompatActivity() {
    private val vm: SearchViewModel by viewModels { SearchViewModel.factory(application as App) }
    private lateinit var binding: ActivitySearchBinding
    private lateinit var et: EditText
    private val adapter = TracksAdapter { track -> vm.openPlayer(track) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        activateEdgeToEdge(binding.root)
        setContentView(binding.root)

        initEditText()

        binding.srTracks.adapter = adapter

        binding.srBack.setOnClickListener { finish() }
        binding.srNowifiBtn.setOnClickListener { vm.refresh(false) }
        binding.srHistoryClearBtn.setOnClickListener { vm.clearHistory() }

        vm.state.observe(this) { state -> onChanges(state) }
    }

    override fun onResume() {
        super.onResume()
        // При возврате с плейера история могла измениться
        if (vm.state.value?.state == States.HISTORY) { vm.refresh() }
    }

    private fun initEditText() {
        et = binding.srEditText
        val tw = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                vm.termChanged(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        et.setOnTouchListener { _, event -> etOnTouch(event) }
        et.addTextChangedListener(tw)
        et.setOnFocusChangeListener { _, hasFocus -> vm.termFocused(hasFocus) }
    }

    private fun etOnTouch(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_UP -> {
                if (et.isTouchInDrawableEnd(event)) {
                    vm.termClear()
                    val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(et.windowToken, 0)
                    return true
                } else return false
            }
            else -> return false
        }
    }

    private fun onChanges(state:SearchViewModel.State) {
        Log.d(TAG,"onChanges() $state")
        if (et.text.toString() != state.term) et.setText(state.term)

        adapter.update(state.tracks)

        when (state.state) {
            States.WAIT -> binding.enableLay(binding.srWaiting,false)
            States.LIST -> binding.enableLay(binding.srList,false)
            States.HISTORY -> binding.enableLay(binding.srList,true)
            States.NODATA -> binding.enableLay(binding.srNodata,false)
            States.NOWIFI -> binding.enableLay(binding.srNowifi,false)
        }
    }

    companion object {
        const val TAG = "SearchActivity"
    }
}

fun ActivitySearchBinding.enableLay(v:View,isHistory:Boolean) {
    srList.visibility = if (v === srList) View.VISIBLE else View.GONE
    srNodata.visibility = if (v === srNodata) View.VISIBLE else View.GONE
    srNowifi.visibility = if (v === srNowifi) View.VISIBLE else View.GONE
    srWaiting.visibility = if (v === srWaiting) View.VISIBLE else View.GONE

    srHistoryText.visibility = if (isHistory) View.VISIBLE else View.GONE
    srHistoryClearBtn.visibility = if (isHistory) View.VISIBLE else View.GONE
}


class TracksViewHolder(
    itemView: View,
    private val adapter: TracksAdapter
) : RecyclerView.ViewHolder(itemView) {
    private val trackName: TextView = itemView.findViewById(R.id.tw_trackName)
    private val artistName: TextView = itemView.findViewById(R.id.tw_ArtistName)
    private val trackTime: TextView = itemView.findViewById(R.id.tw_trackTime)
    private val artworkUrl100: ImageView = itemView.findViewById(R.id.tw_artworkUrl100)

    var artworkUrl100CornerRadius: Int = 0

    init {
        artworkUrl100CornerRadius = Utils.dpToPx(itemView.context, 4F)
        itemView.setOnClickListener { onClickInner() }
    }

    private fun onClickInner() {
        val pos = bindingAdapterPosition
        if (pos != RecyclerView.NO_POSITION) {
            val track = adapter.tracks.getOrNull(pos)
            track?.let { adapter.onClick(track) }
        }
    }

    fun bind(track: Track) {
        trackName.text = track.trackName
        artistName.text = track.artistName
        trackTime.text = track.trackTimeMillis.toTrackTime()
        Glide.with(itemView).load(track.artworkUrl100).fitCenter()
            .placeholder(R.drawable.ic_placeholder)
            .transform(RoundedCorners(artworkUrl100CornerRadius)).into(artworkUrl100)
    }
}

class TracksAdapter(val onClick: ((Track)->Unit)) : RecyclerView.Adapter<TracksViewHolder>() {
    var tracks = ArrayList<Track>()

    fun update(tracksNew: ArrayList<Track>) {
        tracks.clear()
        tracks.addAll(tracksNew)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TracksViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.track_view, parent, false)
        return TracksViewHolder(view, this)
    }

    override fun onBindViewHolder(holder: TracksViewHolder, position: Int) {
        val track = tracks[position]
        holder.bind(track)
    }

    override fun getItemCount(): Int {
        return tracks.size
    }
}

