package com.ittay.selfreminder.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object TaskList : Screen("task_list")
    object RecycleBin : Screen("recycle_bin")

    object TaskDetail : Screen("task_detail/{taskId}") {
        const val ARG = "taskId"
        fun route(taskId: Long = -1L) = "task_detail/$taskId"
    }
}
