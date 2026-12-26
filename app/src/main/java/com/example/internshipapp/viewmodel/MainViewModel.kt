package com.example.internshipapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.internshipapp.data.InternshipRepository
import com.example.internshipapp.data.User
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class MainViewModel : ViewModel() {
    private val repository = InternshipRepository()

    var currentUser by mutableStateOf<User?>(null)
        private set

    var isLoggingIn by mutableStateOf(false)
        private set

    var loginError by mutableStateOf<String?>(null)
        private set

    fun login(username: String, password: String) {
        if (isLoggingIn) return

        viewModelScope.launch {
            isLoggingIn = true
            loginError = null
            try {
                currentUser = repository.login(username.trim(), password)
            } catch (e: HttpException) {
                loginError = if (e.code() == 401) {
                    "用户名或密码不正确"
                } else {
                    "登录失败（服务器返回 ${e.code()}）"
                }
            } catch (e: IOException) {
                loginError = "连接不上服务器，请确认后端已启动、手机和电脑在同一个 Wi-Fi"
            } catch (e: Exception) {
                loginError = "登录失败：${e.message ?: "未知错误"}"
            } finally {
                isLoggingIn = false
            }
        }
    }

    fun clearLoginError() {
        loginError = null
    }

    fun logout() {
        repository.logout()
        currentUser = null
        loginError = null
    }
}