package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorite_teams")
data class FavoriteTeam(
    @PrimaryKey val id: String,
    val name: String,
    val isFavorite: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val author: String,
    val role: String, // "user", "fan", "AI"
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val matchId: String,
    val language: String = "en"
)

@Dao
interface SportsDao {
    @Query("SELECT * FROM favorite_teams")
    fun getFavoriteTeams(): Flow<List<FavoriteTeam>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteTeam(team: FavoriteTeam)

    @Query("UPDATE favorite_teams SET isFavorite = :isFav WHERE id = :teamId")
    suspend fun updateFavoriteStatus(teamId: String, isFav: Boolean)

    @Query("SELECT * FROM chat_messages WHERE matchId = :matchId ORDER BY timestamp ASC")
    fun getChatMessages(matchId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages WHERE matchId = :matchId")
    suspend fun clearChatByMatch(matchId: String)
}
