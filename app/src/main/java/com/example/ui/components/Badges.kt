package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun RoleBadge(role: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (role.lowercase()) {
        "student" -> RoleStudentBg to RoleStudentText
        "faculty" -> RoleFacultyBg to RoleFacultyText
        "admin" -> RoleAdminBg to RoleAdminText
        "technician", "tech" -> RoleTechBg to RoleTechText
        "hod" -> RoleHodBg to RoleHodText
        else -> RoleStudentBg to RoleStudentText
    }

    Text(
        text = role.uppercase(),
        color = textColor,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .background(bgColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

@Composable
fun GradeBadge(grade: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (grade.uppercase()) {
        "A" -> GradeABg to GradeAText
        "B" -> GradeBBg to GradeBText
        "C" -> GradeCBg to GradeCText
        "D" -> GradeDBg to GradeDText
        "F" -> GradeFBg to GradeFText
        else -> GradeFBg to GradeFText
    }

    Text(
        text = if (grade.isBlank()) "N/A" else "Grade $grade",
        color = textColor,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .background(bgColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}
