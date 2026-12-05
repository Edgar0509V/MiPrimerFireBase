 package com.example.miprimerfirebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.miprimerfirebase.model.service.impl.AccountServiceImpl
import com.example.miprimerfirebase.screens.auth.AuthScreen
import com.example.miprimerfirebase.screens.edit_task.EditTaskScreen
import com.example.miprimerfirebase.screens.tasks.TasksScreen
import com.example.miprimerfirebase.ui.theme.MiPrimerFireBaseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val accountService = AccountServiceImpl()
        val startDestination = if (accountService.hasUser) "TASKS_SCREEN" else "AUTH_SCREEN"

        setContent {
            MiPrimerFireBaseTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("AUTH_SCREEN") {
                            AuthScreen(
                                openAndPopUp = { route, popUp ->
                                    navController.navigate(route) {
                                        popUpTo(popUp) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("TASKS_SCREEN") {
                            TasksScreen(
                                openScreen = { route ->
                                    navController.navigate(route)
                                },
                                openAndPopUp = { route, popUp ->
                                    navController.navigate(route) {
                                        popUpTo(popUp) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(
                            route = "EDIT_TASK_SCREEN?taskId={taskId}",
                            arguments = listOf(navArgument("taskId") { defaultValue = "" })
                        ) { backStackEntry ->
                            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
                            EditTaskScreen(
                                taskId = taskId,
                                popBackStack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
