package com.pointradio.app.ui

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.pointradio.app.data.MetadataClient
import com.pointradio.app.model.NowPlayingData
import com.pointradio.app.model.RadioStationsRepository
import com.pointradio.app.model.StationConfig
import com.pointradio.app.player.RadioPlaybackService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class RadioUiState(
    val stations: List<StationConfig> = RadioStationsRepository.defaultStations,
    val activeStationId: String = RadioStationsRepository.defaultStations.first().id,
    val playingStationId: String? = null,
    val isPlaying: Boolean = false,
    val isConnecting: Boolean = false,
    val volume: Int = 100,
    val isMuted: Boolean = false,
    val nowPlayingMap: Map<String, NowPlayingData> = emptyMap(),
    val isRefreshingMeta: Boolean = false,
    val playbackError: String? = null
)

@OptIn(UnstableApi::class)
class RadioViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(RadioUiState())
    val uiState: StateFlow<RadioUiState> = _uiState.asStateFlow()

    private var mediaController: MediaController? = null

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            syncControllerState()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncControllerState()
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            val playingId = _uiState.value.playingStationId ?: return
            val icyTitle = mediaMetadata.title?.toString()?.trim().orEmpty()
            if (icyTitle.isNotEmpty()) {
                val parts = icyTitle.split(" - ", limit = 2)
                val existing = _uiState.value.nowPlayingMap[playingId]
                if (existing == null || existing.title == _uiState.value.stations.firstOrNull { it.id == playingId }?.stationName) {
                    val artist = if (parts.size == 2) parts[0].trim() else (mediaMetadata.artist?.toString()?.trim().orEmpty().ifEmpty { "Live Broadcast" })
                    val title = if (parts.size == 2) parts[1].trim() else icyTitle
                    _uiState.update { state ->
                        val updatedMap = state.nowPlayingMap.toMutableMap()
                        updatedMap[playingId] = NowPlayingData(
                            title = title,
                            artist = artist,
                            artUrl = existing?.artUrl.orEmpty(),
                            listeners = existing?.listeners
                        )
                        state.copy(nowPlayingMap = updatedMap)
                    }
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _uiState.update {
                it.copy(
                    isPlaying = false,
                    isConnecting = false,
                    playbackError = "Αδυναμία σύνδεσης με το stream. Δοκιμάστε ξανά."
                )
            }
        }
    }

    init {
        connectMediaSession()
        startMetadataPolling()
    }

    private fun connectMediaSession() {
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, RadioPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            try {
                val controller = future.get()
                mediaController = controller
                controller.addListener(playerListener)
                syncControllerState()
            } catch (_: Exception) {
                // Controller connection retry handled on next user action
            }
        }, MoreExecutors.directExecutor())
    }

    private fun syncControllerState() {
        val controller = mediaController ?: return
        val currentId = controller.currentMediaItem?.mediaId?.takeIf { it.isNotBlank() }
        val state = controller.playbackState
        val playing = controller.isPlaying
        val connecting = !playing && controller.playWhenReady && (state == Player.STATE_BUFFERING || state == Player.STATE_IDLE)

        _uiState.update { ui ->
            val resolvedPlayingId = if (playing || connecting) (currentId ?: ui.playingStationId) else null
            ui.copy(
                playingStationId = resolvedPlayingId,
                isPlaying = playing,
                isConnecting = connecting,
                activeStationId = resolvedPlayingId ?: ui.activeStationId,
                playbackError = if (playing) null else ui.playbackError
            )
        }
    }

    fun selectStation(stationId: String) {
        _uiState.update { it.copy(activeStationId = stationId) }
    }

    fun togglePlayStation(station: StationConfig) {
        val controller = mediaController ?: return
        val ui = _uiState.value
        val isSamePlaying = ui.playingStationId == station.id && (ui.isPlaying || ui.isConnecting)

        if (isSamePlaying) {
            controller.pause()
            controller.stop()
            _uiState.update {
                it.copy(
                    playingStationId = null,
                    isPlaying = false,
                    isConnecting = false,
                    playbackError = null
                )
            }
            return
        }

        val meta = ui.nowPlayingMap[station.id]
        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(meta?.title ?: station.stationName)
            .setArtist(meta?.artist ?: station.subtitle)
            .setAlbumTitle(station.stationName)
            .setIsPlayable(true)

        val artUrl = meta?.artUrl?.takeIf { it.startsWith("http") } ?: station.fallbackArtUrl.takeIf { it.startsWith("http") }
        if (!artUrl.isNullOrBlank()) {
            metadataBuilder.setArtworkUri(Uri.parse(artUrl))
        }

        val mediaItem = MediaItem.Builder()
            .setMediaId(station.id)
            .setUri(station.streamUrl.trim())
            .setMediaMetadata(metadataBuilder.build())
            .build()

        _uiState.update {
            it.copy(
                activeStationId = station.id,
                playingStationId = station.id,
                isConnecting = true,
                isPlaying = false,
                playbackError = null
            )
        }

        controller.volume = if (ui.isMuted) 0f else ui.volume / 100f
        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
    }

    fun setVolume(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        val muted = clamped == 0
        mediaController?.volume = clamped / 100f
        _uiState.update {
            it.copy(volume = clamped, isMuted = muted)
        }
    }

    fun toggleMute() {
        val ui = _uiState.value
        val nextMuted = !ui.isMuted
        val nextVol = if (!nextMuted && ui.volume == 0) 80 else ui.volume
        mediaController?.volume = if (nextMuted) 0f else nextVol / 100f
        _uiState.update {
            it.copy(isMuted = nextMuted, volume = nextVol)
        }
    }

    fun refreshMetadata() {
        viewModelScope.launch {
            pollAllStationsOnce()
        }
    }

    private fun startMetadataPolling() {
        viewModelScope.launch {
            while (isActive) {
                pollAllStationsOnce()
                val intervalSec = _uiState.value.stations.firstOrNull()?.pollIntervalSec ?: 15
                delay(intervalSec.coerceAtLeast(5) * 1000L)
            }
        }
    }

    private suspend fun pollAllStationsOnce() {
        _uiState.update { it.copy(isRefreshingMeta = true) }
        val stations = _uiState.value.stations
        val updated = _uiState.value.nowPlayingMap.toMutableMap()

        for (st in stations) {
            try {
                val np = MetadataClient.fetchNowPlaying(
                    urlString = st.nowPlayingUrl,
                    fallbackStationName = st.stationName,
                    streamUrl = st.streamUrl
                )
                updated[st.id] = np
            } catch (_: Exception) {
                // Keep previous known metadata if offline
            }
        }

        _uiState.update { it.copy(nowPlayingMap = updated, isRefreshingMeta = false) }
        pushPlayingMetadataToNotification(updated)
    }

    private fun pushPlayingMetadataToNotification(map: Map<String, NowPlayingData>) {
        val controller = mediaController ?: return
        val playingId = _uiState.value.playingStationId ?: return
        val station = _uiState.value.stations.firstOrNull { it.id == playingId } ?: return
        val np = map[playingId] ?: return

        val args = Bundle().apply {
            putString(RadioPlaybackService.EXTRA_TITLE, np.title)
            putString(RadioPlaybackService.EXTRA_ARTIST, np.artist)
            putString(RadioPlaybackService.EXTRA_STATION, station.stationName)
            putString(RadioPlaybackService.EXTRA_ART_URL, np.artUrl)
        }
        controller.sendCustomCommand(
            SessionCommand(RadioPlaybackService.CMD_UPDATE_NOW_PLAYING, Bundle.EMPTY),
            args
        )
    }

    override fun onCleared() {
        mediaController?.removeListener(playerListener)
        mediaController?.release()
        mediaController = null
        super.onCleared()
    }
}
