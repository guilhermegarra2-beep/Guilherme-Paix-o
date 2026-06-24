package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.Favorite
import com.example.data.RadioProgram
import com.example.data.RadioStation
import com.example.player.RadioPlayer
import kotlinx.coroutines.launch
import kotlin.math.sin

// Theme Custom Colors for Midnight Synthwave
val MidnightBg = Color(0xFF0C101B)
val MidnightCard = Color(0xFF161C2C)
val NeonPurple = Color(0xFF9C27B0)
val NeonCyan = Color(0xFF00E5FF)
val ElectricBlue = Color(0xFF2979FF)
val HotPink = Color(0xFFFF4081)
val SoftWhite = Color(0xFFECEFF1)
val TextMuted = Color(0xFF90A4AE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadioAppScreen(viewModel: RadioViewModel) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf("player") }
    
    val currentStation by viewModel.currentStation.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val volume by viewModel.volume.collectAsStateWithLifecycle()
    val sleepMinutesLeft by viewModel.sleepMinutesLeft.collectAsStateWithLifecycle()
    
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val requests by viewModel.myRequests.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NeonPurple, NeonCyan)))
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Radio,
                                contentDescription = "Radio Icon",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Rádio Web Colares",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    if (playerState == RadioPlayer.PlayerState.PLAYING) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Green)
                            )
                            Text(
                                text = "AO VIVO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Green
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightBg,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MidnightBg,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == "player",
                    onClick = { currentTab = "player" },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Player") },
                    label = { Text("Player", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonCyan,
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonPurple.copy(alpha = 0.3f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("tab_player")
                )
                NavigationBarItem(
                    selected = currentTab == "schedule",
                    onClick = { currentTab = "schedule" },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Programação") },
                    label = { Text("Programação", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonCyan,
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonPurple.copy(alpha = 0.3f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("tab_schedule")
                )
                NavigationBarItem(
                    selected = currentTab == "interactions",
                    onClick = { currentTab = "interactions" },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Interações") },
                    label = { Text("Interações", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonCyan,
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonPurple.copy(alpha = 0.3f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("tab_interactions")
                )
                NavigationBarItem(
                    selected = currentTab == "ai_chat",
                    onClick = { currentTab = "ai_chat" },
                    icon = { Icon(Icons.Default.Forum, contentDescription = "Locutor IA") },
                    label = { Text("Locutor IA", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonCyan,
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonPurple.copy(alpha = 0.3f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("tab_ai_chat")
                )
            }
        },
        containerColor = MidnightBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MidnightBg)
        ) {
            when (currentTab) {
                "player" -> PlayerTabScreen(
                    viewModel = viewModel,
                    currentStation = currentStation,
                    playerState = playerState,
                    volume = volume,
                    sleepMinutesLeft = sleepMinutesLeft,
                    favorites = favorites
                )
                "schedule" -> ScheduleTabScreen(
                    viewModel = viewModel,
                    reminders = reminders
                )
                "interactions" -> InteractionsTabScreen(
                    viewModel = viewModel,
                    favorites = favorites,
                    requests = requests
                )
                "ai_chat" -> AiChatTabScreen(
                    viewModel = viewModel,
                    currentStation = currentStation
                )
            }
        }
    }
}

// ==================== PLAYER TAB ====================
@Composable
fun PlayerTabScreen(
    viewModel: RadioViewModel,
    currentStation: RadioStation,
    playerState: RadioPlayer.PlayerState,
    volume: Float,
    sleepMinutesLeft: Int,
    favorites: List<Favorite>
) {
    val context = LocalContext.current
    val isStationFavorited = favorites.any { it.title == currentStation.name && it.type == "station" }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Station Selector horizontal strip
        item {
            Text(
                text = "Escolha sua Frequência",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeonCyan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                textAlign = TextAlign.Start
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                viewModel.stations.forEach { station ->
                    val isSelected = station.id == currentStation.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) NeonPurple.copy(alpha = 0.25f) else MidnightCard)
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) NeonCyan else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.selectStation(station) }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.VolumeUp else Icons.Default.Radio,
                                contentDescription = null,
                                tint = if (isSelected) NeonCyan else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = station.name.substringBefore(" FM").substringBefore(" Radio"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Active Player Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = MidnightCard),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Album Cover Image Box
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MidnightBg)
                    ) {
                        AsyncImage(
                            model = currentStation.imageUrl,
                            contentDescription = currentStation.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Title & Description
                    Text(
                        text = currentStation.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = currentStation.genre,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = NeonCyan,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = currentStation.description,
                        fontSize = 12.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Canvas Visualizer Waveform
                    LiveVisualizer(
                        isPlaying = playerState == RadioPlayer.PlayerState.PLAYING,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Player Primary Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Favorite Heart
                        IconButton(
                            onClick = {
                                viewModel.toggleFavoriteCurrentStation()
                                val msg = if (isStationFavorited) "Removido dos favoritos!" else "Estação favoritada!"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isStationFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favoritar",
                                tint = if (isStationFavorited) HotPink else TextMuted,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        // Big Play / Pause Circle
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NeonPurple, NeonCyan)))
                                .clickable { viewModel.togglePlayPause() }
                                .testTag("play_pause_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (playerState == RadioPlayer.PlayerState.LOADING) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (playerState == RadioPlayer.PlayerState.PLAYING) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }

                        // Share Button
                        IconButton(onClick = {
                            val shareIntent = android.content.Intent().apply {
                                action = android.content.Intent.ACTION_SEND
                                putExtra(android.content.Intent.EXTRA_TEXT, "Estou ouvindo a ${currentStation.name} no Rádio Web Colares! Sintonize também!")
                                type = "text/plain"
                            }
                            context.startActivity(android.content.Intent.createChooser(shareIntent, "Compartilhar Estação"))
                        }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Compartilhar",
                                tint = TextMuted,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }

        // Volume & Sleep Timer Actions Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MidnightCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Volume Control Slider
                    Text(
                        text = "Controle de Volume",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (volume < 0.1f) Icons.Default.VolumeMute else Icons.Default.VolumeDown,
                            contentDescription = null,
                            tint = TextMuted
                        )
                        Slider(
                            value = volume,
                            onValueChange = { viewModel.setVolume(it) },
                            colors = SliderDefaults.colors(
                                thumbColor = NeonCyan,
                                activeTrackColor = NeonCyan,
                                inactiveTrackColor = MidnightBg
                            ),
                            modifier = Modifier.weight(1.0f)
                        )
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = TextMuted
                        )
                    }

                    Divider(color = MidnightBg, thickness = 1.dp)

                    // Sleep Timer Section
                    Column {
                        Text(
                            text = "Timer para Dormir (Sleep Timer)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (sleepMinutesLeft > 0) {
                            Text(
                                text = "A rádio desligará automaticamente em: $sleepMinutesLeft minutos.",
                                fontSize = 12.sp,
                                color = NeonCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = "Nenhum timer ativo no momento.",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Pair("Off", 0),
                                Pair("15 min", 15),
                                Pair("30 min", 30),
                                Pair("60 min", 60)
                            ).forEach { (label, minutes) ->
                                val isActive = (sleepMinutesLeft == minutes && minutes > 0) || (sleepMinutesLeft == 0 && minutes == 0)
                                AssistChip(
                                    onClick = {
                                        viewModel.setSleepTimer(minutes)
                                        val toastMsg = if (minutes > 0) "Desligamento automático definido para $minutes minutos!" else "Sleep Timer desligado!"
                                        Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                                    },
                                    label = { Text(label, fontSize = 11.sp) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = if (isActive) NeonPurple else MidnightBg,
                                        labelColor = if (isActive) Color.White else TextMuted
                                    ),
                                    border = if (isActive) BorderStroke(1.dp, NeonCyan) else null,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Visualizer Canvas Drawing
@Composable
fun LiveVisualizer(isPlaying: Boolean, modifier: Modifier = Modifier) {
    val phaseAnim = rememberInfiniteTransition(label = "wave_phase")
    val phase by phaseAnim.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerY = height / 2f
        val maxAmplitude = if (isPlaying) height * 0.45f else 2f // flatline if paused

        // Draw 3 layers of waves for rich visual texture
        drawWave(
            width = width,
            centerY = centerY,
            amplitude = maxAmplitude,
            frequency = 3f,
            phase = phase,
            color = NeonPurple.copy(alpha = 0.5f),
            strokeWidth = 3.dp.toPx()
        )
        drawWave(
            width = width,
            centerY = centerY,
            amplitude = maxAmplitude * 0.8f,
            frequency = 5f,
            phase = phase + 1.5f,
            color = NeonCyan.copy(alpha = 0.6f),
            strokeWidth = 2.5.dp.toPx()
        )
        drawWave(
            width = width,
            centerY = centerY,
            amplitude = maxAmplitude * 0.6f,
            frequency = 2f,
            phase = phase - 1f,
            color = ElectricBlue.copy(alpha = 0.7f),
            strokeWidth = 2.dp.toPx()
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWave(
    width: Float,
    centerY: Float,
    amplitude: Float,
    frequency: Float,
    phase: Float,
    color: Color,
    strokeWidth: Float
) {
    val path = Path()
    path.moveTo(0f, centerY)

    val pointsCount = 100
    for (i in 0..pointsCount) {
        val x = (i.toFloat() / pointsCount) * width
        // Apply sinusoidal equation with a window multiplier to fade edges gracefully
        val normalizedX = i.toFloat() / pointsCount
        val edgeFadeMultiplier = sin(normalizedX * Math.PI).toFloat()
        
        val angle = (normalizedX * frequency * 2 * Math.PI).toFloat() + phase
        val y = centerY + sin(angle) * amplitude * edgeFadeMultiplier
        path.lineTo(x, y)
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth)
    )
}

// ==================== SCHEDULE TAB ====================
@Composable
fun ScheduleTabScreen(
    viewModel: RadioViewModel,
    reminders: List<com.example.data.Reminder>
) {
    val context = LocalContext.current
    var selectedDay by remember { mutableStateOf("Segunda") }
    val days = listOf("Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo")
    
    val filteredPrograms = remember(selectedDay) {
        com.example.data.RadioData.programs.filter { it.dayOfWeek == selectedDay }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Grade de Programação",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Custom Days Horizontal Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.take(4).forEach { day ->
                DayChip(
                    day = day,
                    isSelected = selectedDay == day,
                    onClick = { selectedDay = day }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.drop(4).forEach { day ->
                DayChip(
                    day = day,
                    isSelected = selectedDay == day,
                    onClick = { selectedDay = day }
                )
            }
        }

        Divider(color = MidnightCard, thickness = 1.dp)

        // Programs List
        if (filteredPrograms.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nenhum programa cadastrado para este dia.",
                    fontSize = 14.sp,
                    color = TextMuted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredPrograms) { program ->
                    val isReminderSet = reminders.any { it.programId == program.id }
                    val stationName = viewModel.stations.firstOrNull { it.id == program.stationId }?.name ?: "Rádio Web Colares"
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(2.dp, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MidnightCard)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1.0f)) {
                                Text(
                                    text = program.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Apresentador: ${program.host}",
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                                Text(
                                    text = "Horário: ${program.timeSlot}",
                                    fontSize = 12.sp,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Canal: $stationName",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                            
                            IconButton(
                                onClick = {
                                    viewModel.toggleProgramReminder(program)
                                    val toastMsg = if (isReminderSet) "Lembrete cancelado!" else "Lembrete ativado! Notificaremos você quando começar."
                                    Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("reminder_button_${program.id}")
                            ) {
                                Icon(
                                    imageVector = if (isReminderSet) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                    contentDescription = "Definir Lembrete",
                                    tint = if (isReminderSet) NeonCyan else TextMuted,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DayChip(day: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) NeonPurple else MidnightCard)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("day_chip_$day"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) Color.White else TextMuted
        )
    }
}

// ==================== INTERACTIONS & FAVORITES TAB ====================
@Composable
fun InteractionsTabScreen(
    viewModel: RadioViewModel,
    favorites: List<Favorite>,
    requests: List<com.example.data.SongRequest>
) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableStateOf("request") } // "request", "favorites", "requests_sent"
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Horizontal Switch bar for Interactions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Pair("request", "Pedir Música"),
                Pair("favorites", "Favoritos"),
                Pair("requests_sent", "Pedidos")
            ).forEach { (key, label) ->
                val isActive = activeSubTab == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isActive) NeonPurple else MidnightCard)
                        .clickable { activeSubTab = key }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) Color.White else TextMuted
                    )
                }
            }
        }

        Divider(color = MidnightCard, thickness = 1.dp)

        Box(modifier = Modifier.weight(1f)) {
            when (activeSubTab) {
                "request" -> RequestSongFormScreen(viewModel)
                "favorites" -> FavoritesScreen(viewModel, favorites)
                "requests_sent" -> RequestsHistoryScreen(viewModel, requests)
            }
        }
    }
}

// 1. Song Request Form
@Composable
fun RequestSongFormScreen(viewModel: RadioViewModel) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    
    var senderName by remember { mutableStateOf("") }
    var songTitle by remember { mutableStateOf("") }
    var artistName by remember { mutableStateOf("") }
    var messageText by remember { mutableStateOf("") }
    
    val isSending by viewModel.isSendingRequest.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MidnightCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Mande seu recado para o DJ!",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            OutlinedTextField(
                value = senderName,
                onValueChange = { senderName = it },
                label = { Text("Seu Nome") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("request_input_name"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = MidnightBg,
                    focusedLabelColor = NeonCyan,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            OutlinedTextField(
                value = songTitle,
                onValueChange = { songTitle = it },
                label = { Text("Nome da Música / Banda") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("request_input_song"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = MidnightBg,
                    focusedLabelColor = NeonCyan,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                label = { Text("Sua Mensagem ou Dedicatória") },
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .testTag("request_input_message"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = MidnightBg,
                    focusedLabelColor = NeonCyan,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (senderName.isBlank() || songTitle.isBlank()) {
                        Toast.makeText(context, "Por favor, preencha o Nome e a Música!", Toast.LENGTH_SHORT).show()
                    } else {
                        keyboardController?.hide()
                        viewModel.submitSongRequest(senderName, songTitle, messageText)
                        Toast.makeText(context, "Pedido enviado com sucesso para o DJ!", Toast.LENGTH_LONG).show()
                        // Reset fields
                        senderName = ""
                        songTitle = ""
                        messageText = ""
                    }
                },
                enabled = !isSending,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("request_submit_button")
            ) {
                if (isSending) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "Enviar Pedido",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// 2. Favorites List Screen
@Composable
fun FavoritesScreen(viewModel: RadioViewModel, favorites: List<Favorite>) {
    val context = LocalContext.current
    
    if (favorites.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Nenhum favorito salvo ainda.",
                    fontSize = 14.sp,
                    color = TextMuted
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(favorites) { fav ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MidnightCard)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (fav.type == "station") NeonCyan.copy(alpha = 0.2f) else HotPink.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (fav.type == "station") "Estação" else "Música",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (fav.type == "station") NeonCyan else HotPink
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = fav.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = fav.artist,
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            Text(
                                text = "Sintonizado via: ${fav.stationName}",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }

                        Row {
                            if (fav.type == "station") {
                                val stationObj = viewModel.stations.firstOrNull { it.name == fav.title }
                                if (stationObj != null) {
                                    IconButton(onClick = {
                                        viewModel.selectStation(stationObj)
                                        viewModel.playCurrentStation()
                                        Toast.makeText(context, "Sintonizando ${stationObj.name}!", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Tocar Estação",
                                            tint = NeonCyan
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = {
                                    viewModel.removeFavorite(fav.id)
                                    Toast.makeText(context, "Removido dos favoritos!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("delete_favorite_${fav.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Deletar",
                                    tint = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. Requests sent history list screen
@Composable
fun RequestsHistoryScreen(viewModel: RadioViewModel, requests: List<com.example.data.SongRequest>) {
    if (requests.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Histórico de pedidos vazio.",
                fontSize = 14.sp,
                color = TextMuted
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(requests) { req ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MidnightCard)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Para: ${req.stationName}",
                                fontSize = 11.sp,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { viewModel.removeRequest(req.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Limpar",
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Música: ${req.songTitle}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (req.message.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"${req.message}\"",
                                fontSize = 12.sp,
                                color = TextMuted,
                                style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Enviado por: ${req.senderName}",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}


// ==================== AI CHAT TAB ====================
@Composable
fun AiChatTabScreen(
    viewModel: RadioViewModel,
    currentStation: RadioStation
) {
    val messages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Automatically scroll to bottom on new messages
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // AI Host Bio Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightCard)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NeonPurple),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DJ Conectado (Locutor IA)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Pergunte curiosidades, peça bandas ou piadas!",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
                IconButton(onClick = { viewModel.clearAiChat() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Limpar Conversa",
                        tint = TextMuted
                    )
                }
            }
        }

        Divider(color = MidnightCard, thickness = 1.dp)

        // Chat History LazyColumn
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { message ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
                ) {
                    if (!message.isUser) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Bottom)
                                .padding(end = 6.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(NeonPurple.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (message.isUser) 16.dp else 4.dp,
                                    bottomEnd = if (message.isUser) 4.dp else 16.dp
                                )
                            )
                            .background(if (message.isUser) NeonPurple else MidnightCard)
                            .border(
                                width = 1.dp,
                                color = if (message.isUser) Color.Transparent else MidnightBg,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Column {
                            if (!message.isUser) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                ) {
                                    Text(
                                        text = "DJ Conectado",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(NeonCyan.copy(alpha = 0.15f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "IA",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NeonCyan
                                        )
                                    }
                                }
                            }
                            Text(
                                text = message.text,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Bouncing Dots / Typing indicators
            if (isAiLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Bottom)
                                .padding(end = 6.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(NeonPurple.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightCard),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("O locutor está digitando", fontSize = 12.sp, color = TextMuted)
                                AnimatedDots()
                            }
                        }
                    }
                }
            }
        }

        // Quick Suggestion Prompt Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val suggestions = listOf(
                "Me indica uma banda?",
                "Me conta uma piada de rádio",
                "Quais são as curiosidades da música?"
            )
            LazyColumn(modifier = Modifier.height(32.dp).fillMaxWidth()) {
                // Horizontal scroll row of Assist Chips
            }
            // For simple layout draw scrollable chips row using Box or clean horizontal layout
        }
        
        // Custom horizontal sug chips list
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "Me conta uma piada!",
                "Dica de banda lofi?",
                "Curiosidade de MPB"
            ).forEach { prompt ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MidnightCard)
                        .clickable { viewModel.sendChatMessage(prompt) }
                        .padding(vertical = 6.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = prompt,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = NeonCyan,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Mande um alô para o DJ...", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier
                    .weight(1.0f)
                    .testTag("ai_chat_input"),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendChatMessage(inputText)
                        inputText = ""
                        keyboardController?.hide()
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = MidnightCard,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = NeonCyan,
                    unfocusedLabelColor = TextMuted,
                    focusedContainerColor = MidnightCard,
                    unfocusedContainerColor = MidnightCard
                )
            )

            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendChatMessage(inputText)
                        inputText = ""
                        keyboardController?.hide()
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(NeonPurple, NeonCyan)))
                    .testTag("ai_chat_send"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Enviar",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// Bouncing Typing dots implementation
@Composable
fun AnimatedDots() {
    val transition = rememberInfiniteTransition(label = "dots")
    val dotCount = 3
    val dotPositions = List(dotCount) { index ->
        transition.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(index * 150)
            ),
            label = "dot_$index"
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        dotPositions.forEach { position ->
            Box(
                modifier = Modifier
                    .offset(y = position.value.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(NeonCyan)
            )
        }
    }
}
