package com.example.internshipapp.data

import androidx.compose.runtime.mutableStateListOf

object ApplicationStore {
    private val applications = mutableStateListOf<InternshipApplication>()
    private var nextId = 1

    fun allApplications(): List<InternshipApplication> = applications

    fun applicationsForStudent(username: String): List<InternshipApplication> =
        applications.filter { it.studentUsername == username }

    fun addApplication(
        student: User,
        company: String,
        address: String,
        startDate: String,
        endDate: String
    ) {
        applications.add(
            InternshipApplication(
                id = nextId++,
                studentUsername = student.username,
                studentName = student.displayName,
                company = company,
                address = address,
                startDate = startDate,
                endDate = endDate
            )
        )
    }

    fun reviewApplication(
        applicationId: Int,
        teacher: User,
        approved: Boolean,
        comment: String
    ) {
        val index = applications.indexOfFirst { it.id == applicationId }
        if (index == -1) return

        val application = applications[index]
        if (application.status != ApplicationStatus.PENDING) return

        applications[index] = application.copy(
            status = if (approved) ApplicationStatus.APPROVED else ApplicationStatus.REJECTED,
            teacherComment = comment.trim(),
            reviewedBy = teacher.displayName
        )
    }
}