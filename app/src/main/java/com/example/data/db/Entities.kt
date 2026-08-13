package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val role: String, // "student", "faculty", "admin", "technician", "hod"
    val name: String,
    val email: String,
    val department: String = ""
)

@Entity(tableName = "departments")
data class DepartmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val studentId: String, // e.g. "S001"
    val name: String,
    val department: String,
    val year: Int,
    val email: String
)

@Entity(tableName = "faculty")
data class FacultyEntity(
    @PrimaryKey val facultyId: String, // e.g. "F001"
    val name: String,
    val department: String,
    val coursesTaught: String // comma separated e.g. "CS101,CS201"
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val code: String, // e.g. "CS101"
    val name: String,
    val department: String,
    val credits: Int,
    val facultyId: String
)

@Entity(tableName = "enrollments")
data class EnrollmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: String,
    val courseCode: String,
    val grade: String, // "A", "B", "C", "D", "F", or ""
    val attendancePercentage: Int // e.g. 85
)
