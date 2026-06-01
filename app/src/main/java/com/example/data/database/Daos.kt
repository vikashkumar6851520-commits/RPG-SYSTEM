package com.example.data.database

import androidx.room.*
import com.example.data.model.UserStats
import com.example.data.model.Quest
import com.example.data.model.InventoryItem
import com.example.data.model.ReflectionLog
import kotlinx.coroutines.flow.Flow

@Dao
interface UserStatsDao {
    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun getUserStats(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStatsDirect(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserStats(stats: UserStats)
}

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests ORDER BY id DESC")
    fun getAllQuests(): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE dateCreated = :date ORDER BY id DESC")
    fun getQuestsForDate(date: String): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE dateCreated = :date AND isCompleted = 0 ORDER BY id DESC")
    fun getActiveQuestsForDate(date: String): Flow<List<Quest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: Quest)

    @Update
    suspend fun updateQuest(quest: Quest)

    @Delete
    suspend fun deleteQuest(quest: Quest)

    @Query("DELETE FROM quests WHERE category = 'Daily' AND dateCreated = :date")
    suspend fun deleteDailiesForDate(date: String)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items ORDER BY id DESC")
    fun getAllItems(): Flow<List<InventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: InventoryItem)

    @Update
    suspend fun updateItem(item: InventoryItem)

    @Delete
    suspend fun deleteItem(item: InventoryItem)
}

@Dao
interface ReflectionLogDao {
    @Query("SELECT * FROM reflection_logs ORDER BY id DESC")
    fun getAllLogs(): Flow<List<ReflectionLog>>

    @Query("SELECT * FROM reflection_logs ORDER BY id DESC")
    suspend fun getLogsDirect(): List<ReflectionLog>

    @Query("SELECT * FROM reflection_logs WHERE date = :date LIMIT 1")
    suspend fun getLogForDate(date: String): ReflectionLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ReflectionLog)
}
