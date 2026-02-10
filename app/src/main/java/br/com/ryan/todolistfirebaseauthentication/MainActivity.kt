package br.com.ryan.todolistfirebaseauthentication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.ryan.todolistfirebaseauthentication.ui.screens.HomeScreen
import br.com.ryan.todolistfirebaseauthentication.ui.screens.LoginScreen
import br.com.ryan.todolistfirebaseauthentication.ui.screens.TaskDetailScreen
import br.com.ryan.todolistfirebaseauthentication.viewmodel.AuthViewModel
import br.com.ryan.todolistfirebaseauthentication.viewmodel.TaskViewModel
import androidx.compose.runtime.collectAsState

// Importe o tema do seu projeto se houver

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Use o tema do seu projeto aqui, ex: ToDoListTheme { ... }
            Surface(color = MaterialTheme.colorScheme.background) {
                val navController = rememberNavController()

                // Instancia os ViewModels.
                // O `viewModel()` garante que sobrevivam a rotações de tela.
                val authViewModel: AuthViewModel = viewModel()
                // O TaskViewModel só deve ser criado quando tiver usuário,
                // mas para simplificar vamos criar aqui e ele lida com userId nulo internamente
                val taskViewModel: TaskViewModel = viewModel()

                // Define a tela inicial baseada se já existe usuário logado
                val startDestination = if (authViewModel.uiState.collectAsState().value.currentUser != null) "home" else "login"

                NavHost(navController = navController, startDestination = startDestination) {

                    // Rota de Login
                    composable("login") {
                        LoginScreen(
                            authViewModel = authViewModel,
                            onLoginSuccess = {
                                // Navega para home e limpa a pilha para não voltar ao login com "voltar"
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    // Rota da Home
                    composable("home") {
                        HomeScreen(
                            authViewModel = authViewModel,
                            taskViewModel = taskViewModel,
                            onTaskClick = { taskId -> navController.navigate("detail/$taskId") },
                            onAddClick = { navController.navigate("detail/new") },
                            onLoggedOut = {
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }

                    // Rota de Detalhes (aceita um argumento taskId)
                    composable(
                        "detail/{taskId}",
                        arguments = listOf(navArgument("taskId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val taskIdArg = backStackEntry.arguments?.getString("taskId")
                        // Se for "new", passamos null
                        val taskId = if (taskIdArg == "new") null else taskIdArg

                        TaskDetailScreen(
                            taskId = taskId,
                            taskViewModel = taskViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}