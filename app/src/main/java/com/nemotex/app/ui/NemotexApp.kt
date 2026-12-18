package com.nemotex.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nemotex.app.data.ConversationRepository
import com.nemotex.app.ui.chats.ChatListScreen
import com.nemotex.app.ui.chats.ChatListViewModel
import com.nemotex.app.ui.conversation.ConversationScreen
import com.nemotex.app.ui.conversation.ConversationViewModel
import com.nemotex.app.ui.welcome.WelcomeScreen

private const val ROUTE_WELCOME = "welcome"
private const val ROUTE_CHATS = "chats"
private const val ROUTE_CONVERSATION = "conversation/{conversationId}"

@Composable
fun NemotexApp(repository: ConversationRepository) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = ROUTE_WELCOME) {
        composable(ROUTE_WELCOME) {
            WelcomeScreen(onOpenLocalDemo = { navController.navigate(ROUTE_CHATS) })
        }
        composable(ROUTE_CHATS) {
            val factory = remember(repository) { ChatListViewModel.factory(repository) }
            val viewModel: ChatListViewModel = viewModel(factory = factory)
            ChatListScreen(
                uiState = viewModel.uiState,
                onRetry = viewModel::retry,
                onOpenConversation = { conversationId ->
                    navController.navigate("conversation/$conversationId")
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = ROUTE_CONVERSATION,
            arguments = listOf(navArgument("conversationId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val conversationId = requireNotNull(backStackEntry.arguments?.getString("conversationId"))
            val factory = remember(repository, conversationId) {
                ConversationViewModel.factory(conversationId, repository)
            }
            val viewModel: ConversationViewModel = viewModel(factory = factory)
            ConversationScreen(
                conversationId = conversationId,
                uiState = viewModel.uiState,
                onRetry = viewModel::retry,
                onSaveLocalMessage = viewModel::saveLocalMessage,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
