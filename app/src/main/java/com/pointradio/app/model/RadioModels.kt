package com.pointradio.app.model

data class StationConfig(
    val id: String,
    val stationName: String,
    val subtitle: String,
    val streamUrl: String,
    val nowPlayingUrl: String,
    val fallbackArtUrl: String = "",
    val fallbackLabel: String = "LIVE",
    val accentColorHex: Long = 0xFF2ECC71,
    val ringColorHex: Long = 0xFFA8FFCE,
    val pollIntervalSec: Int = 15,
    val language: String = "el"
)

data class NowPlayingData(
    val title: String,
    val artist: String,
    val artUrl: String = "",
    val stationTitle: String? = null,
    val listeners: Int? = null
)

object RadioStationsRepository {
    val defaultStations: List<StationConfig> = listOf(
        StationConfig(
            id = "point-ch1",
            stationName = "Radio Roben CH 1",
            subtitle = "Point-Radio · Θεσσαλονίκη",
            streamUrl = "https://radio.streamings.gr/proxy/radioepafi?mp=/stream",
            nowPlayingUrl = "https://radio.streamings.gr:2199/rpc/radioepafi/streaminfo.get",
            fallbackArtUrl = "",
            fallbackLabel = "CH 1",
            accentColorHex = 0xFF2ECC71,
            ringColorHex = 0xFFA8FFCE,
            pollIntervalSec = 15,
            language = "el"
        ),
        StationConfig(
            id = "point-ch2",
            stationName = "Point-radio Pop",
            subtitle = "Point-Radio · Pop Stream",
            streamUrl = "https://radio.streamings.gr/proxy/radioepafi?mp=/stream2",
            nowPlayingUrl = "https://radio.streamings.gr/proxy/radioepafi?mp=/status-json.xsl",
            fallbackArtUrl = "",
            fallbackLabel = "POP",
            accentColorHex = 0xFF635BFF,
            ringColorHex = 0xFFC7D2FE,
            pollIntervalSec = 15,
            language = "el"
        ),
        StationConfig(
            id = "point-ch3",
            stationName = "Radio Roben CH 2",
            subtitle = "Point-Radio · CH 2",
            streamUrl = "https://radio.streamings.gr/proxy/radioepafi?mp=/stream3",
            nowPlayingUrl = "https://radio.streamings.gr/proxy/radioepafi?mp=/status-json.xsl",
            fallbackArtUrl = "",
            fallbackLabel = "CH 2",
            accentColorHex = 0xFFFF6868,
            ringColorHex = 0xFFFFBEBE,
            pollIntervalSec = 15,
            language = "el"
        )
    )
}
