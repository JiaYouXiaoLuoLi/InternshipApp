package com.example.internshipapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.internshipapp.data.Role
import com.example.internshipapp.ui.ApplicationFormScreen
import com.example.internshipapp.ui.LoginScreen
import com.example.internshipapp.ui.StudentHomeScreen
import com.example.internshipapp.ui.TeacherHomeScreen
import com.example.internshipapp.ui.theme.InternshipAppTheme
import com.example.internshipapp.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InternshipAppTheme {
                InternshipApp()
            }
        }
    }
}

@Composable
fun InternshipApp(viewModel: MainViewModel = viewModel()) {
    val user = viewModel.currentUser

    BackHandler(enabled = user != null) {
        if (viewModel.showApplicationForm) {
            viewModel.closeApplicationForm()
        } else {
            viewModel.logout()
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)

        if (user == null) {
            LoginScreen(
                modifier = contentModifier,
                isLoading = viewModel.isLoggingIn,
                errorMessage = viewModel.loginError,
                onLogin = { username, password ->
                    viewModel.login(username, password)
                },
                onClearError = viewModel::clearLoginError
            )
        } else {
            when (user.role) {
                Role.STUDENT -> {
                    if (viewModel.showApplicationForm) {
                        ApplicationFormScreen(
                            user = user,
                            modifier = contentModifier,
                            onCancel = viewModel::closeApplicationForm,
                            onSubmit = viewModel::submitApplication,
                            isSubmitting = viewModel.isSubmittingAction,
                            errorMessage = viewModel.applicationActionError
                        )
                    } else {
                        StudentHomeScreen(
                            user = user,
                            applications = viewModel.applications,
                            modifier = contentModifier,
                            onNewApplication = viewModel::openApplicationForm,
                            onLogout = viewModel::logout,
                            isLoading = viewModel.isLoadingApplications,
                            errorMessage = viewModel.applicationsError,
                            onRetry = viewModel::loadApplications
                        )
                    }
                }

                Role.TEACHER -> TeacherHomeScreen(
                    user = user,
                    applications = viewModel.applications,
                    modifier = contentModifier,
                    onReview = { applicationId, approved, comment ->
                        viewModel.reviewApplication(applicationId, approved, comment)
                    },
                    onLogout = viewModel::logout,
                    isLoading = viewModel.isLoadingApplications,
                    errorMessage = viewModel.applicationsError,
                    actionError = viewModel.applicationActionError,
                    onRetry = viewModel::loadApplications
                )
            }
        }
    }
}