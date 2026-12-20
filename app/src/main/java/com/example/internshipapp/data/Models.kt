package com.example.internshipapp.data

enum class Role {
    STUDENT,
    TEACHER
}

enum class ApplicationStatus(val label: String) {
    PENDING("待审批"),
    APPROVED("已通过"),
    REJECTED("已拒绝")
}

data class User(
    val username: String,
    val password: String,
    val role: Role,
    val displayName: String
)

data class InternshipApplication(
    val id: Int,
    val studentUsername: String,
    val studentName: String,
    val company: String,
    val address: String,
    val startDate: String,
    val endDate: String,
    val status: ApplicationStatus = ApplicationStatus.PENDING,
    val teacherComment: String = "",
    val reviewedBy: String = ""
)