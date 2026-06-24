package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val artist: String,
    val stationName: String,
    val type: String, // "song" or "station"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val programId: String,
    val programTitle: String,
    val dayOfWeek: String, // e.g. "Segunda", "Terça", etc.
    val timeSlot: String,  // e.g. "14:00 - 16:00"
    val stationName: String,
    val isEnabled: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "song_requests")
data class SongRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val songTitle: String,
    val artist: String = "",
    val stationName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
