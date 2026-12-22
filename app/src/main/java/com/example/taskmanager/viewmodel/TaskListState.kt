package com.example.taskmanager.viewmodel

import com.example.taskmanager.data.Task

sealed interface TaskListState {
    data object Loading : TaskListState
    data object Error : TaskListState
    data class Success(val tasks: List<Task>) : TaskListState
}
