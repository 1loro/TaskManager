package com.example.taskmanager.data

import kotlinx.serialization.Serializable

enum class Priority { LOW, MEDIUM, HIGH }

@Serializable
data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val priority: Priority,
    val completed: Boolean,
)

@Serializable
data class TaskRequest(
    val title: String,
    val description: String,
    val priority: Priority,
    val completed: Boolean,
)
