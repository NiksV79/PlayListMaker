package com.example.playlistmaker.presentation

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.App
import com.example.playlistmaker.Creator
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Entities
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.toTrackTime
import com.example.playlistmaker.databinding.ActivitySearchBinding
import com.example.playlistmaker.domain.SearchResult
import com.example.playlistmaker.domain.TracksInteractor
import com.example.playlistmaker.misc.Utils
import com.example.playlistmaker.misc.isTouchInDrawableEnd

class SearchActivity : AppCompatActivity() {
    companion object {
        const val TAG = "SearchActivity.kt"
        const val ET_ID = "ET_ID"
        const val ET_DEF = ""
        const val PLAYER_CLICK_INTERVAL = 1000L
        const val SEARCH_DELAY = 2000L
    }

    private val interactor by lazy { Creator.interactor(applicationContext as App) }

    private lateinit var binding: ActivitySearchBinding
    lateinit var et: EditText
    lateinit var recycler: RecyclerView

    val adapter = TracksAdapter { track -> gotoPlayerActivity(track) }
    private val tracks = ArrayList<Track>()
    private val tracksHistory = ArrayList<Track>()
    var state: States = States.INIT
        set(value) {
            changeState(value)
            field = value
        }
    enum class States { INIT, START, WAIT, LIST, HISTORY, NODATA, NOWIFI }
    var etFocused: Boolean = false
        set(value) {
            field = value
            checkState()
        }
    var isPlayerReady = true

    private val handler = Handler(Looper.getMainLooper())
    private val runSearch = Runnable { doSearch() }

    //-- методы создания и рейсайза
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root)
        { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = bars.top, bottom = bars.bottom)
            insets
        }

        initTracks()
        initEditText()

        binding.lsrBack.setOnClickListener { finish() }
        binding.lsrNowifiBtn.setOnClickListener { doSearch() }
        binding.lsrHistoryClearBtn.setOnClickListener { tracksHistoryClear() }

        state = States.START
    }

    override fun onDestroy() {
        handler.removeCallbacks(runSearch)
        super.onDestroy()
    }

    private fun initTracks() {
        recycler = binding.lsrTracks
        adapter.tracks = tracks
        recycler.adapter = adapter
        tracksHistory.addAll(interactor.history())
    }

    private fun initEditText() {
        et = binding.lsrEdittext

        val tw = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                twOnTextChanged(s)
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        et.setOnTouchListener { _, event -> etOnTouch(event) }
        et.addTextChangedListener(tw)
        et.setOnEditorActionListener { _, actionId, _ -> doSearch() }
        et.setOnFocusChangeListener { _, hasFocus -> etOnFocusChange(hasFocus) }

        twOnTextChanged(et.text)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(ET_ID, et.text.toString())
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)

        val etText = savedInstanceState.getString(ET_ID, ET_DEF)
        et.setText(etText)
        twOnTextChanged(et.text)
    }

    //-- методы состояния
    private fun checkState(fromET: Boolean = false) {
        val hState = (tracksHistory.isNotEmpty() && etFocused && et.text.isEmpty())
        state = when (hState) {
            true -> States.HISTORY
            false -> if (fromET) States.WAIT else States.LIST
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun changeState(newState: States) {
        if (state == newState) return

        when (newState) {
            States.INIT -> return //Статус нужен только для инициализации
            States.START -> {
                tracks.clear()
                adapter.tracks = tracks
                adapter.notifyDataSetChanged()

                binding.enableLay(binding.lsrList,false)
            }

            States.WAIT -> binding.enableLay(binding.lsrWaiting,false)
            States.LIST -> {
                adapter.tracks = tracks
                adapter.notifyDataSetChanged()
                binding.enableLay(binding.lsrList,false)
            }

            States.HISTORY -> {
                adapter.tracks = tracksHistory
                adapter.notifyDataSetChanged()
                binding.enableLay(binding.lsrList,true)
            }

            States.NODATA -> binding.enableLay(binding.lsrNodata,false)
            States.NOWIFI -> binding.enableLay(binding.lsrNowifi,false)
        }
    }

    // Запустить Player
    private fun gotoPlayerActivity(track: Track) {
        if (isPlayerReady) {
            isPlayerReady = false
            trackHistoryAdd(track)

            val intent = Intent(this, PlayerActivity::class.java)
            intent.putExtra(Entities.TRACK, track)
            startActivity(intent)
            handler.postDelayed({ isPlayerReady = true }, PLAYER_CLICK_INTERVAL)
        }
    }

    //-- методы истории
    fun trackHistoryAdd(track: Track) {
        if (state != States.LIST) return
        interactor.historyAdd(track,tracksHistory)
    }

    fun tracksHistoryClear() {
        tracksHistory.clear()
        interactor.historySave(tracksHistory)
        checkState()
    }

    //ET методы
    fun twOnTextChanged(s: CharSequence?) {
        val startDrawable = getDrawable(R.drawable.ic_search14)
        val endDrawable = if (s.isNullOrEmpty()) null else getDrawable(R.drawable.ic_clear)
        et.setCompoundDrawablesWithIntrinsicBounds(startDrawable, null, endDrawable, null)
        checkState(true)

        handler.removeCallbacks(runSearch)
        if (!s.isNullOrEmpty()) {
            handler.postDelayed(runSearch, SEARCH_DELAY)
        }
    }

    fun etOnTouch(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_UP -> {
                if (et.isTouchInDrawableEnd(event)) {
                    et.setText("")
                    tracks.clear()
                    adapter.notifyDataSetChanged()
                    checkState()
                    val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(et.windowToken, 0)
                    return true
                } else return false
            }
            else -> return false
        }
    }

    fun etOnFocusChange(hasFocus: Boolean) {
        etFocused = hasFocus
    }

    fun doSearch(): Boolean {
        if (state != States.WAIT) {
            state = States.WAIT
        }

        val consumer = object: TracksInteractor.TracksConsumer {
            override fun consume(searchResult: SearchResult) {
                runOnUiThread { onSearch(searchResult) }
            }
        }

        interactor.search(et.text.toString(),consumer)

        return true
    }

    fun onSearch(searchResult: SearchResult) {
        Log.d(TAG, "onSearch()")
        tracks.clear()
        state = when (searchResult.status) {
            SearchResult.SearchResultStatus.OK -> States.LIST
            SearchResult.SearchResultStatus.NODATA -> States.NODATA
            SearchResult.SearchResultStatus.ERROR -> States.NOWIFI
        }

        if (state == States.LIST) {
            tracks.addAll(searchResult.tracks)
        }
        adapter.notifyDataSetChanged()
    }
}

fun ActivitySearchBinding.enableLay(v:View,isHistory:Boolean) {
    lsrList.visibility = if (v === lsrList) View.VISIBLE else View.GONE
    lsrNodata.visibility = if (v === lsrNodata) View.VISIBLE else View.GONE
    lsrNowifi.visibility = if (v === lsrNowifi) View.VISIBLE else View.GONE
    lsrWaiting.visibility = if (v === lsrWaiting) View.VISIBLE else View.GONE

    lsrHistoryText.visibility = if (isHistory) View.VISIBLE else View.GONE
    lsrHistoryClearBtn.visibility = if (isHistory) View.VISIBLE else View.GONE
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

class TracksAdapter(
    val onClick: (Track) -> Unit
) : RecyclerView.Adapter<TracksViewHolder>() {
    var tracks = ArrayList<Track>()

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

