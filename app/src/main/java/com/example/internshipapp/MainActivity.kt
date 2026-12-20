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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.internshipapp.data.ApplicationStore
import com.example.internshipapp.data.Role
import com.example.internshipapp.data.User
import com.example.internshipapp.ui.ApplicationFormScreen
import com.example.internshipapp.ui.LoginScreen
import com.example.internshipapp.ui.StudentHomeScreen
import com.example.internshipapp.ui.TeacherHomeScreen
import com.example.internshipapp.ui.theme.InternshipAppTheme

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
fun InternshipApp() {
    var currentUser by remember { mutableStateOf<User?>(null) }
    var showApplicationForm by remember { mutableStateOf(false) }

    BackHandler(enabled = currentUser != null) {
        if (showApplicationForm) {
            showApplicationForm = false
        } else {
            currentUser = null
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        val user = currentUser

        if (user == null) {
            LoginScreen(
                modifier = contentModifier,
                onLoginSuccess = {
                    currentUser = it
                    showApplicationForm = false
                }
            )
        } else {
            when (user.role) {
                Role.STUDENT -> {
                    if (showApplicationForm) {
                        ApplicationFormScreen(
                            user = user,
                            modifier = contentModifier,
                            onCancel = { showApplicationForm = false },
                            onSubmit = { company, address, startDate, endDate ->
                                ApplicationStore.addApplication(
                                    student = user,
                                    company = company,
                                    address = address,
                                    startDate = startDate,
                                    endDate = endDate
                                )
                                showApplicationForm = false
                            }
                        )
                    } else {
                        StudentHomeScreen(
                            user = user,
                            applications = ApplicationStore.applicationsForStudent(user.username),
                            modifier = contentModifier,
                            onNewApplication = { showApplicationForm = true },
                            onLogout = {
                                showApplicationForm = false
                                currentUser = null
                            }
                        )
                    }
                }

                Role.TEACHER -> TeacherHomeScreen(
                    user = user,
                    applications = ApplicationStore.allApplications(),
                    modifier = contentModifier,
                    onReview = { applicationId, approved, comment ->
                        ApplicationStore.reviewApplication(
                            applicationId = applicationId,
                            teacher = user,
                            approved = approved,
                            comment = comment
                        )
                    },
                    onLogout = { currentUser = null }
                )
            }
        }
    }
}