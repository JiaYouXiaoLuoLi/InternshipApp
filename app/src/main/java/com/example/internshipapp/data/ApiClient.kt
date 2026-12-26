package com.example.internshipapp.data

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

// 电脑当前的局域网 IP；以后 IP 变了要改这里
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

interface ApiService {
    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): LoginResponseDto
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
    password = "", // 密码由后端验证，本地不再保存密码
    role = when (role.lowercase()) {
        "teacher" -> Role.TEACHER
        else -> Role.STUDENT
    },
    displayName = displayName
)