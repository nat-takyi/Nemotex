package com.nemotex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.nemotex.app.data.ConversationRepository
import com.nemotex.app.data.local.NemotexDatabase
import com.nemotex.app.ui.NemotexApp
import com.nemotex.app.ui.theme.NemotexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = NemotexDatabase.getInstance(applicationContext)
        val repository = ConversationRepository(database)
        setContent {
            NemotexTheme {
                NemotexApp(repository)
            }
        }
    }
}
