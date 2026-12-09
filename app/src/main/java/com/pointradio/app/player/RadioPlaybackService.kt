package com.pointradio.app.player

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.pointradio.app.MainActivity

@OptIn(UnstableApi::class)
class RadioPlaybackService : MediaSessionService() {

    companion object {
        const val CMD_UPDATE_NOW_PLAYING = "com.pointradio.app.UPDATE_NOW_PLAYING"
        const val EXTRA_TITLE = "title"
        const val EXTRA_ARTIST = "artist"
        const val EXTRA_STATION = "station"
        const val EXTRA_ART_URL = "art_url"
    }

    private lateinit var exoPlayer: ExoPlayer
    private lateinit var sessionPlayer: RadioForwardingPlayer
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()

        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioOutputPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(enableFloatOutput)
                    .setEnableAudioOutputPlaybackParameters(enableAudioOutputPlaybackParams)
                    .setAudioProcessors(arrayOf(TeeAudioProcessor(VuAudioMeterSink)))
                    .build()
            }
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        exoPlayer = ExoPlayer.Builder(this, renderersFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED) {
                    VuAudioMeterSink.reset()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (!isPlaying) {
                    VuAudioMeterSink.reset()
                }
            }
        })

        sessionPlayer = RadioForwardingPlayer(exoPlayer)

        val launchIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, sessionPlayer)
            .setSessionActivity(pendingIntent)
            .setCallback(object : MediaSession.Callback {
                override fun onConnect(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo
                ): MediaSession.ConnectionResult {
                    val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS
                        .buildUpon()
                        .add(SessionCommand(CMD_UPDATE_NOW_PLAYING, Bundle.EMPTY))
                        .build()
                    return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                        .setAvailableSessionCommands(sessionCommands)
                        .build()
                }

                override fun onCustomCommand(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    customCommand: SessionCommand,
                    args: Bundle
                ): ListenableFuture<SessionResult> {
                    if (customCommand.customAction == CMD_UPDATE_NOW_PLAYING) {
                        val title = args.getString(EXTRA_TITLE).orEmpty()
                        val artist = args.getString(EXTRA_ARTIST).orEmpty()
                        val station = args.getString(EXTRA_STATION).orEmpty()
                        val artUrl = args.getString(EXTRA_ART_URL).orEmpty()

                        val builder = MediaMetadata.Builder()
                            .setTitle(title.ifEmpty { station })
                            .setArtist(artist.ifEmpty { "Live Broadcast" })
                            .setAlbumTitle(station)
                            .setIsPlayable(true)

                        if (artUrl.startsWith("http://") || artUrl.startsWith("https://")) {
                            builder.setArtworkUri(android.net.Uri.parse(artUrl))
                        }

                        sessionPlayer.updateOverrideMetadata(builder.build())
                        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                    }
                    return super.onCustomCommand(session, controller, customCommand, args)
                }
            })
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        VuAudioMeterSink.reset()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    private class RadioForwardingPlayer(player: Player) : ForwardingPlayer(player) {
        private var overrideMetadata: MediaMetadata? = null
        private val bridgedListeners = mutableListOf<Player.Listener>()

        fun updateOverrideMetadata(metadata: MediaMetadata) {
            overrideMetadata = metadata
            bridgedListeners.forEach { it.onMediaMetadataChanged(metadata) }
        }

        override fun getMediaMetadata(): MediaMetadata {
            return overrideMetadata ?: super.getMediaMetadata()
        }

        override fun setMediaItem(mediaItem: MediaItem) {
            overrideMetadata = mediaItem.mediaMetadata
            super.setMediaItem(mediaItem)
        }

        override fun addListener(listener: Player.Listener) {
            bridgedListeners.add(listener)
            super.addListener(listener)
        }

        override fun removeListener(listener: Player.Listener) {
            bridgedListeners.remove(listener)
            super.removeListener(listener)
        }
    }
}
