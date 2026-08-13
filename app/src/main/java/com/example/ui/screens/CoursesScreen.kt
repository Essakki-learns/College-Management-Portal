package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.db.CourseEntity
import com.example.data.db.UserEntity
import com.example.ui.components.AddEditCourseDialog
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PurpleFab
import com.example.ui.theme.PurpleFabText
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealLightBg
import com.example.ui.viewmodel.CollegeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(
    currentUser: UserEntity,
    collegeViewModel: CollegeViewModel
) {
    val courses by collegeViewModel.courses.collectAsState()
    val departments by collegeViewModel.departments.collectAsState()
    val facultyList by collegeViewModel.faculty.collectAsState()

    val searchQuery by collegeViewModel.courseSearch.collectAsState()
    val selectedDeptFilter by collegeViewModel.courseDeptFilter.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var courseToEdit by remember { mutableStateOf<CourseEntity?>(null) }
    var filterMenuExpanded by remember { mutableStateOf(false) }

    val canManage = remember(currentUser.role) {
        val r = currentUser.role.lowercase()
        r == "admin" || r == "hod" || r == "technician" || r == "faculty"
    }

    val deptNames = remember(departments) { departments.map { it.name } }
    val facultyPairs = remember(facultyList) { facultyList.map { it.facultyId to it.name } }

    val filteredCourses = remember(courses, searchQuery, selectedDeptFilter) {
        courses.filter { c ->
            val matchesSearch = searchQuery.isBlank() ||
                    c.name.contains(searchQuery, ignoreCase = true) ||
                    c.code.contains(searchQuery, ignoreCase = true)
            val matchesDept = selectedDeptFilter == "all" || c.department.equals(selectedDeptFilter, ignoreCase = true)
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
                    Icon(Icons.Default.Add, contentDescription = "Add Course")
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
                        text = "Courses Catalog",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "${filteredCourses.size} courses found",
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
                    onValueChange = { collegeViewModel.updateCourseSearch(it) },
                    placeholder = { Text("Search by course name or code...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { collegeViewModel.updateCourseSearch("") }) {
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
                                collegeViewModel.updateCourseDeptFilter("all")
                                filterMenuExpanded = false
                            }
                        )
                        deptNames.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept) },
                                onClick = {
                                    collegeViewModel.updateCourseDeptFilter(dept)
                                    filterMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (filteredCourses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No courses match your criteria.", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredCourses, key = { it.code }) { course ->
                        val assignedFaculty = facultyList.find { it.facultyId == course.facultyId }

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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = course.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                        Text(
                                            text = course.code,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "${course.credits} Credits",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Department: ${course.department}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        )
                                        Text(
                                            text = "Faculty: ${assignedFaculty?.name ?: "Unassigned"}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface)
                                        )
                                    }

                                    if (canManage) {
                                        Row {
                                            IconButton(onClick = { courseToEdit = course }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit Course", tint = TealAccent)
                                            }
                                            IconButton(onClick = { collegeViewModel.deleteCourse(course) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete Course", tint = Color.Red.copy(alpha = 0.7f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Course Dialog
    if (showAddDialog) {
        AddEditCourseDialog(
            departments = deptNames,
            facultyList = facultyPairs,
            onDismiss = { showAddDialog = false },
            onSave = { code, name, dept, credits, fId ->
                collegeViewModel.saveCourse(code, name, dept, credits, fId)
                showAddDialog = false
            }
        )
    }

    // Edit Course Dialog
    courseToEdit?.let { course ->
        AddEditCourseDialog(
            initialCode = course.code,
            initialName = course.name,
            initialDept = course.department,
            initialCredits = course.credits,
            initialFacultyId = course.facultyId,
            departments = deptNames,
            facultyList = facultyPairs,
            onDismiss = { courseToEdit = null },
            onSave = { code, name, dept, credits, fId ->
                collegeViewModel.saveCourse(code, name, dept, credits, fId)
                courseToEdit = null
            }
        )
    }
}
