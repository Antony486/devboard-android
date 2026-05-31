package com.devboard.android.presentation.screens.goals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devboard.android.data.remote.dto.CreateGoalRequest
import com.devboard.android.presentation.components.*
import com.devboard.android.presentation.viewmodel.GoalViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun GoalsScreen(viewModel: GoalViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error, uiState.successMessage) {
        uiState.error?.let { snackbarHostState.showSnackbar(it) }
        uiState.successMessage?.let { snackbarHostState.showSnackbar(it) }
        viewModel.clearMessages()
    }

    Scaffold(
        topBar = { DevBoardTopBar(title = "Goals", onRefresh = { viewModel.syncGoals() }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, "Add Goal")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (uiState.isSyncing) LinearProgressIndicator(Modifier.fillMaxWidth())

            if (uiState.goals.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Flag, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(16.dp))
                        Text("No goals yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Tap + to set your first coding goal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                val active = uiState.goals.filter { !it.isCompleted }
                val completed = uiState.goals.filter { it.isCompleted }

                LazyColumn(
                    Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    if (active.isNotEmpty()) {
                        item { Text("Active", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                        items(active, key = { it.id }) { goal ->
                            GoalCard(goal = goal, onIncrement = { viewModel.incrementGoal(goal) }, onDelete = { viewModel.deleteGoal(goal.id) })
                        }
                    }
                    if (completed.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text("Completed ✓", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        items(completed, key = { it.id }) { goal ->
                            GoalCard(goal = goal, onIncrement = {}, onDelete = { viewModel.deleteGoal(goal.id) })
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateGoalDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { req ->
                viewModel.createGoal(req)
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun CreateGoalDialog(onDismiss: () -> Unit, onCreate: (CreateGoalRequest) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var targetValue by remember { mutableStateOf("10") }
    var unit by remember { mutableStateOf("tasks") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Goal", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Goal title *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetValue, onValueChange = { targetValue = it.filter { c -> c.isDigit() } },
                        label = { Text("Target") }, modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = unit, onValueChange = { unit = it },
                        label = { Text("Unit") }, modifier = Modifier.weight(1f), singleLine = true,
                        placeholder = { Text("tasks, commits…") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(CreateGoalRequest(title, description.ifBlank { null }, targetValue.toIntOrNull() ?: 10, unit))
                },
                enabled = title.isNotBlank()
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
