package com.pointradio.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pointradio.app.R
import com.pointradio.app.model.NowPlayingData
import com.pointradio.app.model.StationConfig
import com.pointradio.app.player.VuAudioMeterSink
import com.pointradio.app.ui.theme.BrassCream
import com.pointradio.app.ui.theme.CrimsonHighlight
import com.pointradio.app.ui.theme.CrimsonRed
import com.pointradio.app.ui.theme.DialInk
import com.pointradio.app.ui.theme.DialMutedInk
import com.pointradio.app.ui.theme.DialSubInk
import com.pointradio.app.ui.theme.SurfaceCard
import com.pointradio.app.ui.theme.SurfaceHeader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val ChassisGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF35322E), Color(0xFF22201D), Color(0xFF141210))
)

private val RackWellGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF0D0D0D), Color(0xFF151413))
)

private val DialLitBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFFFFF7DF), Color(0xFFEFE0B8), Color(0xFFBFA472))
)

private val DialIdleBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFFC6BBA3), Color(0xFFAD9F85), Color(0xFF887D67))
)

@Composable
fun PointRadioTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceHeader)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF141414))
                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.point_radio_vinyl),
                contentDescription = "Point-Radio Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = "POINT-RADIO",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = "ΘΕΣΣΑΛΟΝΙΚΗ · 24 ΩΡΕΣ",
                color = Color(0xFFA3A3A3),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp
            )
        }
    }
}

