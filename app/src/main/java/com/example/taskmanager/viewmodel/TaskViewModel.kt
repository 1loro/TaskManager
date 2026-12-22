package com.example.taskmanager.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.data.ApiClient
import com.example.taskmanager.data.Task
import com.example.taskmanager.data.TaskApi
import com.example.taskmanager.data.TaskRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class TaskViewModel : ViewModel() {
    private val api: TaskApi = ApiClient.taskApi

    private val _listState = MutableLiveData<TaskListState>(TaskListState.Loading)
    val listState: LiveData<TaskListState> = _listState

    private val _isSaving = MutableLiveData(false)
    val isSaving: LiveData<Boolean> = _isSaving

    private val _saveFinished = MutableLiveData(false)
    val saveFinished: LiveData<Boolean> = _saveFinished

    private val _actionFailed = MutableLiveData(false)
    val actionFailed: LiveData<Boolean> = _actionFailed

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            _listState.value = TaskListState.Loading
            _listState.value = try {
                TaskListState.Success(api.getTasks())
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                TaskListState.Error
            }
        }
    }

    fun createTask(request: TaskRequest) = save {
        val created = api.createTask(request)
        updateTasks { it + created }
    }

    fun updateTask(id: Int, request: TaskRequest) = save {
        replaceTask(api.updateTask(id, request))
    }

    fun deleteTask(id: Int) = save {
        api.deleteTask(id)
        updateTasks { tasks -> tasks.filterNot { it.id == id } }
    }

    fun toggleCompleted(task: Task) {
        viewModelScope.launch {
            runAction {
                val request = TaskRequest(
                    title = task.title,
                    description = task.description,
                    priority = task.priority,
                    completed = !task.completed,
                )
                replaceTask(api.updateTask(task.id, request))
            }
        }
    }

    fun consumeSaveFinished() {
        _saveFinished.value = false
    }

    fun consumeActionFailed() {
        _actionFailed.value = false
    }

    private fun save(action: suspend () -> Unit) {
        if (_isSaving.value == true) return
        _isSaving.value = true
        viewModelScope.launch {
            val succeeded = runAction(action)
            _isSaving.value = false
            _saveFinished.value = succeeded
        }
    }

    private suspend fun runAction(action: suspend () -> Unit): Boolean =
        try {
            action()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _actionFailed.value = true
            false
        }

    private fun replaceTask(updated: Task) {
        updateTasks { tasks -> tasks.map { if (it.id == updated.id) updated else it } }
    }

    private fun updateTasks(transform: (List<Task>) -> List<Task>) {
        val current = _listState.value
        if (current is TaskListState.Success) {
            _listState.value = TaskListState.Success(transform(current.tasks))
        }
    }
}
