package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<Favorite>>

    @Query("SELECT * FROM favorites WHERE type = :type ORDER BY timestamp DESC")
    fun getFavoritesByType(type: String): Flow<List<Favorite>>

    @Query("SELECT * FROM favorites WHERE title = :title LIMIT 1")
    suspend fun getFavoriteByTitle(title: String): Favorite?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavoriteById(id: Int)

    @Query("DELETE FROM favorites WHERE title = :title")
    suspend fun deleteFavoriteByTitle(title: String)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY timestamp DESC")
    fun getAllReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE programId = :programId LIMIT 1")
    suspend fun getReminderByProgramId(programId: String): Reminder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE programId = :programId")
    suspend fun deleteReminderByProgramId(programId: String)
}

@Dao
interface SongRequestDao {
    @Query("SELECT * FROM song_requests ORDER BY timestamp DESC")
    fun getAllRequests(): Flow<List<SongRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: SongRequest)

    @Query("DELETE FROM song_requests WHERE id = :id")
    suspend fun deleteRequestById(id: Int)
}