@Composable
fun VintageReceiverBanner(
    isRefreshing: Boolean,
    onRefreshClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(RackWellGradient)
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(ChassisGradient)
                    .border(1.dp, Color(0xFF0A0908), RoundedCornerShape(11.dp))
                    .padding(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DialLitBrush)
                        .border(1.dp, Color.Black.copy(alpha = 0.82f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JewelPilotLed(active = true, color = CrimsonHighlight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "WE ARE ON-AIR · 24 ΩΡΕΣ",
                            color = Color(0xFFA60710),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                    }
                    Text(
                        text = "ΙΝΤΕΡΝΕΤΙΚΟ ΡΑΔΙΟΦΩΝΟ ΘΕΣΣΑΛΟΝΙΚΗΣ",
                        color = DialInk,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 23.sp
                    )
                    Text(
                        text = "Η καλύτερη μουσική παίζεται εδώ με τραγούδια που ευχάριστα ξανακούγονται.",
                        color = DialSubInk,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChassisGradient)
                            .border(1.dp, Color(0xFF0A0908), RoundedCornerShape(8.dp))
                            .clickable(enabled = !isRefreshing, onClick = onRefreshClick)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Ανανέωση Τίτλων",
                            tint = BrassCream,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRefreshing) "ΑΝΑΝΕΩΣΗ…" else "ΑΝΑΝΕΩΣΗ ΤΙΤΛΩΝ",
                            color = BrassCream,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SpotlightCard(
    station: StationConfig,
    meta: NowPlayingData?,
    isPlaying: Boolean,
    isConnecting: Boolean
) {
    val activeNow = isPlaying || isConnecting
    val displayTitle = meta?.title?.takeIf { it.isNotBlank() } ?: station.stationName
    val displayArtist = meta?.artist?.takeIf { it.isNotBlank() } ?: station.subtitle
    val artUrl = meta?.artUrl?.takeIf { it.startsWith("http") }
        ?: station.fallbackArtUrl.takeIf { it.startsWith("http") }

    val infiniteTransition = rememberInfiniteTransition(label = "vinylSpin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinylAngle"
    )
    val effectiveAngle = if (isPlaying) spinAngle else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(RackWellGradient)
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(ChassisGradient)
                    .border(1.dp, Color(0xFF0A0908), RoundedCornerShape(11.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cover art or Spinning Vinyl Disc (spins only when playing)
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0E0D0C))
                        .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(10.dp))
                        .padding(5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!artUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(artUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = displayTitle,
                            contentScale = ContentScale.Crop,
                            error = painterResource(id = R.drawable.point_radio_vinyl),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(7.dp))
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.point_radio_vinyl),
                            contentDescription = displayTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .rotate(effectiveAngle)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Warm Backlit Receiver Dial Window
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activeNow) DialLitBrush else DialIdleBrush)
                        .border(1.dp, Color.Black.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            JewelPilotLed(
                                active = activeNow,
                                color = Color(station.accentColorHex)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = station.stationName.uppercase(),
                                color = DialInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (meta?.listeners != null) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = null,
                                    tint = DialSubInk,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${meta.listeners}",
                                    color = DialSubInk,
                                    fontSize = 10.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = when {
                                    isConnecting -> "CONNECTING"
                                    isPlaying -> "ON AIR"
                                    else -> "STANDBY"
                                },
                                color = if (activeNow) CrimsonRed else DialMutedInk,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    Text(
                        text = displayTitle.uppercase(),
                        color = DialInk,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .basicMarquee(iterations = Int.MAX_VALUE)
                    )

                    Text(
                        text = displayArtist,
                        color = DialSubInk,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AnalogVuMeterRack(
    isPlaying: Boolean,
    isMuted: Boolean,
    accentColor: Color
) {
    var needleL by remember { mutableFloatStateOf(0f) }
    var needleR by remember { mutableFloatStateOf(0f) }
    var ledGlow by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, isMuted) {
        while (true) {
            withFrameNanos {
                val targetL = if (isPlaying && !isMuted) VuAudioMeterSink.leftLevel else 0f
                val targetR = if (isPlaying && !isMuted) VuAudioMeterSink.rightLevel else 0f
                needleL += (targetL - needleL) * if (targetL > needleL) 0.28f else 0.11f
                needleR += (targetR - needleR) * if (targetR > needleR) 0.28f else 0.11f

                val peakOverZero = max(needleL, needleR) >= 0.74f
                val flash = isPlaying && !isMuted &&
                    (VuAudioMeterSink.isBassHit || peakOverZero || VuAudioMeterSink.peakTransient >= 0.74f)
                ledGlow = if (flash) 1f else max(0f, ledGlow - 0.14f)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ANALOG VU METER · L / R",
                color = Color(0xFFA3A3A3),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
            Text(
                text = if (isPlaying) "LIVE STEREO" else "STANDBY",
                color = if (isPlaying) accentColor else Color(0xFFA3A3A3),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(RackWellGradient)
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VuDialFrame(
                level = needleL,
                channel = "L",
                isLit = isPlaying,
                modifier = Modifier.weight(1f)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 2.dp)
            ) {
                Text(
                    text = "PEAK",
                    color = Color(0xFF737373),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF3C3935), Color(0xFF0D0C0B)))
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (ledGlow > 0.05f) {
                                    Brush.radialGradient(
                                        listOf(Color(0xFFFF9EA3), Color(0xFFFF1E27), Color(0xFF8F060C))
                                    )
                                } else {
                                    Brush.radialGradient(
                                        listOf(Color(0xFF6D262B), Color(0xFF3A0C0F), Color(0xFF1C0507))
                                    )
                                }
                            )
                    )
                }
                Text(
                    text = "BASS",
                    color = Color(0xFF737373),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            VuDialFrame(
                level = needleR,
                channel = "R",
                isLit = isPlaying,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun VuDialFrame(
    level: Float,
    channel: String,
    isLit: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ChassisGradient)
            .border(1.dp, Color(0xFF0A0908), RoundedCornerShape(8.dp))
            .padding(4.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.55f)
                .clip(RoundedCornerShape(6.dp))
        ) {
            val w = size.width
            val h = size.height
            val pad = max(4f, min(w, h) * 0.06f)
            val dialW = max(10f, w - pad * 2f)
            val dialH = max(10f, h - pad * 2f)
            val cx = w * 0.5f
            val radius = min(dialW * 0.54f, dialH * 0.92f)
            val cy = pad + dialH * 0.28f + radius

            val dialRectPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = pad,
                        top = pad,
                        right = pad + dialW,
                        bottom = pad + dialH,
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                )
            }

            clipPath(dialRectPath) {
                drawRect(
                    brush = if (isLit) DialLitBrush else DialIdleBrush,
                    topLeft = Offset(pad, pad),
                    size = Size(dialW, dialH)
                )

                val minAng = -0.76f
                val maxAng = 0.76f
                val zeroT = 0.74f
                val toRad = { t: Float -> (-PI / 2.0 + minAng + t * (maxAng - minAng)).toFloat() }

                val arcLeft = cx - radius
                val arcTop = cy - radius
                val arcSize = Size(radius * 2f, radius * 2f)

                val degStart = Math.toDegrees(toRad(0f).toDouble()).toFloat()
                val degZero = Math.toDegrees(toRad(zeroT).toDouble()).toFloat()
                val degEnd = Math.toDegrees(toRad(1f).toDouble()).toFloat()

                drawArc(
                    color = DialInk,
                    startAngle = degStart,
                    sweepAngle = degZero - degStart,
                    useCenter = false,
                    topLeft = Offset(arcLeft, arcTop),
                    size = arcSize,
                    style = Stroke(width = 3f)
                )
                drawArc(
                    color = CrimsonRed,
                    startAngle = degZero,
                    sweepAngle = degEnd - degZero,
                    useCenter = false,
                    topLeft = Offset(arcLeft, arcTop),
                    size = arcSize,
                    style = Stroke(width = 4.5f)
                )

                val tickTs = listOf(0f, 0.16f, 0.29f, 0.41f, 0.54f, 0.61f, 0.68f, 0.74f, 0.83f, 0.91f, 1f)
                for ((idx, t) in tickTs.withIndex()) {
                    val ang = toRad(t)
                    val major = idx in setOf(0, 1, 3, 4, 7, 10)
                    val innerR = radius - if (major) dialH * 0.11f else dialH * 0.07f
                    val outerR = radius + 2f
                    drawLine(
                        color = if (t >= 0.74f) CrimsonRed else DialInk,
                        start = Offset(cx + cos(ang) * innerR, cy + sin(ang) * innerR),
                        end = Offset(cx + cos(ang) * outerR, cy + sin(ang) * outerR),
                        strokeWidth = if (major) 2.5f else 1.5f
                    )
                }

                // Channel L/R corner tag
                val tagSize = min(w, h) * 0.2f
                val bx = if (channel == "L") pad + 5f else w - pad - 5f - tagSize
                val by = h - pad - 5f - tagSize
                drawRect(
                    color = DialInk,
                    topLeft = Offset(bx, by),
                    size = Size(tagSize, tagSize)
                )

                // Needle + cast shadow
                val clamped = level.coerceIn(0f, 1f)
                val nAng = toRad(clamped)
                val nLen = radius + dialH * 0.06f
                val tipX = cx + cos(nAng) * nLen
                val tipY = cy + sin(nAng) * nLen

                drawLine(
                    color = Color(0x55120C06),
                    start = Offset(cx + 3f, cy + 4f),
                    end = Offset(tipX + 3f, tipY + 4f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = DialInk,
                    start = Offset(cx, cy),
                    end = Offset(tipX, tipY),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = CrimsonRed,
                    start = Offset(cx + cos(nAng) * (nLen * 0.72f), cy + sin(nAng) * (nLen * 0.72f)),
                    end = Offset(tipX, tipY),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )

                // Pivot dome
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF736C63), Color(0xFF090807))),
                    radius = max(12f, dialH * 0.18f),
                    center = Offset(cx, pad + dialH + 2f)
                )
            }
        }
    }
}

