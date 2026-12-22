package com.example.taskmanager.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.example.taskmanager.R
import com.example.taskmanager.data.Task
import com.example.taskmanager.viewmodel.TaskViewModel

@Composable
fun TaskDetailScreen(
    viewModel: TaskViewModel,
    taskId: Int,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
) {
    val isSaving by viewModel.isSaving.observeAsState(false)
    val saveFinished by viewModel.saveFinished.observeAsState(false)

    BackHandler(enabled = isSaving) {}

    LaunchedEffect(saveFinished) {
        if (saveFinished) {
            viewModel.consumeSaveFinished()
            onDeleted()
        }
    }

    TaskStateContent(viewModel) { tasks ->
        val task = tasks.find { it.id == taskId }
        if (task == null) {
            MessageContent(stringResource(R.string.task_not_found))
        } else {
            TaskDetail(
                task = task,
                enabled = !isSaving,
                onToggle = { viewModel.toggleCompleted(task) },
                onEdit = { onEdit(task.id) },
                onDelete = { viewModel.deleteTask(task.id) },
            )
        }
    }
}

@Composable
private fun TaskDetail(
    task: Task,
    enabled: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        val (title, status, description, toggle, edit, delete) = createRefs()

        Text(
            text = task.title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(parent.top)
                centerHorizontallyTo(parent)
                width = Dimension.fillToConstraints
            },
        )
        Text(
            text = stringResource(
                if (task.completed) R.string.status_completed else R.string.status_pending,
                priorityLabel(task.priority),
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.constrainAs(status) {
                top.linkTo(title.bottom, margin = 8.dp)
                start.linkTo(parent.start)
            },
        )
        Text(
            text = task.description.ifEmpty { stringResource(R.string.no_description) },
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.constrainAs(description) {
                top.linkTo(status.bottom, margin = 16.dp)
                centerHorizontallyTo(parent)
                width = Dimension.fillToConstraints
            },
        )
        Button(
            onClick = onToggle,
            enabled = enabled,
            modifier = Modifier.constrainAs(toggle) {
                top.linkTo(description.bottom, margin = 32.dp)
                centerHorizontallyTo(parent)
                width = Dimension.fillToConstraints
            },
        ) {
            Text(
                stringResource(
                    if (task.completed) R.string.mark_pending else R.string.mark_completed,
                ),
            )
        }
        OutlinedButton(
            onClick = onEdit,
            enabled = enabled,
            modifier = Modifier.constrainAs(edit) {
                top.linkTo(toggle.bottom, margin = 8.dp)
                start.linkTo(parent.start)
                end.linkTo(delete.start, margin = 8.dp)
                width = Dimension.fillToConstraints
            },
        ) {
            Text(stringResource(R.string.edit))
        }
        OutlinedButton(
            onClick = { showDialog = true },
            enabled = enabled,
            modifier = Modifier.constrainAs(delete) {
                top.linkTo(edit.top)
                start.linkTo(edit.end)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            },
        ) {
            Text(stringResource(R.string.delete))
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.delete_confirmation)) },
            text = { Text(task.title) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        onDelete()
                    },
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}
