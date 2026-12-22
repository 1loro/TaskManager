package com.example.taskmanager.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.taskmanager.R
import com.example.taskmanager.ui.TaskDetailScreen
import com.example.taskmanager.ui.TaskFormScreen
import com.example.taskmanager.ui.TaskListScreen
import com.example.taskmanager.viewmodel.TaskListState
import com.example.taskmanager.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: TaskViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }

    val listState by viewModel.listState.observeAsState(TaskListState.Loading)
    val isSaving by viewModel.isSaving.observeAsState(false)
    val actionFailed by viewModel.actionFailed.observeAsState(false)

    val currentEntry by navController.currentBackStackEntryAsState()
    val destination = currentEntry?.destination
    val isTaskList = destination == null || destination.hasRoute<TaskListRoute>()
    val title = when {
        isTaskList -> R.string.title_task_list
        destination.hasRoute<TaskDetailRoute>() -> R.string.title_task_detail
        destination.hasRoute<NewTaskRoute>() -> R.string.title_new_task
        else -> R.string.title_edit_task
    }

    val errorText = stringResource(R.string.error_action)
    LaunchedEffect(actionFailed) {
        if (actionFailed) {
            snackbarHostState.showSnackbar(errorText)
            viewModel.consumeActionFailed()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(title)) },
                navigationIcon = {
                    if (!isTaskList) {
                        IconButton(
                            onClick = { navController.navigateUp() },
                            enabled = !isSaving,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                            )
                        }
                    }
                },
                actions = {
                    if (isTaskList) {
                        IconButton(onClick = viewModel::loadTasks) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.refresh),
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (isTaskList && listState is TaskListState.Success) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate(NewTaskRoute) { launchSingleTop = true }
                    },
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = stringResource(R.string.add_task),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TaskListRoute,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
        ) {
            composable<TaskListRoute> {
                TaskListScreen(
                    viewModel = viewModel,
                    onTaskClick = { taskId ->
                        navController.navigate(TaskDetailRoute(taskId)) { launchSingleTop = true }
                    },
                )
            }
            composable<TaskDetailRoute> { entry ->
                TaskDetailScreen(
                    viewModel = viewModel,
                    taskId = entry.toRoute<TaskDetailRoute>().taskId,
                    onEdit = { taskId ->
                        navController.navigate(EditTaskRoute(taskId)) { launchSingleTop = true }
                    },
                    onDeleted = { navController.popBackStack() },
                )
            }
            composable<NewTaskRoute> {
                TaskFormScreen(
                    viewModel = viewModel,
                    taskId = null,
                    onSaved = { navController.popBackStack() },
                )
            }
            composable<EditTaskRoute> { entry ->
                TaskFormScreen(
                    viewModel = viewModel,
                    taskId = entry.toRoute<EditTaskRoute>().taskId,
                    onSaved = { navController.popBackStack() },
                )
            }
        }
    }
}
