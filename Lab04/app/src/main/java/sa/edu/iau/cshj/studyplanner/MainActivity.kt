package sa.edu.iau.cshj.studyplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import sa.edu.iau.cshj.studyplanner.ui.theme.StudyPlannerTheme

data class PlannerUiState(
    val greeting: String = "Hi Qunoot!",
    val totalTasks: Int = 5,
    val doneTasks: Int = 0
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            StudyPlannerTheme {
                PlannerHomeRoute()
            }
        }
    }
}

@Composable
fun PlannerHomeScreen(
    uiState: PlannerUiState,
    onMarkDone: () -> Unit,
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
    }
}

@Composable
fun PlannerHomeRoute() {
    var uiState by remember {
        mutableStateOf(
            PlannerUiState(
                greeting = "Hi Qunoot!",
                totalTasks = 5,
                doneTasks = 0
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
        }
    )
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
                totalTasks = 5,
                doneTasks = 0
            ),
            onMarkDone = {}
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
                totalTasks = 5,
                doneTasks = 5
            ),
            onMarkDone = {}
        )
    }
}