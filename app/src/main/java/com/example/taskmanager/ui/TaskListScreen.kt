package com.example.taskmanager.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.example.taskmanager.R
import com.example.taskmanager.data.Task
import com.example.taskmanager.viewmodel.TaskViewModel

@Composable
fun TaskListScreen(viewModel: TaskViewModel, onTaskClick: (Int) -> Unit) {
    TaskStateContent(viewModel) { tasks ->
        if (tasks.isEmpty()) {
            MessageContent(stringResource(R.string.empty_tasks))
        } else {
            TaskList(
                tasks = tasks,
                onTaskClick = onTaskClick,
                onToggle = viewModel::toggleCompleted,
            )
        }
    }
}

@Composable
private fun TaskList(
    tasks: List<Task>,
    onTaskClick: (Int) -> Unit,
    onToggle: (Task) -> Unit,
) {
    ConstraintLayout(modifier = Modifier.fillMaxSize()) {
        val (summary, list) = createRefs()

        Text(
            text = stringResource(
                R.string.progress_summary,
                tasks.count { it.completed },
                tasks.size,
            ),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.constrainAs(summary) {
                top.linkTo(parent.top, margin = 8.dp)
                start.linkTo(parent.start, margin = 16.dp)
            },
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.constrainAs(list) {
                top.linkTo(summary.bottom, margin = 8.dp)
                bottom.linkTo(parent.bottom)
                centerHorizontallyTo(parent)
                width = Dimension.fillToConstraints
                height = Dimension.fillToConstraints
            },
        ) {
            items(tasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    onClick = { onTaskClick(task.id) },
                    onToggle = { onToggle(task) },
                )
            }
        }
    }
}

@Composable
private fun TaskItem(task: Task, onClick: () -> Unit, onToggle: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        ConstraintLayout(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            val (checkbox, title, priority) = createRefs()

            Checkbox(
                checked = task.completed,
                onCheckedChange = { onToggle() },
                modifier = Modifier.constrainAs(checkbox) {
                    start.linkTo(parent.start)
                    centerVerticallyTo(parent)
                },
            )
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.constrainAs(title) {
                    top.linkTo(parent.top)
                    start.linkTo(checkbox.end, margin = 8.dp)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
            )
            Text(
                text = priorityLabel(task.priority),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.constrainAs(priority) {
                    top.linkTo(title.bottom, margin = 4.dp)
                    start.linkTo(title.start)
                    bottom.linkTo(parent.bottom)
                },
            )
        }
    }
}
