package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.UserEntity
import com.example.ui.components.RoleBadge
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TealAccent
import com.example.ui.viewmodel.CollegeViewModel

enum class NavigationDestination(val label: String, val icon: ImageVector) {
    Dashboard("Dashboard", Icons.Default.Dashboard),
    Courses("Courses", Icons.Default.MenuBook),
    Students("Students", Icons.Default.School),
    Faculty("Faculty", Icons.Default.Person),
    Admin("Admin", Icons.Default.Settings),
    Profile("Profile", Icons.Default.AccountCircle)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    currentUser: UserEntity,
    collegeViewModel: CollegeViewModel,
    onLogout: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(NavigationDestination.Dashboard) }

    val role = currentUser.role.lowercase()
    val showAdminTab = role == "admin" || role == "hod" || role == "technician"

    val navItems = remember(showAdminTab) {
        if (showAdminTab) {
            NavigationDestination.entries
        } else {
            NavigationDestination.entries.filter { it != NavigationDestination.Admin }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CollegeMS Portal",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = currentScreen.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                },
                actions = {
                    RoleBadge(role = currentUser.role, modifier = Modifier.padding(end = 12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = NavyPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFF3EDF7),
                contentColor = Color(0xFF1D192B),
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                navItems.forEach { item ->
                    val selected = currentScreen == item
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentScreen = item },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1D192B),
                            selectedTextColor = Color(0xFF1D192B),
                            indicatorColor = Color(0xFFE8DEF8),
                            unselectedIconColor = Color(0xFF49454F),
                            unselectedTextColor = Color(0xFF49454F)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                NavigationDestination.Dashboard -> DashboardScreen(
                    currentUser = currentUser,
                    collegeViewModel = collegeViewModel,
                    onNavigateToCourses = { currentScreen = NavigationDestination.Courses },
                    onNavigateToStudents = { currentScreen = NavigationDestination.Students },
                    onNavigateToFaculty = { currentScreen = NavigationDestination.Faculty },
                    onNavigateToAdmin = { currentScreen = NavigationDestination.Admin }
                )
                NavigationDestination.Courses -> CoursesScreen(
                    currentUser = currentUser,
                    collegeViewModel = collegeViewModel
                )
                NavigationDestination.Students -> StudentsScreen(
                    currentUser = currentUser,
                    collegeViewModel = collegeViewModel
                )
                NavigationDestination.Faculty -> FacultyScreen(
                    currentUser = currentUser,
                    collegeViewModel = collegeViewModel
                )
                NavigationDestination.Admin -> AdminScreen(
                    currentUser = currentUser,
                    collegeViewModel = collegeViewModel
                )
                NavigationDestination.Profile -> ProfileScreen(
                    currentUser = currentUser,
                    onLogout = onLogout
                )
            }
        }
    }
}
