package com.nemotex.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val updatedAt: Long,
    val isDemo: Boolean = true,
)

@Entity(
    tableName = "messages",
    foreignKeys = [
        androidx.room.ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = androidx.room.ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["conversationId"]), Index(value = ["createdAt"])],
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val sender: String,
    val body: String,
    val createdAt: Long,
    val isDemo: Boolean = true,
)

data class ConversationSummary(
    val id: String,
    val displayName: String,
    val updatedAt: Long,
    val latestMessage: String?,
)
