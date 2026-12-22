package com.example.taskmanager.navigation

import kotlinx.serialization.Serializable

@Serializable
data object TaskListRoute

@Serializable
data class TaskDetailRoute(val taskId: Int)

@Serializable
data object NewTaskRoute

@Serializable
data class EditTaskRoute(val taskId: Int)
