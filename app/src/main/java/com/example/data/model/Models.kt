package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val name: String = "Sovereign Player",
    val rank: String = "Iron", // Iron, Bronze, Silver, Gold, Elite, Master, Monarch
    val customClass: String = "Novice", // Assassin, Mage, Warrior, Architect, etc.
    val title: String = "Slayer of Sloth",
    val level: Int = 1,
    val xp: Int = 0,
    val requiredXp: Int = 100,
    val abilityPoints: Int = 5,
    val energyStatus: String = "Optimal", // Optimal, Balanced, Low, Exhausted
    val streakCount: Int = 0,
    val lastActiveDate: String = "",
    val avatarId: String = "avatar_sovereign",
    val avatarCustomUri: String? = null,
    val moodState: String = "Balanced",
    
    // Virtual ID Account Synchronization (Gmail Binding/Persistency)
    val email: String? = null,
    val password: String? = null,
    val isAccountBound: Boolean = false,
    
    // Core RPG real-life progression stats
    val strength: Float = 10f,
    val intelligence: Float = 10f,
    val focus: Float = 10f,
    val vitality: Float = 10f,
    val discipline: Float = 10f,
    val communication: Float = 10f,
    val creativity: Float = 10f,
    val emotionalControl: Float = 10f,
    val selfDependence: Float = 10f,
    val wealth: Float = 10f,
    val mind: Float = 10f,
    val socialGrowth: Float = 10f
)

@Entity(tableName = "quests")
data class Quest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // Daily, "AI Dynamic", Secret, Dungeon, Workout, Recovery, Reflection, Social Fear
    val statTarget: String, // Which stat this improves, e.g. "Focus", "Discipline"
    val statReward: Float = 0.5f,
    val xpReward: Int = 20,
    val isCompleted: Boolean = false,
    val progress: Int = 0,
    val targetProgress: Int = 1,
    val dateCreated: String,
    val timeLimitSeconds: Int = 0, // 0 means no timer, otherwise focus countdown
    val difficulty: String = "Medium" // Light, Medium, Hard, Sovereign
)

@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // Achievement, Active Buff, Milestone
    val rarity: String, // Common, Rare, Epic, Legendary, Divine
    val dateAcquired: String,
    val isEquipped: Boolean = false
)

@Entity(tableName = "reflection_logs")
data class ReflectionLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val energyLevel: Int, // 1 to 5
    val qWhatLearned: String,
    val qWhatDrained: String,
    val qWhatImproved: String,
    val qWhatMeaningful: String,
    val qWhatAvoiding: String,
    val aiCommentary: String = "",
    val xpGained: Int = 30
)
