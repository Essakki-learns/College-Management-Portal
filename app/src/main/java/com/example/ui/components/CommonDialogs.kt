package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditStudentDialog(
    initialId: String = "",
    initialName: String = "",
    initialDept: String = "Computer Science",
    initialYear: Int = 1,
    initialEmail: String = "",
    departments: List<String>,
    onDismiss: () -> Unit,
    onSave: (id: String, name: String, dept: String, year: Int, email: String) -> Unit
) {
    var id by remember { mutableStateOf(initialId) }
    var name by remember { mutableStateOf(initialName) }
    var selectedDept by remember { mutableStateOf(if (departments.contains(initialDept)) initialDept else departments.firstOrNull() ?: "Computer Science") }
    var yearStr by remember { mutableStateOf(initialYear.toString()) }
    var email by remember { mutableStateOf(initialEmail) }
    var deptExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialId.isEmpty()) "Add New Student" else "Edit Student") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text("Student ID (e.g. S009)") },
                    enabled = initialId.isEmpty(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = deptExpanded,
                    onExpandedChange = { deptExpanded = !deptExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedDept,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = deptExpanded,
                        onDismissRequest = { deptExpanded = false }
                    ) {
                        departments.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept) },
                                onClick = {
                                    selectedDept = dept
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = yearStr,
                    onValueChange = { yearStr = it },
                    label = { Text("Academic Year (1-4)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (id.isNotBlank() && name.isNotBlank()) {
                        onSave(id.trim(), name.trim(), selectedDept, yearStr.toIntOrNull() ?: 1, email.ifBlank { "${id.lowercase()}@edu" })
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCourseDialog(
    initialCode: String = "",
    initialName: String = "",
    initialDept: String = "Computer Science",
    initialCredits: Int = 3,
    initialFacultyId: String = "F001",
    departments: List<String>,
    facultyList: List<Pair<String, String>>, // (id, name)
    onDismiss: () -> Unit,
    onSave: (code: String, name: String, dept: String, credits: Int, facultyId: String) -> Unit
) {
    var code by remember { mutableStateOf(initialCode) }
    var name by remember { mutableStateOf(initialName) }
    var selectedDept by remember { mutableStateOf(if (departments.contains(initialDept)) initialDept else departments.firstOrNull() ?: "Computer Science") }
    var creditsStr by remember { mutableStateOf(initialCredits.toString()) }
    var selectedFacultyId by remember { mutableStateOf(initialFacultyId) }
    var deptExpanded by remember { mutableStateOf(false) }
    var facultyExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialCode.isEmpty()) "Add New Course" else "Edit Course") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Course Code (e.g. CS301)") },
                    enabled = initialCode.isEmpty(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Course Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = deptExpanded,
                    onExpandedChange = { deptExpanded = !deptExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedDept,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = deptExpanded,
                        onDismissRequest = { deptExpanded = false }
                    ) {
                        departments.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept) },
                                onClick = {
                                    selectedDept = dept
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = creditsStr,
                    onValueChange = { creditsStr = it },
                    label = { Text("Credits") },
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = facultyExpanded,
                    onExpandedChange = { facultyExpanded = !facultyExpanded }
                ) {
                    val currentFacName = facultyList.find { it.first == selectedFacultyId }?.second ?: "Select Faculty"
                    OutlinedTextField(
                        value = currentFacName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assigned Faculty") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = facultyExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = facultyExpanded,
                        onDismissRequest = { facultyExpanded = false }
                    ) {
                        facultyList.forEach { (fId, fName) ->
                            DropdownMenuItem(
                                text = { Text("$fName ($fId)") },
                                onClick = {
                                    selectedFacultyId = fId
                                    facultyExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (code.isNotBlank() && name.isNotBlank()) {
                        onSave(code.trim().uppercase(), name.trim(), selectedDept, creditsStr.toIntOrNull() ?: 3, selectedFacultyId)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditFacultyDialog(
    initialId: String = "",
    initialName: String = "",
    initialDept: String = "Computer Science",
    initialCourses: String = "",
    departments: List<String>,
    onDismiss: () -> Unit,
    onSave: (id: String, name: String, dept: String, courses: String) -> Unit
) {
    var id by remember { mutableStateOf(initialId) }
    var name by remember { mutableStateOf(initialName) }
    var selectedDept by remember { mutableStateOf(if (departments.contains(initialDept)) initialDept else departments.firstOrNull() ?: "Computer Science") }
    var coursesTaught by remember { mutableStateOf(initialCourses) }
    var deptExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialId.isEmpty()) "Add Faculty Member" else "Edit Faculty") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text("Faculty ID (e.g. F006)") },
                    enabled = initialId.isEmpty(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Faculty Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = deptExpanded,
                    onExpandedChange = { deptExpanded = !deptExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedDept,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = deptExpanded,
                        onDismissRequest = { deptExpanded = false }
                    ) {
                        departments.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept) },
                                onClick = {
                                    selectedDept = dept
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = coursesTaught,
                    onValueChange = { coursesTaught = it },
                    label = { Text("Courses Taught (comma separated e.g. CS101,CS201)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (id.isNotBlank() && name.isNotBlank()) {
                        onSave(id.trim(), name.trim(), selectedDept, coursesTaught.trim())
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddDepartmentDialog(
    onDismiss: () -> Unit,
    onSave: (name: String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Department") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Department Name") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name.trim())
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradeAttendanceDialog(
    studentName: String,
    studentId: String,
    courses: List<Pair<String, String>>, // (code, name)
    initialCourseCode: String = "",
    initialGrade: String = "A",
    initialAttendance: Int = 85,
    onDismiss: () -> Unit,
    onSave: (courseCode: String, grade: String, attendance: Int) -> Unit
) {
    var selectedCourseCode by remember { mutableStateOf(if (initialCourseCode.isNotEmpty()) initialCourseCode else courses.firstOrNull()?.first ?: "") }
    var selectedGrade by remember { mutableStateOf(initialGrade) }
    var attendanceStr by remember { mutableStateOf(initialAttendance.toString()) }
    var courseExpanded by remember { mutableStateOf(false) }

    val grades = listOf("A", "B", "C", "D", "F")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Grade & Attendance") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Student: $studentName ($studentId)", style = MaterialTheme.typography.bodyMedium)

                ExposedDropdownMenuBox(
                    expanded = courseExpanded,
                    onExpandedChange = { courseExpanded = !courseExpanded }
                ) {
                    val currentCourse = courses.find { it.first == selectedCourseCode }
                    OutlinedTextField(
                        value = if (currentCourse != null) "${currentCourse.second} (${currentCourse.first})" else "Select Course",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Course") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courseExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = courseExpanded,
                        onDismissRequest = { courseExpanded = false }
                    ) {
                        courses.forEach { (cCode, cName) ->
                            DropdownMenuItem(
                                text = { Text("$cName ($cCode)") },
                                onClick = {
                                    selectedCourseCode = cCode
                                    courseExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Grade", style = MaterialTheme.typography.labelLarge)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    grades.forEach { g ->
                        FilterChip(
                            selected = selectedGrade == g,
                            onClick = { selectedGrade = g },
                            label = { Text(g) }
                        )
                    }
                }

                OutlinedTextField(
                    value = attendanceStr,
                    onValueChange = { attendanceStr = it },
                    label = { Text("Attendance Percentage (0-100)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedCourseCode.isNotBlank()) {
                        val att = attendanceStr.toIntOrNull()?.coerceIn(0, 100) ?: 80
                        onSave(selectedCourseCode, selectedGrade, att)
                    }
                }
            ) {
                Text("Save Record")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
