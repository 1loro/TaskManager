package com.example.taskmanager.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.example.taskmanager.data.Priority
import com.example.taskmanager.data.Task
import com.example.taskmanager.data.TaskRequest
import com.example.taskmanager.viewmodel.TaskViewModel

@Composable
fun TaskFormScreen(viewModel: TaskViewModel, taskId: Int?, onSaved: () -> Unit) {
    val isSaving by viewModel.isSaving.observeAsState(false)
    val saveFinished by viewModel.saveFinished.observeAsState(false)

    BackHandler(enabled = isSaving) {}

    LaunchedEffect(saveFinished) {
        if (saveFinished) {
            viewModel.consumeSaveFinished()
            onSaved()
        }
    }

    TaskStateContent(viewModel) { tasks ->
        val task = tasks.find { it.id == taskId }
        when {
            taskId == null -> TaskForm(
                task = null,
                enabled = !isSaving,
                onSave = viewModel::createTask,
            )
            task == null -> MessageContent(stringResource(R.string.task_not_found))
            else -> TaskForm(
                task = task,
                enabled = !isSaving,
                onSave = { viewModel.updateTask(task.id, it) },
            )
        }
    }
}

@Composable
private fun TaskForm(task: Task?, enabled: Boolean, onSave: (TaskRequest) -> Unit) {
    var title by rememberSaveable { mutableStateOf(task?.title.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(task?.description.orEmpty()) }
    var priority by rememberSaveable { mutableStateOf(task?.priority ?: Priority.MEDIUM) }
    var showTitleError by rememberSaveable { mutableStateOf(false) }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        val (titleField, descriptionField, priorityTitle, saveButton) = createRefs()
        val chips = Priority.entries.map { createRef() }

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                showTitleError = false
            },
            label = { Text(stringResource(R.string.field_title)) },
            isError = showTitleError,
            supportingText = {
                if (showTitleError) Text(stringResource(R.string.error_empty_title))
            },
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.constrainAs(titleField) {
                top.linkTo(parent.top)
                centerHorizontallyTo(parent)
                width = Dimension.fillToConstraints
            },
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(stringResource(R.string.field_description)) },
            enabled = enabled,
            minLines = 3,
            modifier = Modifier.constrainAs(descriptionField) {
                top.linkTo(titleField.bottom, margin = 8.dp)
                centerHorizontallyTo(parent)
                width = Dimension.fillToConstraints
            },
        )
        Text(
            text = stringResource(R.string.field_priority),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.constrainAs(priorityTitle) {
                top.linkTo(descriptionField.bottom, margin = 16.dp)
                start.linkTo(parent.start)
            },
        )
        Priority.entries.forEachIndexed { index, option ->
            FilterChip(
                selected = priority == option,
                onClick = { priority = option },
                label = { Text(priorityLabel(option)) },
                enabled = enabled,
                modifier = Modifier.constrainAs(chips[index]) {
                    top.linkTo(priorityTitle.bottom, margin = 4.dp)
                    if (index == 0) {
                        start.linkTo(parent.start)
                    } else {
                        start.linkTo(chips[index - 1].end, margin = 8.dp)
                    }
                },
            )
        }
        Button(
            onClick = {
                if (title.isBlank()) {
                    showTitleError = true
                } else {
                    onSave(
                        TaskRequest(
                            title = title.trim(),
                            description = description.trim(),
                            priority = priority,
                            completed = task?.completed ?: false,
                        ),
                    )
                }
            },
            enabled = enabled,
            modifier = Modifier.constrainAs(saveButton) {
                top.linkTo(chips.first().bottom, margin = 24.dp)
                centerHorizontallyTo(parent)
                width = Dimension.fillToConstraints
            },
        ) {
            Text(stringResource(R.string.save))
        }
    }
}
