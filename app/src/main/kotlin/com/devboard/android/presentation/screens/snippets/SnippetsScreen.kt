package com.devboard.android.presentation.screens.snippets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devboard.android.data.remote.dto.CreateSnippetRequest
import com.devboard.android.presentation.components.*
import com.devboard.android.presentation.viewmodel.SnippetViewModel
import org.koin.androidx.compose.koinViewModel

val LANGUAGES = listOf("Kotlin", "Python", "JavaScript", "TypeScript", "Java", "Swift", "Go", "Rust", "C++", "SQL", "Bash", "Other")

@Composable
fun SnippetsScreen(viewModel: SnippetViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var selectedLang by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error, uiState.successMessage) {
        uiState.error?.let { snackbarHostState.showSnackbar(it) }
        uiState.successMessage?.let { snackbarHostState.showSnackbar(it) }
        viewModel.clearMessages()
    }

    val filtered = remember(uiState.snippets, favoritesOnly, selectedLang) {
        uiState.snippets
            .let { if (favoritesOnly) it.filter { s -> s.isFavorite } else it }
            .let { if (selectedLang != null) it.filter { s -> s.language.equals(selectedLang, ignoreCase = true) } else it }
    }

    Scaffold(
        topBar = { DevBoardTopBar(title = "Snippets", onRefresh = { viewModel.syncSnippets() }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, "Add Snippet")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Filter row
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly; selectedLang = null },
                        label = { Text("Favorites") },
                        leadingIcon = { Icon(Icons.Default.Favorite, null, Modifier.size(16.dp)) }
                    )
                }
                items(LANGUAGES) { lang ->
                    FilterChip(
                        selected = selectedLang == lang,
                        onClick = { selectedLang = if (selectedLang == lang) null else lang; favoritesOnly = false },
                        label = { Text(lang) }
                    )
                }
            }

            if (uiState.isSyncing) LinearProgressIndicator(Modifier.fillMaxWidth())

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Code, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(16.dp))
                        Text("No snippets yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Tap + to save your first snippet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(filtered, key = { it.id }) { snippet ->
                        SnippetCard(
                            snippet = snippet,
                            onFavoriteToggle = { viewModel.toggleFavorite(snippet) },
                            onDelete = { viewModel.deleteSnippet(snippet.id) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateSnippetDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { req ->
                viewModel.createSnippet(req)
                showCreateDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSnippetDialog(onDismiss: () -> Unit, onCreate: (CreateSnippetRequest) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(LANGUAGES[0]) }
    var tags by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Snippet", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = code, onValueChange = { code = it },
                    label = { Text("Code *") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                )
                OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("Tags (comma separated)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                Text("Language", style = MaterialTheme.typography.labelLarge)
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = language, onValueChange = {},
                        readOnly = true, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        LANGUAGES.forEach { lang ->
                            DropdownMenuItem(text = { Text(lang) }, onClick = { language = lang; expanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(CreateSnippetRequest(title, description.ifBlank { null }, code, language, tags.ifBlank { null })) },
                enabled = title.isNotBlank() && code.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
