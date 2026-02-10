package br.com.ryan.todolistfirebaseauthentication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import br.com.ryan.todolistfirebaseauthentication.model.Task
import br.com.ryan.todolistfirebaseauthentication.viewmodel.AuthViewModel
import br.com.ryan.todolistfirebaseauthentication.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    taskViewModel: TaskViewModel,
    onTaskClick: (String) -> Unit, // Passa o ID
    onAddClick: () -> Unit,
    onLoggedOut: () -> Unit
) {
    LaunchedEffect(Unit) {
        taskViewModel.refreshTasks()
    }
    val authState by authViewModel.uiState.collectAsState()
    val tasksState by taskViewModel.uiState.collectAsState()

    // Se deslogar, navega de volta
    if (authState.currentUser == null) {
        onLoggedOut()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Minhas Tarefas") },
                actions = {
                    IconButton(onClick = { authViewModel.logout() }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Sair")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar")
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (tasksState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    items(tasksState.tasks) { task ->
                        TaskItem(
                            task = task,
                            onToggleAction = { taskViewModel.toggleTaskDone(task) },
                            onDeleteAction = { taskViewModel.deleteTask(task.id) },
                            onClickAction = { onTaskClick(task.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onToggleAction: () -> Unit,
    onDeleteAction: () -> Unit,
    onClickAction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClickAction() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // AQUI ESTÁ O SEGREDO:
                Checkbox(
                    checked = task.isDone,
                    onCheckedChange = { onToggleAction() } // <--- Tem que ter isso aqui!
                )

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            IconButton(onClick = onDeleteAction) {
                Icon(
                    imageVector = Icons.Default.Delete, // Ou Icons.AutoMirrored.Filled.ExitToApp se tiver mudado
                    contentDescription = "Excluir",
                    tint = Color.Red
                )
            }
        }
    }
}