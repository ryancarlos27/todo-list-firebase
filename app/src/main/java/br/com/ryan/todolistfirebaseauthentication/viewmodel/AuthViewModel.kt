package br.com.ryan.todolistfirebaseauthentication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Estado da tela de autenticação
data class AuthUiState(
    val isLoading: Boolean = false,
    val currentUser: FirebaseUser? = null,
    val error: String? = null
)

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    init {
        // Verifica se já está logado ao iniciar
        _uiState.value = AuthUiState(currentUser = auth.currentUser)
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) return
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener {
                _uiState.value = AuthUiState(currentUser = it.user)
            }
            .addOnFailureListener {
                _uiState.value = AuthUiState(isLoading = false, error = it.message)
            }
    }

    fun register(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) return
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener {
                // Cria e já loga
                _uiState.value = AuthUiState(currentUser = it.user)
            }
            .addOnFailureListener {
                _uiState.value = AuthUiState(isLoading = false, error = it.message)
            }
    }

    fun logout() {
        auth.signOut()
        _uiState.value = AuthUiState(currentUser = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}