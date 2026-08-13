package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.*
import com.example.data.repository.CollegeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class CollegeViewModel(private val repository: CollegeRepository) : ViewModel() {

    // Theme Mode State
    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    // Reactive StateFlows
    val departments: StateFlow<List<DepartmentEntity>> = repository.allDepartments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val students: StateFlow<List<StudentEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val faculty: StateFlow<List<FacultyEntity>> = repository.allFaculty
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val courses: StateFlow<List<CourseEntity>> = repository.allCourses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enrollments: StateFlow<List<EnrollmentEntity>> = repository.allEnrollments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val users: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search and filter state
    private val _courseSearch = MutableStateFlow("")
    val courseSearch = _courseSearch.asStateFlow()

    private val _courseDeptFilter = MutableStateFlow("all")
    val courseDeptFilter = _courseDeptFilter.asStateFlow()

    private val _studentSearch = MutableStateFlow("")
    val studentSearch = _studentSearch.asStateFlow()

    private val _studentDeptFilter = MutableStateFlow("all")
    val studentDeptFilter = _studentDeptFilter.asStateFlow()

    private val _facultySearch = MutableStateFlow("")
    val facultySearch = _facultySearch.asStateFlow()

    private val _facultyDeptFilter = MutableStateFlow("all")
    val facultyDeptFilter = _facultyDeptFilter.asStateFlow()

    fun updateCourseSearch(query: String) { _courseSearch.value = query }
    fun updateCourseDeptFilter(dept: String) { _courseDeptFilter.value = dept }

    fun updateStudentSearch(query: String) { _studentSearch.value = query }
    fun updateStudentDeptFilter(dept: String) { _studentDeptFilter.value = dept }

    fun updateFacultySearch(query: String) { _facultySearch.value = query }
    fun updateFacultyDeptFilter(dept: String) { _facultyDeptFilter.value = dept }

    // CRUD - Students
    fun saveStudent(id: String, name: String, department: String, year: Int, email: String) {
        viewModelScope.launch {
            repository.saveStudent(StudentEntity(id, name, department, year, email))
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    // CRUD - Faculty
    fun saveFaculty(id: String, name: String, department: String, coursesTaught: String) {
        viewModelScope.launch {
            repository.saveFaculty(FacultyEntity(id, name, department, coursesTaught))
        }
    }

    fun deleteFaculty(faculty: FacultyEntity) {
        viewModelScope.launch {
            repository.deleteFaculty(faculty)
        }
    }

    // CRUD - Courses
    fun saveCourse(code: String, name: String, department: String, credits: Int, facultyId: String) {
        viewModelScope.launch {
            repository.saveCourse(CourseEntity(code, name, department, credits, facultyId))
        }
    }

    fun deleteCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.deleteCourse(course)
        }
    }

    // CRUD - Departments
    fun addDepartment(name: String) {
        viewModelScope.launch {
            repository.addDepartment(name)
        }
    }

    fun deleteDepartment(id: Long) {
        viewModelScope.launch {
            repository.deleteDepartment(id)
        }
    }

    // CRUD - Enrollments
    fun saveEnrollment(studentId: String, courseCode: String, grade: String, attendance: Int) {
        viewModelScope.launch {
            repository.saveEnrollment(
                EnrollmentEntity(
                    studentId = studentId,
                    courseCode = courseCode,
                    grade = grade,
                    attendancePercentage = attendance
                )
            )
        }
    }
}