@Composable
fun LiveChannelsRack(
    stations: List<StationConfig>,
    activeStationId: String,
    playingStationId: String?,
    isPlaying: Boolean,
    isConnecting: Boolean,
    volume: Int,
    isMuted: Boolean,
    nowPlayingMap: Map<String, NowPlayingData>,
    onTogglePlay: (StationConfig) -> Unit,
    onSelectStation: (String) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LIVE ΚΑΝΑΛΙΑ",
                color = Color(0xFFA3A3A3),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "ΕΠΙΛΕΞΤΕ ΣΤΑΘΜΟ",
                color = Color(0xFFA3A3A3),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(RackWellGradient)
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (station in stations) {
                val activeHere = playingStationId == station.id && (isPlaying || isConnecting)
                val selectedHere = activeStationId == station.id
                val meta = nowPlayingMap[station.id]
                val trackLine = if (meta != null && meta.title != station.stationName) {
                    if (meta.artist.isNotBlank() && meta.artist != "Live Broadcast") {
                        "${meta.artist} - ${meta.title}"
                    } else {
                        meta.title
                    }
                } else {
                    station.subtitle
                }

                ChannelDeckRow(
                    station = station,
                    trackLine = if (activeHere && isConnecting) "Σύνδεση stream…" else trackLine,
                    listeners = meta?.listeners,
                    isActive = activeHere,
                    isSelected = selectedHere,
                    volume = volume,
                    isMuted = isMuted,
                    onClickRow = { onSelectStation(station.id) },
                    onTogglePlay = { onTogglePlay(station) },
                    onVolumeChange = onVolumeChange,
                    onToggleMute = onToggleMute
                )
            }
        }
    }
}

