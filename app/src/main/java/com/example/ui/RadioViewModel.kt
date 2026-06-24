package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.player.RadioPlayer
import com.example.api.GeminiClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import android.util.Log

class RadioViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = RadioRepository(database)
    
    // Player
    private val player = RadioPlayer(application)
    
    // Stations and selected station
    val stations = RadioData.stations
    private val _currentStation = MutableStateFlow(stations.first())
    val currentStation = _currentStation.asStateFlow()
    
    private val _playerState = MutableStateFlow(RadioPlayer.PlayerState.IDLE)
    val playerState = _playerState.asStateFlow()
    
    private val _volume = MutableStateFlow(0.8f)
    val volume = _volume.asStateFlow()

    // Sleep Timer (Minutes left, 0 if inactive)
    private val _sleepMinutesLeft = MutableStateFlow(0)
    val sleepMinutesLeft = _sleepMinutesLeft.asStateFlow()
    
    // DB flows
    val favorites: StateFlow<List<Favorite>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val reminders: StateFlow<List<Reminder>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val myRequests: StateFlow<List<SongRequest>> = repository.allRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state for Interaction Tab
    private val _isSendingRequest = MutableStateFlow(false)
    val isSendingRequest = _isSendingRequest.asStateFlow()
    
    // AI Chat state
    private val geminiClient = GeminiClient()
    private val _aiChatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage(
            text = "E aí sintonizado! Eu sou o Locutor Colares, o seu locutor virtual inteligente. Quer saber curiosidades sobre a Rádio Web Colares, pedir recomendações de músicas ou bater um papo super animado sobre rádio? Manda bala!",
            isUser = false
        )
    ))
    val aiChatMessages = _aiChatMessages.asStateFlow()
    
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading = _isAiLoading.asStateFlow()

    init {
        player.onStateChange = { newState ->
            _playerState.value = newState
        }
        
        // Start monitoring sleep timer
        startSleepTimerJob()
    }
    
    fun selectStation(station: RadioStation) {
        _currentStation.value = station
        if (playerState.value == RadioPlayer.PlayerState.PLAYING || playerState.value == RadioPlayer.PlayerState.LOADING) {
            playCurrentStation()
        }
    }
    
    fun togglePlayPause() {
        when (playerState.value) {
            RadioPlayer.PlayerState.PLAYING -> player.pause()
            RadioPlayer.PlayerState.PAUSED -> player.resume()
            else -> playCurrentStation()
        }
    }
    
    fun playCurrentStation() {
        player.play(currentStation.value.streamUrl)
        player.setVolume(volume.value)
    }
    
    fun stopPlayer() {
        player.stop()
    }
    
    fun setVolume(vol: Float) {
        _volume.value = vol
        player.setVolume(vol)
    }

    // Sleep Timer
    private fun startSleepTimerJob() {
        viewModelScope.launch {
            while (true) {
                delay(60000) // check every minute
                if (_sleepMinutesLeft.value > 0) {
                    _sleepMinutesLeft.value -= 1
                    if (_sleepMinutesLeft.value == 0) {
                        player.stop()
                    }
                }
            }
        }
    }
    
    fun setSleepTimer(minutes: Int) {
        _sleepMinutesLeft.value = minutes
    }
    
    // Database Favorites
    fun toggleFavoriteCurrentStation() {
        viewModelScope.launch {
            val station = currentStation.value
            val existing = repository.getFavoriteByTitle(station.name)
            if (existing != null) {
                repository.removeFavoriteById(existing.id)
            } else {
                repository.addFavorite(
                    Favorite(
                        title = station.name,
                        artist = station.genre,
                        stationName = station.name,
                        type = "station"
                    )
                )
            }
        }
    }
    
    fun addCurrentSongToFavorites(songTitle: String, artistName: String) {
        viewModelScope.launch {
            repository.addFavorite(
                Favorite(
                    title = songTitle,
                    artist = artistName,
                    stationName = currentStation.value.name,
                    type = "song"
                )
            )
        }
    }
    
    fun removeFavorite(id: Int) {
        viewModelScope.launch {
            repository.removeFavoriteById(id)
        }
    }

    // Program Reminders
    fun toggleProgramReminder(program: RadioProgram) {
        viewModelScope.launch {
            val existing = repository.getReminderByProgramId(program.id)
            if (existing != null) {
                repository.removeReminderByProgramId(program.id)
            } else {
                repository.addReminder(
                    Reminder(
                        programId = program.id,
                        programTitle = program.title,
                        dayOfWeek = program.dayOfWeek,
                        timeSlot = program.timeSlot,
                        stationName = stations.firstOrNull { it.id == program.stationId }?.name ?: "Rádio Web Colares"
                    )
                )
            }
        }
    }

    // Submit Song Request (Feedback tab)
    fun submitSongRequest(senderName: String, songTitle: String, message: String) {
        viewModelScope.launch {
            _isSendingRequest.value = true
            // Simulate network delay for submission to a mock server
            delay(1500)
            
            // Save to local database list as a history record!
            repository.addRequest(
                SongRequest(
                    senderName = senderName,
                    songTitle = songTitle,
                    stationName = currentStation.value.name,
                    message = message
                )
            )
            _isSendingRequest.value = false
        }
    }
    
    fun removeRequest(id: Int) {
        viewModelScope.launch {
            repository.removeRequestById(id)
        }
    }

    // AI Locutor Chat Interaction
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        
        val userMsg = ChatMessage(text = text, isUser = true)
        _aiChatMessages.value = _aiChatMessages.value + userMsg
        
        viewModelScope.launch {
            _isAiLoading.value = true
            val aiResponse = geminiClient.askAiHost(text, currentStation.value.name)
            val aiMsg = ChatMessage(text = aiResponse, isUser = false)
            _aiChatMessages.value = _aiChatMessages.value + aiMsg
            _isAiLoading.value = false
        }
    }
    
    fun clearAiChat() {
        _aiChatMessages.value = listOf(
            ChatMessage(
                text = "Chat limpo sintonizados! Do que vocês querem falar agora?",
                isUser = false
            )
        )
    }

    override fun onCleared() {
        super.onCleared()
        player.stop()
    }
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
