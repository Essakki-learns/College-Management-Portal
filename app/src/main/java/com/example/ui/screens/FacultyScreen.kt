package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.FacultyEntity
import com.example.data.db.UserEntity
import com.example.ui.components.AddEditFacultyDialog
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PurpleFab
import com.example.ui.theme.PurpleFabText
import com.example.ui.theme.TealAccent
import com.example.ui.viewmodel.CollegeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyScreen(
    currentUser: UserEntity,
    collegeViewModel: CollegeViewModel
) {
    val facultyList by collegeViewModel.faculty.collectAsState()
    val departments by collegeViewModel.departments.collectAsState()

    val searchQuery by collegeViewModel.facultySearch.collectAsState()
    val selectedDeptFilter by collegeViewModel.facultyDeptFilter.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var facultyToEdit by remember { mutableStateOf<FacultyEntity?>(null) }
    var filterMenuExpanded by remember { mutableStateOf(false) }

    val canManage = remember(currentUser.role) {
        val r = currentUser.role.lowercase()
        r == "admin" || r == "hod" || r == "technician"
    }

    val deptNames = remember(departments) { departments.map { it.name } }

    val filteredFaculty = remember(facultyList, searchQuery, selectedDeptFilter) {
        facultyList.filter { f ->
            val matchesSearch = searchQuery.isBlank() ||
                    f.name.contains(searchQuery, ignoreCase = true) ||
                    f.facultyId.contains(searchQuery, ignoreCase = true)
            val matchesDept = selectedDeptFilter == "all" || f.department.equals(selectedDeptFilter, ignoreCase = true)
            matchesSearch && matchesDept
        }
    }

    Scaffold(
        floatingActionButton = {
            if (canManage) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = PurpleFab,
                    contentColor = PurpleFabText,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Add Faculty")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Faculty Members",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "${filteredFaculty.size} professors & instructors",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            // Search and Filter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { collegeViewModel.updateFacultySearch(it) },
                    placeholder = { Text("Search by faculty name or ID...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { collegeViewModel.updateFacultySearch("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )

                // Filter Dropdown
                ExposedDropdownMenuBox(
                    expanded = filterMenuExpanded,
                    onExpandedChange = { filterMenuExpanded = !filterMenuExpanded }
                ) {
                    IconButton(
                        onClick = { filterMenuExpanded = true },
                        modifier = Modifier.menuAnchor()
                    ) {
                        BadgedBox(
                            badge = {
                                if (selectedDeptFilter != "all") {
                                    Badge { Text("1") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.FilterList, contentDescription = "Filter")
                        }
                    }
                    ExposedDropdownMenu(
                        expanded = filterMenuExpanded,
                        onDismissRequest = { filterMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Departments") },
                            onClick = {
                                collegeViewModel.updateFacultyDeptFilter("all")
                                filterMenuExpanded = false
                            }
                        )
                        deptNames.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept) },
                                onClick = {
                                    collegeViewModel.updateFacultyDeptFilter(dept)
                                    filterMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (filteredFaculty.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No faculty members match your criteria.", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredFaculty, key = { it.facultyId }) { faculty ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = faculty.name.firstOrNull()?.uppercase() ?: "F",
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    fontSize = 18.sp
                                                )
                                            }
                                        }

                                        Column {
                                            Text(
                                                text = faculty.name,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                            Text(
                                                text = "ID: ${faculty.facultyId} • ${faculty.department}",
                                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            )
                                        }
                                    }

                                    if (canManage) {
                                        Row {
                                            IconButton(onClick = { facultyToEdit = faculty }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit Faculty", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            IconButton(onClick = { collegeViewModel.deleteFaculty(faculty) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete Faculty", tint = Color.Red.copy(alpha = 0.7f))
                                            }
                                        }
                                    }
                                }

                                if (faculty.coursesTaught.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Book,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Assigned Courses: ${faculty.coursesTaught}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Faculty Dialog
    if (showAddDialog) {
        AddEditFacultyDialog(
            departments = deptNames,
            onDismiss = { showAddDialog = false },
            onSave = { id, name, dept, courses ->
                collegeViewModel.saveFaculty(id, name, dept, courses)
                showAddDialog = false
            }
        )
    }

    // Edit Faculty Dialog
    facultyToEdit?.let { faculty ->
        AddEditFacultyDialog(
            initialId = faculty.facultyId,
            initialName = faculty.name,
            initialDept = faculty.department,
            initialCourses = faculty.coursesTaught,
            departments = deptNames,
            onDismiss = { facultyToEdit = null },
            onSave = { id, name, dept, courses ->
                collegeViewModel.saveFaculty(id, name, dept, courses)
                facultyToEdit = null
            }
        )
    }
}