@Composable
private fun ChannelDeckRow(
    station: StationConfig,
    trackLine: String,
    listeners: Int?,
    isActive: Boolean,
    isSelected: Boolean,
    volume: Int,
    isMuted: Boolean,
    onClickRow: () -> Unit,
    onTogglePlay: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit
) {
    val accent = Color(station.accentColorHex)
    val ring = Color(station.ringColorHex)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(ChassisGradient)
            .border(
                width = 1.dp,
                color = if (isSelected) Color(0xFF5D564B) else Color(0xFF0A0908),
                shape = RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClickRow)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Transport Button with Rotating Arc
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF0E0D0B))
                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                .clickable(onClick = onTogglePlay),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = if (isActive) ring else BrassCream.copy(alpha = 0.14f),
                    startAngle = -90f,
                    sweepAngle = if (isActive) 220f else 360f,
                    useCenter = false,
                    topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                    size = Size(size.width - 6.dp.toPx(), size.height - 6.dp.toPx()),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActive) {
                            Brush.radialGradient(listOf(Color(0xFFFFF4D6), Color(0xFFD8C394), Color(0xFF8F7B53)))
                        } else {
                            Brush.radialGradient(listOf(Color(0xFF5B554D), Color(0xFF2B2824), Color(0xFF121110)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = station.stationName,
                    tint = if (isActive) DialInk else BrassCream,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Analog Dial Window
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isActive) DialLitBrush else DialIdleBrush)
                .border(1.dp, Color.Black.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    JewelPilotLed(active = isActive, color = accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = station.stationName.uppercase(),
                        color = DialInk,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (listeners != null) {
                        Text(
                            text = "$listeners ακρ.",
                            color = DialSubInk,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = if (isActive) "ON AIR" else station.fallbackLabel,
                        color = if (isActive) CrimsonRed else DialMutedInk,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trackLine,
                    color = DialSubInk,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = if (isMuted || volume == 0) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Ένταση",
                        tint = DialInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Slider(
                    value = if (isMuted) 0f else volume.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..100f,
                    modifier = Modifier
                        .width(68.dp)
                        .height(22.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = DialInk,
                        activeTrackColor = DialInk,
                        inactiveTrackColor = DialInk.copy(alpha = 0.28f)
                    )
                )
            }
        }
    }
}

@Composable
fun JewelPilotLed(active: Boolean, color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(
                if (active) {
                    Brush.radialGradient(listOf(Color.White, color, Color(0xFF1A1816)))
                } else {
                    Brush.radialGradient(listOf(Color(0xFF5A5244), Color(0xFF2C2720), Color(0xFF171410)))
                }
            )
            .border(0.75.dp, Color.Black.copy(alpha = 0.7f), CircleShape)
    )
}
