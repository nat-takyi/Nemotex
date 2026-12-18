package com.nemotex.app.data

import androidx.room.withTransaction
import com.nemotex.app.data.local.ConversationDao
import com.nemotex.app.data.local.ConversationEntity
import com.nemotex.app.data.local.ConversationSummary
import com.nemotex.app.data.local.MessageEntity
import com.nemotex.app.data.local.NemotexDatabase
import java.util.UUID
import kotlinx.coroutines.flow.Flow

class ConversationRepository(
    private val database: NemotexDatabase,
    private val dao: ConversationDao = database.conversationDao(),
) {
    fun observeConversations(): Flow<List<ConversationSummary>> = dao.observeConversationSummaries()

    fun observeMessages(conversationId: String): Flow<List<MessageEntity>> =
        dao.observeMessages(conversationId)

    suspend fun ensureDemoData() {
        database.withTransaction {
            if (dao.conversationCount() == 0) {
                insertDemoConversation(
                    id = DEMO_CONVERSATION_ONE,
                    displayName = "Demo contact one",
                    firstMessage = "This is a sample message. No one else received it.",
                )
                insertDemoConversation(
                    id = DEMO_CONVERSATION_TWO,
                    displayName = "Demo contact two",
                    firstMessage = "Your local prototype is ready to explore.",
                )
            }
        }
    }

    suspend fun addLocalMessage(conversationId: String, body: String) {
        require(body.isNotBlank()) { "Message cannot be blank." }
        check(dao.conversationExists(conversationId)) { "This local demo conversation no longer exists." }
        val now = System.currentTimeMillis()
        dao.insertMessage(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                conversationId = conversationId,
                sender = SENDER_YOU,
                body = body.trim(),
                createdAt = now,
            ),
        )
        dao.updateConversationTimestamp(conversationId, now)
    }

    private suspend fun insertDemoConversation(id: String, displayName: String, firstMessage: String) {
        val now = System.currentTimeMillis()
        dao.insertConversation(
            ConversationEntity(id = id, displayName = displayName, updatedAt = now),
        )
        dao.insertMessage(
            MessageEntity(
                id = UUID.nameUUIDFromBytes("$id:sample".toByteArray()).toString(),
                conversationId = id,
                sender = SENDER_DEMO,
                body = firstMessage,
                createdAt = now,
            ),
        )
    }

    companion object {
        const val DEMO_CONVERSATION_ONE = "demo-conversation-one"
        const val DEMO_CONVERSATION_TWO = "demo-conversation-two"
        const val SENDER_DEMO = "DEMO"
        const val SENDER_YOU = "YOU"
    }
}
