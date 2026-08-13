package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        DepartmentEntity::class,
        StudentEntity::class,
        FacultyEntity::class,
        CourseEntity::class,
        EnrollmentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun collegeDao(): CollegeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "college_portal.db"
                )
                .addCallback(SeedDataCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDataCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateInitialData(database.collegeDao())
                }
            }
        }

        private suspend fun populateInitialData(dao: CollegeDao) {
            // Departments
            val departments = listOf(
                "Computer Science",
                "Electronics",
                "Mechanical",
                "Civil",
                "Chemical"
            )
            departments.forEach { name ->
                dao.insertDepartment(DepartmentEntity(name = name))
            }

            // Demo Users
            dao.insertUser(UserEntity(username = "student1", passwordHash = "password", role = "student", name = "Alice Johnson", email = "alice@edu", department = "Computer Science"))
            dao.insertUser(UserEntity(username = "faculty1", passwordHash = "password", role = "faculty", name = "Dr. Smith", email = "smith@edu", department = "Computer Science"))
            dao.insertUser(UserEntity(username = "admin", passwordHash = "password", role = "admin", name = "Admin User", email = "admin@university.edu", department = "Administration"))
            dao.insertUser(UserEntity(username = "hod.cse", passwordHash = "password", role = "hod", name = "Dr. HOD CSE", email = "hod.cse@university.edu", department = "Computer Science"))
            dao.insertUser(UserEntity(username = "tech", passwordHash = "password", role = "technician", name = "Tech Support", email = "tech@university.edu", department = "IT Support"))

            // Students
            val students = listOf(
                StudentEntity("S001", "Alice Johnson", "Computer Science", 3, "alice@edu"),
                StudentEntity("S002", "Bob Smith", "Computer Science", 2, "bob@edu"),
                StudentEntity("S003", "Carol White", "Electronics", 4, "carol@edu"),
                StudentEntity("S004", "Dave Brown", "Mechanical", 3, "dave@edu"),
                StudentEntity("S005", "Eve Davis", "Computer Science", 1, "eve@edu"),
                StudentEntity("S006", "Frank Wilson", "Civil", 2, "frank@edu"),
                StudentEntity("S007", "Grace Lee", "Electronics", 3, "grace@edu"),
                StudentEntity("S008", "Henry Martinez", "Mechanical", 4, "henry@edu")
            )
            students.forEach { dao.insertStudent(it) }

            // Faculty
            val faculty = listOf(
                FacultyEntity("F001", "Dr. Smith", "Computer Science", "CS101,CS201"),
                FacultyEntity("F002", "Dr. Jones", "Computer Science", "CS102,CS202"),
                FacultyEntity("F003", "Prof. Williams", "Electronics", "EL101,EL201"),
                FacultyEntity("F004", "Dr. Brown", "Mechanical", "ME101,ME201"),
                FacultyEntity("F005", "Prof. Davis", "Civil", "CV101,CV201")
            )
            faculty.forEach { dao.insertFaculty(it) }

            // Courses
            val courses = listOf(
                CourseEntity("CS101", "Programming Fundamentals", "Computer Science", 4, "F001"),
                CourseEntity("CS102", "Data Structures", "Computer Science", 4, "F002"),
                CourseEntity("CS201", "Database Systems", "Computer Science", 3, "F001"),
                CourseEntity("CS202", "Algorithms", "Computer Science", 3, "F002"),
                CourseEntity("EL101", "Circuit Theory", "Electronics", 4, "F003"),
                CourseEntity("EL201", "Digital Electronics", "Electronics", 3, "F003"),
                CourseEntity("ME101", "Thermodynamics", "Mechanical", 4, "F004"),
                CourseEntity("ME201", "Fluid Mechanics", "Mechanical", 3, "F004"),
                CourseEntity("CV101", "Structural Analysis", "Civil", 4, "F005"),
                CourseEntity("CV201", "Geotechnical Engg.", "Civil", 3, "F005")
            )
            courses.forEach { dao.insertCourse(it) }

            // Enrollments
            val enrollments = listOf(
                EnrollmentEntity(studentId = "S001", courseCode = "CS101", grade = "A", attendancePercentage = 85),
                EnrollmentEntity(studentId = "S001", courseCode = "CS102", grade = "B", attendancePercentage = 70),
                EnrollmentEntity(studentId = "S001", courseCode = "CS201", grade = "A", attendancePercentage = 90),
                EnrollmentEntity(studentId = "S002", courseCode = "CS101", grade = "B", attendancePercentage = 60),
                EnrollmentEntity(studentId = "S002", courseCode = "CS102", grade = "C", attendancePercentage = 55),
                EnrollmentEntity(studentId = "S003", courseCode = "EL101", grade = "A", attendancePercentage = 95),
                EnrollmentEntity(studentId = "S003", courseCode = "EL201", grade = "B", attendancePercentage = 80),
                EnrollmentEntity(studentId = "S004", courseCode = "ME101", grade = "C", attendancePercentage = 75),
                EnrollmentEntity(studentId = "S004", courseCode = "ME201", grade = "B", attendancePercentage = 65),
                EnrollmentEntity(studentId = "S005", courseCode = "CS101", grade = "A", attendancePercentage = 92),
                EnrollmentEntity(studentId = "S005", courseCode = "CS102", grade = "A", attendancePercentage = 88),
                EnrollmentEntity(studentId = "S006", courseCode = "CV101", grade = "B", attendancePercentage = 50),
                EnrollmentEntity(studentId = "S007", courseCode = "EL101", grade = "B", attendancePercentage = 78),
                EnrollmentEntity(studentId = "S007", courseCode = "EL201", grade = "A", attendancePercentage = 85),
                EnrollmentEntity(studentId = "S008", courseCode = "ME101", grade = "A", attendancePercentage = 90),
                EnrollmentEntity(studentId = "S008", courseCode = "ME201", grade = "A", attendancePercentage = 95)
            )
            enrollments.forEach { dao.insertEnrollment(it) }
        }
    }
}
