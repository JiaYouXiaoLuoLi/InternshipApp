package com.example.internshipapp.data

class InternshipRepository {
    suspend fun login(username: String, password: String): User {
        val response = ApiClient.api.login(username, password)
        ApiClient.token = response.accessToken
        return response.user.toDomain()
    }

    fun logout() {
        ApiClient.token = null
    }

    suspend fun getApplications(): List<InternshipApplication> =
        ApiClient.api.getApplications().map { it.toDomain() }

    suspend fun createApplication(
        company: String,
        address: String,
        startDate: String,
        endDate: String
    ): InternshipApplication =
        ApiClient.api.createApplication(
            CreateApplicationRequest(
                company = company,
                address = address,
                startDate = startDate,
                endDate = endDate
            )
        ).toDomain()

    suspend fun reviewApplication(
        id: Int,
        approved: Boolean,
        comment: String
    ): InternshipApplication =
        ApiClient.api.reviewApplication(
            id = id,
            request = ReviewRequest(approved = approved, comment = comment)
        ).toDomain()
}