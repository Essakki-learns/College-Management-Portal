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
import com.example.data.db.StudentEntity
import com.example.data.db.UserEntity
import com.example.ui.components.AddEditStudentDialog
import com.example.ui.components.GradeAttendanceDialog
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PurpleFab
import com.example.ui.theme.PurpleFabText
import com.example.ui.theme.TealAccent
import com.example.ui.viewmodel.CollegeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsScreen(
    currentUser: UserEntity,
    collegeViewModel: CollegeViewModel
) {
    val students by collegeViewModel.students.collectAsState()
    val departments by collegeViewModel.departments.collectAsState()
    val courses by collegeViewModel.courses.collectAsState()

    val searchQuery by collegeViewModel.studentSearch.collectAsState()
    val selectedDeptFilter by collegeViewModel.studentDeptFilter.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var studentToEdit by remember { mutableStateOf<StudentEntity?>(null) }
    var studentToGrade by remember { mutableStateOf<StudentEntity?>(null) }
    var filterMenuExpanded by remember { mutableStateOf(false) }

    val canManage = remember(currentUser.role) {
        val r = currentUser.role.lowercase()
        r == "admin" || r == "hod" || r == "technician" || r == "faculty"
    }

    val deptNames = remember(departments) { departments.map { it.name } }
    val coursePairs = remember(courses) { courses.map { it.code to it.name } }

    val filteredStudents = remember(students, searchQuery, selectedDeptFilter) {
        students.filter { s ->
            val matchesSearch = searchQuery.isBlank() ||
                    s.name.contains(searchQuery, ignoreCase = true) ||
                    s.studentId.contains(searchQuery, ignoreCase = true)
            val matchesDept = selectedDeptFilter == "all" || s.department.equals(selectedDeptFilter, ignoreCase = true)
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
                    Icon(Icons.Default.PersonAdd, contentDescription = "Add Student")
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
                        text = "Students Directory",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "${filteredStudents.size} enrolled students",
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
                    onValueChange = { collegeViewModel.updateStudentSearch(it) },
                    placeholder = { Text("Search by student name or ID...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { collegeViewModel.updateStudentSearch("") }) {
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
                                collegeViewModel.updateStudentDeptFilter("all")
                                filterMenuExpanded = false
                            }
                        )
                        deptNames.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept) },
                                onClick = {
                                    collegeViewModel.updateStudentDeptFilter(dept)
                                    filterMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.School, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No students match your criteria.", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredStudents, key = { it.studentId }) { student ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = student.name.firstOrNull()?.uppercase() ?: "S",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontSize = 18.sp
                                            )
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                        Text(
                                            text = "ID: ${student.studentId} • Year ${student.year}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                        )
                                        Text(
                                            text = "${student.department} • ${student.email}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        )
                                    }
                                }

                                if (canManage) {
                                    Row {
                                        IconButton(onClick = { studentToGrade = student }) {
                                            Icon(Icons.Default.Grade, contentDescription = "Grade Student", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = { studentToEdit = student }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit Student", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { collegeViewModel.deleteStudent(student) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Student", tint = Color.Red.copy(alpha = 0.7f))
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

    // Add Student Dialog
    if (showAddDialog) {
        AddEditStudentDialog(
            departments = deptNames,
            onDismiss = { showAddDialog = false },
            onSave = { id, name, dept, year, email ->
                collegeViewModel.saveStudent(id, name, dept, year, email)
                showAddDialog = false
            }
        )
    }

    // Edit Student Dialog
    studentToEdit?.let { student ->
        AddEditStudentDialog(
            initialId = student.studentId,
            initialName = student.name,
            initialDept = student.department,
            initialYear = student.year,
            initialEmail = student.email,
            departments = deptNames,
            onDismiss = { studentToEdit = null },
            onSave = { id, name, dept, year, email ->
                collegeViewModel.saveStudent(id, name, dept, year, email)
                studentToEdit = null
            }
        )
    }

    // Grade & Attendance Dialog
    studentToGrade?.let { student ->
        GradeAttendanceDialog(
            studentName = student.name,
            studentId = student.studentId,
            courses = coursePairs,
            onDismiss = { studentToGrade = null },
            onSave = { cCode, grade, att ->
                collegeViewModel.saveEnrollment(student.studentId, cCode, grade, att)
                studentToGrade = null
            }
        )
    }
}
