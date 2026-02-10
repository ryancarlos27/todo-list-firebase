package br.com.ryan.todolistfirebaseauthentication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.ryan.todolistfirebaseauthentication.model.Task
import br.com.ryan.todolistfirebaseauthentication.viewmodel.TaskViewModel

@Composable
fun TaskDetailScreen(
    taskId: String?, // Nulo se for nova tarefa
    taskViewModel: TaskViewModel,
    onNavigateBack: () -> Unit
) {
    // Tenta encontrar a tarefa se tiver ID, senão cria uma vazia
    val tasksState by taskViewModel.uiState.collectAsState()
    val existingTask = tasksState.tasks.find { it.id == taskId }

    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    var description by remember { mutableStateOf(existingTask?.description ?: "") }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descrição") },
            modifier = Modifier.fillMaxWidth().weight(1f), // Ocupa o espaço restante
            maxLines = 10
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                val taskToSave = existingTask?.copy(title = title, description = description)
                    ?: Task(title = title, description = description)

                taskViewModel.saveTask(taskToSave)
                onNavigateBack()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = title.isNotBlank()
        ) {
            Text("Salvar Tarefa")
        }
    }
}