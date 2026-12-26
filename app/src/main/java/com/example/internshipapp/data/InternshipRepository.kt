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
}