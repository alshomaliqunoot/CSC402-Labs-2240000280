package sa.edu.iau.cshj.studyplanner

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

data class PlannerUiState(
    val greeting: String = "Hi Qunoot!",
    val totalTasks: Int = 0,
    val doneTasks: Int = 0,
    val tasks: List<String> = emptyList()
)

data class TaskDetailUiState(
    val title: String = ""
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
    onMarkDone: () -> Unit,
    onTaskClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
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
            text = "${uiState.doneTasks} of ${uiState.totalTasks} done"
        )

        Button(
            onClick = onMarkDone,
            enabled = uiState.doneTasks < uiState.totalTasks
        ) {
            Text("Mark one task done")
        }

        Text(
            text = "Study tasks",
            style = MaterialTheme.typography.titleMedium
        )

        uiState.tasks.forEach { task ->
            Button(
                onClick = { onTaskClick(task) }
            ) {
                Text(task)
            }
        }
    }
}

@Composable
fun PlannerHomeRoute(
    onTaskClick: (String) -> Unit
) {
    val starterTasks = listOf(
        "Review Kotlin",
        "Finish Lab 5",
        "Study for quiz"
    )

    var uiState by remember {
        mutableStateOf(
            PlannerUiState(
                greeting = "Hi Qunoot!",
                totalTasks = starterTasks.size,
                doneTasks = 0,
                tasks = starterTasks
            )
        )
    }

    PlannerHomeScreen(
        uiState = uiState,
        onMarkDone = {
            if (uiState.doneTasks < uiState.totalTasks) {
                uiState = uiState.copy(
                    doneTasks = uiState.doneTasks + 1
                )
            }
        },
        onTaskClick = onTaskClick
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
    title: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    TaskDetailScreen(
        uiState = TaskDetailUiState(title = title),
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
                onTaskClick = { title ->
                    navController.navigate(
                        TaskDetail(title)
                    )
                }
            )
        }

        composable<TaskDetail> { backStackEntry ->
            val detail = backStackEntry.toRoute<TaskDetail>()

            TaskDetailRoute(
                title = detail.title,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Preview(
    showBackground = true,
    name = "Nothing done"
)
@Composable
private fun PlannerHomePreview1() {
    StudyPlannerTheme {
        PlannerHomeScreen(
            uiState = PlannerUiState(
                greeting = "Hi Qunoot!",
                totalTasks = 3,
                doneTasks = 0,
                tasks = listOf(
                    "Review Kotlin",
                    "Finish Lab 5",
                    "Study for quiz"
                )
            ),
            onMarkDone = {},
            onTaskClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    name = "Everything done"
)
@Composable
private fun PlannerHomePreview2() {
    StudyPlannerTheme {
        PlannerHomeScreen(
            uiState = PlannerUiState(
                greeting = "Hi Qunoot!",
                totalTasks = 3,
                doneTasks = 3,
                tasks = listOf(
                    "Review Kotlin",
                    "Finish Lab 5",
                    "Study for quiz"
                )
            ),
            onMarkDone = {},
            onTaskClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    name = "Task Detail 1"
)
@Composable
private fun TaskDetailPreview1() {
    StudyPlannerTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState(
                title = "Finish Lab 5"
            ),
            onShareClick = {},
            onBackClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    name = "Task Detail 2"
)
@Composable
private fun TaskDetailPreview2() {
    StudyPlannerTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState(
                title = "Study for quiz"
            ),
            onShareClick = {},
            onBackClick = {}
        )
    }
}