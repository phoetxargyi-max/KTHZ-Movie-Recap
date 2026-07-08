package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movie_recaps")
    fun getAllRecaps(): Flow<List<MovieRecap>>

    @Query("SELECT * FROM movie_recaps WHERE id = :id")
    fun getRecapById(id: String): Flow<MovieRecap?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRecaps(recaps: List<MovieRecap>)

    @Update
    suspend fun updateRecap(recap: MovieRecap)

    @Query("SELECT * FROM chat_histories WHERE movieId = :movieId ORDER BY timestamp ASC")
    fun getChatHistory(movieId: String): Flow<List<ChatHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(chat: ChatHistory)

    @Query("DELETE FROM chat_histories WHERE movieId = :movieId")
    suspend fun clearChatHistory(movieId: String)
}
