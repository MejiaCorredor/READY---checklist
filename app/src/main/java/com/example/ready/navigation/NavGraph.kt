package com.example.ready.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ready.ui.screens.taskdetail.TaskDetailScreen
import com.example.ready.ui.screens.tasklist.TaskListScreen
import com.example.ready.ui.screens.welcome.WelcomeScreen

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object TaskList : Screen("taskList")
    object TaskDetail : Screen("taskDetail/{taskId}") {
        fun createRoute(taskId: Long) = "taskDetail/$taskId"
    }
}

@Composable
fun ReadyNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Welcome.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                navController = navController,
                onGetStartedClick = {
                    navController.navigate(Screen.TaskList.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.TaskList.route) {
            TaskListScreen(
                onTaskClick = { task ->
                    navController.navigate(Screen.TaskDetail.createRoute(task.id))
                },
                onNavigateToNewTask = {
                    // TODO: Navigate to new task screen
                }
            )
        }
        
        composable(
            route = Screen.TaskDetail.route,
            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: return@composable
            TaskDetailScreen(
                taskId = taskId,
                navController = navController
            )
        }
    }
}

// Extension functions for type-safe navigation
fun NavController.navigateToTaskList() {
    this.navigate(Screen.TaskList.route) {
        popUpTo(Screen.Welcome.route) { inclusive = true }
        launchSingleTop = true
    }
}

fun NavController.navigateToTaskDetail(taskId: Long) {
    this.navigate(Screen.TaskDetail.createRoute(taskId))
}
