package com.pointradio.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pointradio.app.ui.RadioViewModel
import com.pointradio.app.ui.components.AnalogVuMeterRack
import com.pointradio.app.ui.components.LiveChannelsRack
import com.pointradio.app.ui.components.PointRadioTopBar
import com.pointradio.app.ui.components.SpotlightCard
import com.pointradio.app.ui.components.VintageReceiverBanner
import com.pointradio.app.ui.theme.BgPrimary
import com.pointradio.app.ui.theme.PointRadioTheme

class MainActivity : ComponentActivity() {

    private val requestNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Media playback works regardless; permission enables lock-screen controls on Android 13+ */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#141414")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#141414"))
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            PointRadioTheme {
                val vm: RadioViewModel = viewModel()
                val ui by vm.uiState.collectAsState()

                val spotlightStation = ui.stations.firstOrNull {
                    it.id == (ui.playingStationId ?: ui.activeStationId)
                } ?: ui.stations.first()
                val spotlightMeta = ui.nowPlayingMap[spotlightStation.id]
                val spotlightActive = ui.playingStationId == spotlightStation.id

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BgPrimary)
                        .safeDrawingPadding()
                ) {
                    PointRadioTopBar()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        VintageReceiverBanner(
                            isRefreshing = ui.isRefreshingMeta,
                            onRefreshClick = { vm.refreshMetadata() }
                        )

                        SpotlightCard(
                            station = spotlightStation,
                            meta = spotlightMeta,
                            isPlaying = spotlightActive && ui.isPlaying,
                            isConnecting = spotlightActive && ui.isConnecting
                        )

                        if (ui.playbackError != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF3F1215))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = ui.playbackError!!,
                                    color = Color(0xFFFECACA),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        AnalogVuMeterRack(
                            isPlaying = spotlightActive && ui.isPlaying,
                            isMuted = ui.isMuted || ui.volume == 0,
                            accentColor = Color(spotlightStation.accentColorHex)
                        )

                        LiveChannelsRack(
                            stations = ui.stations,
                            activeStationId = ui.activeStationId,
                            playingStationId = ui.playingStationId,
                            isPlaying = ui.isPlaying,
                            isConnecting = ui.isConnecting,
                            volume = ui.volume,
                            isMuted = ui.isMuted,
                            nowPlayingMap = ui.nowPlayingMap,
                            onTogglePlay = { vm.togglePlayStation(it) },
                            onSelectStation = { vm.selectStation(it) },
                            onVolumeChange = { vm.setVolume(it) },
                            onToggleMute = { vm.toggleMute() }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}
