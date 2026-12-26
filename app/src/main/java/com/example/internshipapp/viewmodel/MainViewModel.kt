package com.example.internshipapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.internshipapp.data.InternshipApplication
import com.example.internshipapp.data.InternshipRepository
import com.example.internshipapp.data.User
import java.io.IOException
import kotlinx.coroutines.CancellationException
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

    var applications by mutableStateOf<List<InternshipApplication>>(emptyList())
        private set

    var isLoadingApplications by mutableStateOf(false)
        private set

    var applicationsError by mutableStateOf<String?>(null)
        private set

    var showApplicationForm by mutableStateOf(false)
        private set

    var isSubmittingAction by mutableStateOf(false)
        private set

    var applicationActionError by mutableStateOf<String?>(null)
        private set

    fun login(username: String, password: String) {
        if (isLoggingIn) return

        viewModelScope.launch {
            isLoggingIn = true
            loginError = null
            try {
                currentUser = repository.login(username.trim(), password)
                showApplicationForm = false
                applicationActionError = null
                applications = emptyList()
                applicationsError = null
                loadApplicationsInternal()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                loginError = loginErrorMessage(e)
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
        applications = emptyList()
        applicationsError = null
        isLoadingApplications = false
        showApplicationForm = false
        applicationActionError = null
        isSubmittingAction = false
    }

    fun loadApplications() {
        viewModelScope.launch {
            loadApplicationsInternal()
        }
    }

    private suspend fun loadApplicationsInternal() {
        isLoadingApplications = true
        applicationsError = null
        try {
            applications = repository.getApplications()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            applicationsError = errorMessage(e)
        } finally {
            isLoadingApplications = false
        }
    }

    fun openApplicationForm() {
        applicationActionError = null
        showApplicationForm = true
    }

    fun closeApplicationForm() {
        applicationActionError = null
        showApplicationForm = false
    }

    fun submitApplication(
        company: String,
        address: String,
        startDate: String,
        endDate: String
    ) {
        if (isSubmittingAction) return

        viewModelScope.launch {
            isSubmittingAction = true
            applicationActionError = null
            try {
                repository.createApplication(company, address, startDate, endDate)
                showApplicationForm = false
                loadApplicationsInternal()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                applicationActionError = errorMessage(e)
            } finally {
                isSubmittingAction = false
            }
        }
    }

    fun reviewApplication(applicationId: Int, approved: Boolean, comment: String) {
        if (isSubmittingAction) return

        viewModelScope.launch {
            isSubmittingAction = true
            applicationActionError = null
            try {
                repository.reviewApplication(applicationId, approved, comment)
                loadApplicationsInternal()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                applicationActionError = errorMessage(e)
            } finally {
                isSubmittingAction = false
            }
        }
    }

    private fun loginErrorMessage(error: Throwable): String {
        return if (error is HttpException && error.code() == 401) {
            "用户名或密码不正确"
        } else {
            errorMessage(error)
        }
    }

    private fun errorMessage(error: Throwable): String = when (error) {
        is HttpException -> when (error.code()) {
            401 -> "登录状态已失效，请重新登录"
            403 -> "没有权限执行此操作"
            404 -> "申请不存在"
            409 -> "该申请已经审批过"
            422 -> "提交内容不合法，请检查日期等字段"
            else -> "请求失败（服务器返回 ${error.code()}）"
        }

        is IOException -> "连接不上服务器，请检查网络，或确认后端已启动"
        else -> "操作失败：${error.message ?: "未知错误"}"
    }
}