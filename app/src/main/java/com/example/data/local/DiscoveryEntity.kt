package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "discoveries")
data class DiscoveryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val englishName: String,
    val categoryId: String,
    val scanModeId: String,
    val summary: String,
    val historyText: String,
    val usesText: String,
    val characteristicsJson: String,
    val funFactsJson: String,
    val extractedText: String,
    val translatedText: String,
    val ocrNotes: String,
    val confidencePercent: Int,
    val confidenceLabel: String,
    val uncertaintyNote: String,
    val referencesJson: String,
    val suggestedQuestionsJson: String,
    val imageRef: String,
    val isFavorite: Boolean = false,
    val isSampleResponse: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = DiscoveryEntity::class,
            parentColumns = ["id"],
            childColumns = ["discoveryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("discoveryId")]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val discoveryId: Long,
    val isUser: Boolean,
    val message: String,
    val isSampleResponse: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
