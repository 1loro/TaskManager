package com.example.taskmanager.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ChainStyle
import androidx.constraintlayout.compose.ConstraintLayout
import com.example.taskmanager.R
import com.example.taskmanager.data.Priority
import com.example.taskmanager.data.Task
import com.example.taskmanager.viewmodel.TaskListState
import com.example.taskmanager.viewmodel.TaskViewModel

@Composable
fun TaskStateContent(
    viewModel: TaskViewModel,
    content: @Composable (List<Task>) -> Unit,
) {
    val state by viewModel.listState.observeAsState(TaskListState.Loading)

    when (val current = state) {
        TaskListState.Loading -> LoadingContent()
        TaskListState.Error -> ErrorContent(onRetry = viewModel::loadTasks)
        is TaskListState.Success -> content(current.tasks)
    }
}

@Composable
fun MessageContent(message: String) {
    ConstraintLayout(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        val text = createRef()
        Text(
            text = message,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(text) { centerTo(parent) },
        )
    }
}

@Composable
fun priorityLabel(priority: Priority): String = stringResource(
    when (priority) {
        Priority.LOW -> R.string.priority_low
        Priority.MEDIUM -> R.string.priority_medium
        Priority.HIGH -> R.string.priority_high
    },
)

@Composable
private fun LoadingContent() {
    ConstraintLayout(modifier = Modifier.fillMaxSize()) {
        val indicator = createRef()
        CircularProgressIndicator(
            modifier = Modifier.constrainAs(indicator) { centerTo(parent) },
        )
    }
}

@Composable
private fun ErrorContent(onRetry: () -> Unit) {
    ConstraintLayout(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        val (message, button) = createRefs()
        createVerticalChain(message, button, chainStyle = ChainStyle.Packed)

        Text(
            text = stringResource(R.string.error_load),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .constrainAs(message) { centerHorizontallyTo(parent) },
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.constrainAs(button) { centerHorizontallyTo(parent) },
        ) {
            Text(stringResource(R.string.retry))
        }
    }
}
