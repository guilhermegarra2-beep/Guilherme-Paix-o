package com.example.data

import kotlinx.coroutines.flow.Flow

class RadioRepository(private val database: AppDatabase) {
    private val favoriteDao = database.favoriteDao()
    private val reminderDao = database.reminderDao()
    private val songRequestDao = database.songRequestDao()

    val allFavorites: Flow<List<Favorite>> = favoriteDao.getAllFavorites()
    val allReminders: Flow<List<Reminder>> = reminderDao.getAllReminders()
    val allRequests: Flow<List<SongRequest>> = songRequestDao.getAllRequests()

    fun getFavoritesByType(type: String): Flow<List<Favorite>> = favoriteDao.getFavoritesByType(type)

    suspend fun getFavoriteByTitle(title: String): Favorite? = favoriteDao.getFavoriteByTitle(title)

    suspend fun addFavorite(favorite: Favorite) = favoriteDao.insertFavorite(favorite)

    suspend fun removeFavoriteById(id: Int) = favoriteDao.deleteFavoriteById(id)

    suspend fun removeFavoriteByTitle(title: String) = favoriteDao.deleteFavoriteByTitle(title)

    suspend fun getReminderByProgramId(programId: String): Reminder? = reminderDao.getReminderByProgramId(programId)

    suspend fun addReminder(reminder: Reminder) = reminderDao.insertReminder(reminder)

    suspend fun removeReminderByProgramId(programId: String) = reminderDao.deleteReminderByProgramId(programId)

    suspend fun addRequest(request: SongRequest) = songRequestDao.insertRequest(request)

    suspend fun removeRequestById(id: Int) = songRequestDao.deleteRequestById(id)
}
