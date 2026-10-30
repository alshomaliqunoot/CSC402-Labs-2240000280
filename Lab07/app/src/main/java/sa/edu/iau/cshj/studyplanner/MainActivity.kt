package sa.edu.iau.cshj.studyplanner

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import sa.edu.iau.cshj.studyplanner.navigation.PlannerHome
import sa.edu.iau.cshj.studyplanner.navigation.TaskDetail
import sa.edu.iau.cshj.studyplanner.ui.theme.StudyPlannerTheme

data class StudyTask(
    val id: Int,
    val title: String,
    val course: String,
    val isDone: Boolean = false
)

data class PlannerUiState(
    val greeting: String = "Hi Qunoot!",
    val tasks: List<StudyTask> = emptyList()
)

data class TaskDetailUiState(
    val title: String = ""
)

val starterTasks = listOf(
    StudyTask(
        id = 1,
        title = "Review Kotlin",
        course = "CSC 402"
    ),
    StudyTask(
        id = 2,
        title = "Finish Lab 7",
        course = "CSC 402"
    ),
    StudyTask(
        id = 3,
        title = "Study for quiz",
        course = "Computer Architecture"
    ),
    StudyTask(
        id = 4,
        title = "Review Image Processing",
        course = "Image Processing"
    ),
    StudyTask(
        id = 5,
        title = "Graduation Project",
        course = "CSC 401"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            StudyPlannerTheme {
                StudyPlannerApp()
            }
        }
    }
}

@Composable
fun PlannerHomeScreen(
    uiState: PlannerUiState,
    onTaskClick: (Int) -> Unit,
    onDoneChange: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val doneTasks = uiState.tasks.count { it.isDone }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = uiState.greeting,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "$doneTasks of ${uiState.tasks.size} done"
        )

        Text(
            text = "Study tasks",
            style = MaterialTheme.typography.titleMedium
        )

        LazyColumn {
            items(
                items = uiState.tasks,
                key = { it.id }
            ) { task ->
                TaskItem(
                    task = task,
                    onTaskClick = onTaskClick,
                    onDoneChange = onDoneChange
                )
            }
        }
    }
}

@Composable
fun TaskItem(
    task: StudyTask,
    onTaskClick: (Int) -> Unit,
    onDoneChange: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                onTaskClick(task.id)
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.isDone,
            onCheckedChange = { checked ->
                onDoneChange(task.id, checked)
            }
        )

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Column {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = task.course
            )
        }
    }
}

@Composable
fun PlannerHomeRoute(
    onTaskClick: (Int) -> Unit
) {
    var uiState by remember {
        mutableStateOf(
            PlannerUiState(
                greeting = "Hi Qunoot!",
                tasks = starterTasks
            )
        )
    }

    PlannerHomeScreen(
        uiState = uiState,
        onTaskClick = onTaskClick,
        onDoneChange = { id, done ->

            val newTasks = uiState.tasks.map { task ->
                if (task.id == id) {
                    task.copy(isDone = done)
                } else {
                    task
                }
            }

            uiState = uiState.copy(
                tasks = newTasks
            )
        }
    )
}

@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onShareClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = uiState.title,
            style = MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = onShareClick
        ) {
            Text("Share")
        }

        OutlinedButton(
            onClick = onBackClick
        ) {
            Text("Back")
        }
    }
}

@Composable
fun TaskDetailRoute(
    taskId: Int,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    val task = starterTasks.firstOrNull {
        it.id == taskId
    }

    val title = task?.title ?: "Task"

    TaskDetailScreen(
        uiState = TaskDetailUiState(
            title = title
        ),
        onShareClick = {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"

                putExtra(
                    Intent.EXTRA_TEXT,
                    "Today I'm studying: $title"
                )
            }

            val chooser = Intent.createChooser(
                sendIntent,
                "Share via"
            )

            context.startActivity(chooser)
        },
        onBackClick = onBackClick
    )
}

@Composable
fun StudyPlannerApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = PlannerHome
    ) {
        composable<PlannerHome> {
            PlannerHomeRoute(
                onTaskClick = { id ->
                    navController.navigate(
                        TaskDetail(id)
                    )
                }
            )
        }

        composable<TaskDetail> { backStackEntry ->
            val detail = backStackEntry.toRoute<TaskDetail>()

            TaskDetailRoute(
                taskId = detail.id,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Preview(
    showBackground = true,
    name = "Task not done"
)
@Composable
private fun TaskItemNotDonePreview() {
    StudyPlannerTheme {
        TaskItem(
            task = StudyTask(
                id = 1,
                title = "Finish Lab 7",
                course = "CSC 402",
                isDone = false
            ),
            onTaskClick = {},
            onDoneChange = { _, _ -> }
        )
    }
}

@Preview(
    showBackground = true,
    name = "Task done"
)
@Composable
private fun TaskItemDonePreview() {
    StudyPlannerTheme {
        TaskItem(
            task = StudyTask(
                id = 1,
                title = "Finish Lab 7",
                course = "CSC 402",
                isDone = true
            ),
            onTaskClick = {},
            onDoneChange = { _, _ -> }
        )
    }
}

@Preview(
    showBackground = true,
    name = "Planner with five tasks"
)
@Composable
private fun PlannerHomePreview() {
    StudyPlannerTheme {
        PlannerHomeScreen(
            uiState = PlannerUiState(
                greeting = "Hi Qunoot!",
                tasks = listOf(
                    StudyTask(
                        id = 1,
                        title = "Review Kotlin",
                        course = "CSC 402"
                    ),
                    StudyTask(
                        id = 2,
                        title = "Finish Lab 7",
                        course = "CSC 402",
                        isDone = true
                    ),
                    StudyTask(
                        id = 3,
                        title = "Study for quiz",
                        course = "Computer Architecture"
                    ),
                    StudyTask(
                        id = 4,
                        title = "Review Image Processing",
                        course = "Image Processing",
                        isDone = true
                    ),
                    StudyTask(
                        id = 5,
                        title = "Graduation Project",
                        course = "CSC 401"
                    )
                )
            ),
            onTaskClick = {},
            onDoneChange = { _, _ -> }
        )
    }
}