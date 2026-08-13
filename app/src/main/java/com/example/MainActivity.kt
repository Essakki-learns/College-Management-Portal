package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.AppDatabase
import com.example.data.repository.CollegeRepository
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainAppScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.theme.CollegePortalTheme
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.ui.viewmodel.AuthState
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.CollegeViewModel
import com.example.ui.viewmodel.ThemeMode
import com.example.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = CollegeRepository(database.collegeDao())
        val factory = ViewModelFactory(repository)

        setContent {
            val collegeViewModel: CollegeViewModel = viewModel(factory = factory)
            val themeMode by collegeViewModel.themeMode.collectAsState()
            val systemInDark = isSystemInDarkTheme()
            val useDarkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> systemInDark
            }

            CollegePortalTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authViewModel: AuthViewModel = viewModel(factory = factory)

                    val authState by authViewModel.authState.collectAsState()
                    var showRegisterScreen by remember { mutableStateOf(false) }

                    when (val state = authState) {
                        is AuthState.Authenticated -> {
                            MainAppScreen(
                                currentUser = state.user,
                                collegeViewModel = collegeViewModel,
                                onLogout = { authViewModel.logout() }
                            )
                        }
                        else -> {
                            if (showRegisterScreen) {
                                RegisterScreen(
                                    authViewModel = authViewModel,
                                    onNavigateToLogin = { showRegisterScreen = false }
                                )
                            } else {
                                LoginScreen(
                                    authViewModel = authViewModel,
                                    onNavigateToRegister = { showRegisterScreen = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
