package br.com.ryan.todolistfirebaseauthentication.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import br.com.ryan.todolistfirebaseauthentication.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class TaskViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Variável para guardar o "vigia" do banco de dados
    private var snapshotListener: ListenerRegistration? = null

    // Variável para lembrar quem foi o último usuário que carregamos
    private var currentUserId: String? = null

    private val _uiState = MutableStateFlow(TasksUiState(isLoading = true))
    val uiState: StateFlow<TasksUiState> = _uiState

    // Chamaremos essa função sempre que a Home abrir
    fun refreshTasks() {
        val newUserId = auth.currentUser?.uid

        // Se não tem usuário logado, limpa a lista
        if (newUserId == null) {
            _uiState.value = TasksUiState()
            return
        }

        // SE O USUÁRIO MUDOU (ou se é a primeira vez): Recarrega tudo!
        if (currentUserId != newUserId) {
            println("DEBUG: Trocando de usuário. Antigo: $currentUserId -> Novo: $newUserId")
            currentUserId = newUserId
            fetchTasks(newUserId)
        }
    }

    private fun fetchTasks(userId: String) {
        _uiState.value = TasksUiState(isLoading = true)

        // Remove o vigia antigo para não gastar internet a toa
        snapshotListener?.remove()

        snapshotListener = db.collection("tasks")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    _uiState.value = TasksUiState(isLoading = false, error = error.message)
                    return@addSnapshotListener
                }

                val taskList = value?.documents?.mapNotNull { doc ->
                    // AQUI É O SEGREDO DO CHECKBOX:
                    // Pegamos o ID do documento do banco e colamos no objeto Task
                    doc.toObject(Task::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                _uiState.value = TasksUiState(tasks = taskList, isLoading = false)
            }
    }

    fun saveTask(task: Task) {
        val userId = auth.currentUser?.uid ?: return
        val taskToSave = task.copy(userId = userId)

        if (task.id.isEmpty()) {
            db.collection("tasks").add(taskToSave)
        } else {
            db.collection("tasks").document(task.id).set(taskToSave)
        }
    }

    fun toggleTaskDone(task: Task) {
        // Debug para descobrir por que o check falha
        println("DEBUG: Tentando marcar tarefa. ID: ${task.id}, Status Atual: ${task.isDone}")

        if (task.id.isEmpty()) {
            println("DEBUG: ERRO GRAVE! A tarefa não tem ID.")
            return
        }

        db.collection("tasks").document(task.id)
            .update("isDone", !task.isDone)
            .addOnFailureListener { e ->
                println("DEBUG: Falha ao atualizar no banco: ${e.message}")
            }
    }

    fun deleteTask(taskId: String) {
        db.collection("tasks").document(taskId).delete()
    }

    // Importante: Limpar o listener quando o ViewModel morrer
    override fun onCleared() {
        super.onCleared()
        snapshotListener?.remove()
    }
}