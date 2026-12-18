package com.nemotex.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nemotex.app.data.local.NemotexDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConversationPersistenceTest {
    @Test
    fun demoConversationsAndLocalMessagesSurviveDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "phase1-persistence-test.db"
        context.deleteDatabase(databaseName)

        val firstDatabase = openDatabase(context, databaseName)
        try {
            val repository = ConversationRepository(firstDatabase)
            repository.ensureDemoData()
            repository.ensureDemoData()
            repository.addLocalMessage(
                conversationId = ConversationRepository.DEMO_CONVERSATION_ONE,
                body = "Persistence check on this device only.",
            )
            assertEquals(2, firstDatabase.conversationDao().conversationCount())
        } finally {
            firstDatabase.close()
        }

        val reopenedDatabase = openDatabase(context, databaseName)
        try {
            val conversations = reopenedDatabase.conversationDao()
                .observeConversationSummaries()
                .first()
            val messages = reopenedDatabase.conversationDao()
                .observeMessages(ConversationRepository.DEMO_CONVERSATION_ONE)
                .first()

            assertEquals(2, conversations.size)
            assertTrue(messages.any { it.body == "Persistence check on this device only." })
            assertTrue(messages.all { it.isDemo })
        } finally {
            reopenedDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }

    private fun openDatabase(context: Context, name: String): NemotexDatabase =
        Room.databaseBuilder(context, NemotexDatabase::class.java, name)
            .allowMainThreadQueries()
            .build()
}
