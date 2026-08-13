package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow

class CollegeRepository(private val dao: CollegeDao) {

    // Auth & Users
    suspend fun login(username: String, password: String): UserEntity? {
        return dao.login(username, password)
    }

    suspend fun getUserByUsername(username: String): UserEntity? {
        return dao.getUserByUsername(username)
    }

    suspend fun registerUser(user: UserEntity): Long {
        return dao.insertUser(user)
    }

    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()

    // Departments
    val allDepartments: Flow<List<DepartmentEntity>> = dao.getAllDepartments()

    suspend fun addDepartment(name: String): Long {
        return dao.insertDepartment(DepartmentEntity(name = name))
    }

    suspend fun deleteDepartment(id: Long) {
        dao.deleteDepartment(id)
    }

    // Students
    val allStudents: Flow<List<StudentEntity>> = dao.getAllStudents()

    suspend fun getStudentById(id: String): StudentEntity? {
        return dao.getStudentById(id)
    }

    suspend fun saveStudent(student: StudentEntity) {
        dao.insertStudent(student)
    }

    suspend fun deleteStudent(student: StudentEntity) {
        dao.deleteStudent(student)
    }

    // Faculty
    val allFaculty: Flow<List<FacultyEntity>> = dao.getAllFaculty()

    suspend fun getFacultyById(id: String): FacultyEntity? {
        return dao.getFacultyById(id)
    }

    suspend fun saveFaculty(faculty: FacultyEntity) {
        dao.insertFaculty(faculty)
    }

    suspend fun deleteFaculty(faculty: FacultyEntity) {
        dao.deleteFaculty(faculty)
    }

    // Courses
    val allCourses: Flow<List<CourseEntity>> = dao.getAllCourses()

    suspend fun getCourseByCode(code: String): CourseEntity? {
        return dao.getCourseByCode(code)
    }

    suspend fun saveCourse(course: CourseEntity) {
        dao.insertCourse(course)
    }

    suspend fun deleteCourse(course: CourseEntity) {
        dao.deleteCourse(course)
    }

    // Enrollments
    val allEnrollments: Flow<List<EnrollmentEntity>> = dao.getAllEnrollments()

    fun getStudentEnrollments(studentId: String): Flow<List<EnrollmentEntity>> {
        return dao.getEnrollmentsForStudent(studentId)
    }

    suspend fun saveEnrollment(enrollment: EnrollmentEntity) {
        dao.insertEnrollment(enrollment)
    }

    suspend fun deleteEnrollment(studentId: String, courseCode: String) {
        dao.deleteEnrollment(studentId, courseCode)
    }
}
