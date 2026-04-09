package com.ittay.selfreminder.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ittay.selfreminder.ui.onboarding.OnboardingScreen
import com.ittay.selfreminder.ui.recyclebin.RecycleBinScreen
import com.ittay.selfreminder.ui.taskdetail.TaskDetailScreen
import com.ittay.selfreminder.ui.tasklist.TaskListScreen
import kotlinx.coroutines.flow.first

private val android.content.Context.dataStore by preferencesDataStore(name = "settings")
private val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val onboardingDone by produceState(initialValue = true) {
        value = runCatching {
            context.dataStore.data.first()[ONBOARDING_DONE] ?: false
        }.getOrDefault(false)
    }

    val navController = rememberNavController()
    val startDestination = if (onboardingDone) Screen.TaskList.route else Screen.Onboarding.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.TaskList.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.TaskList.route) {
            TaskListScreen(
                onNavigateToDetail = { taskId ->
                    navController.navigate(Screen.TaskDetail.route(taskId))
                },
                onNavigateToRecycleBin = {
                    navController.navigate(Screen.RecycleBin.route)
                }
            )
        }

        composable(
            route = Screen.TaskDetail.route,
            arguments = listOf(navArgument(Screen.TaskDetail.ARG) { type = NavType.LongType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong(Screen.TaskDetail.ARG) ?: -1L
            TaskDetailScreen(
                taskId = taskId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.RecycleBin.route) {
            RecycleBinScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
