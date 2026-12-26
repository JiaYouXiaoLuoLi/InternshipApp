package com.example.internshipapp.data

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

// 电脑当前的局域网 IP；如果 IP 变了要改这里
private const val BASE_URL = "http://192.168.0.101:8000/"

data class UserDto(
    val id: Int,
    val username: String,
    val role: String,
    val displayName: String
)

data class LoginResponseDto(
    val accessToken: String,
    val tokenType: String,
    val user: UserDto
)

data class ApplicationDto(
    val id: Int,
    val studentId: Int,
    val studentUsername: String,
    val studentName: String,
    val company: String,
    val address: String,
    val startDate: String,
    val endDate: String,
    val status: String,
    val teacherId: Int?,
    val reviewedBy: String,
    val teacherComment: String
)

data class CreateApplicationRequest(
    val company: String,
    val address: String,
    val startDate: String,
    val endDate: String
)

data class ReviewRequest(
    val approved: Boolean,
    val comment: String
)

interface ApiService {
    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): LoginResponseDto

    @GET("applications")
    suspend fun getApplications(): List<ApplicationDto>

    @POST("applications")
    suspend fun createApplication(@Body request: CreateApplicationRequest): ApplicationDto

    @PATCH("applications/{id}/review")
    suspend fun reviewApplication(
        @Path("id") id: Int,
        @Body request: ReviewRequest
    ): ApplicationDto
}

object ApiClient {
    @Volatile
    var token: String? = null

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
            token?.let { requestBuilder.header("Authorization", "Bearer $it") }
            chain.proceed(requestBuilder.build())
        }
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    private val gson = GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    val api: ApiService = retrofit.create(ApiService::class.java)
}

fun UserDto.toDomain(): User = User(
    username = username,
    password = "", // 密码由后端验证，本地不保存密码
    role = when (role.lowercase()) {
        "teacher" -> Role.TEACHER
        else -> Role.STUDENT
    },
    displayName = displayName
)

fun ApplicationDto.toDomain(): InternshipApplication = InternshipApplication(
    id = id,
    studentUsername = studentUsername,
    studentName = studentName,
    company = company,
    address = address,
    startDate = startDate,
    endDate = endDate,
    status = when (status.lowercase()) {
        "approved" -> ApplicationStatus.APPROVED
        "rejected" -> ApplicationStatus.REJECTED
        else -> ApplicationStatus.PENDING
    },
    teacherComment = teacherComment,
    reviewedBy = reviewedBy
)