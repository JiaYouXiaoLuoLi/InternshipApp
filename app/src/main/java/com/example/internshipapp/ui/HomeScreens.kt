package com.example.internshipapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.internshipapp.data.ApplicationStatus
import com.example.internshipapp.data.InternshipApplication
import com.example.internshipapp.data.User

@Composable
fun StudentHomeScreen(
    user: User,
    applications: List<InternshipApplication>,
    modifier: Modifier = Modifier,
    onNewApplication: () -> Unit,
    onLogout: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {}
) {
    val sortedApplications = applications.sortedByDescending { it.id }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        HomeHeader(
            title = "学生首页",
            user = user,
            onLogout = onLogout
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onNewApplication,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("新建申请")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "我的申请",
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(
                onClick = onRetry,
                enabled = !isLoading
            ) {
                Text(if (isLoading) "刷新中..." else "刷新")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (errorMessage != null) {
            ErrorBanner(message = errorMessage, onRetry = onRetry)
            Spacer(modifier = Modifier.height(8.dp))
        }

        when {
            isLoading && sortedApplications.isEmpty() -> {
                LoadingState(modifier = Modifier.weight(1f))
            }

            sortedApplications.isEmpty() -> {
                if (errorMessage == null) {
                    EmptyState(
                        message = "暂无申请，点击上方“新建申请”开始",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sortedApplications, key = { it.id }) { application ->
                        ApplicationCard(
                            application = application,
                            showStudent = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherHomeScreen(
    user: User,
    applications: List<InternshipApplication>,
    modifier: Modifier = Modifier,
    onReview: (applicationId: Int, approved: Boolean, comment: String) -> Unit,
    onLogout: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    actionError: String? = null,
    onRetry: () -> Unit = {}
) {
    var reviewingApplication by remember { mutableStateOf<InternshipApplication?>(null) }

    val sortedApplications = applications.sortedWith(
        compareBy<InternshipApplication> {
            if (it.status == ApplicationStatus.PENDING) 0 else 1
        }.thenByDescending { it.id }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        HomeHeader(
            title = "老师首页",
            user = user,
            onLogout = onLogout
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "学生申请",
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(
                onClick = onRetry,
                enabled = !isLoading
            ) {
                Text(if (isLoading) "刷新中..." else "刷新")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (errorMessage != null) {
            ErrorBanner(message = errorMessage, onRetry = onRetry)
            Spacer(modifier = Modifier.height(8.dp))
        }
        if (actionError != null) {
            ErrorBanner(message = actionError)
            Spacer(modifier = Modifier.height(8.dp))
        }

        when {
            isLoading && sortedApplications.isEmpty() -> {
                LoadingState(modifier = Modifier.weight(1f))
            }

            sortedApplications.isEmpty() -> {
                if (errorMessage == null) {
                    EmptyState(
                        message = "暂无学生提交的申请",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sortedApplications, key = { it.id }) { application ->
                        ApplicationCard(
                            application = application,
                            showStudent = true,
                            onReview = { reviewingApplication = application }
                        )
                    }
                }
            }
        }
    }

    reviewingApplication?.let { application ->
        ReviewDialog(
            application = application,
            onDismiss = { reviewingApplication = null },
            onApprove = { comment ->
                onReview(application.id, true, comment)
                reviewingApplication = null
            },
            onReject = { comment ->
                onReview(application.id, false, comment)
                reviewingApplication = null
            }
        )
    }
}

@Composable
private fun HomeHeader(
    title: String,
    user: User,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "欢迎，${user.displayName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onLogout) {
            Text("退出登录")
        }
    }
}

@Composable
private fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                TextButton(onClick = onRetry) {
                    Text(
                        text = "重试",
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun ApplicationCard(
    application: InternshipApplication,
    showStudent: Boolean,
    onReview: (() -> Unit)? = null
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = application.company,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(application.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (showStudent) {
                    Text(
                        text = "学生：${application.studentName}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = "地址：${application.address}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "时间：${application.startDate} 至 ${application.endDate}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (application.reviewedBy.isNotBlank()) {
                    Text(
                        text = "审批老师：${application.reviewedBy}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (application.teacherComment.isNotBlank()) {
                    Text(
                        text = "审批意见：${application.teacherComment}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            if (application.status == ApplicationStatus.PENDING && onReview != null) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onReview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("审批")
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: ApplicationStatus) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        ApplicationStatus.PENDING -> colors.tertiaryContainer to colors.onTertiaryContainer
        ApplicationStatus.APPROVED -> colors.primaryContainer to colors.onPrimaryContainer
        ApplicationStatus.REJECTED -> colors.errorContainer to colors.onErrorContainer
    }
    Surface(
        color = container,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status.label,
            color = content,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ReviewDialog(
    application: InternshipApplication,
    onDismiss: () -> Unit,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit
) {
    var comment by remember(application.id) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("审批申请") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("学生：${application.studentName}")
                Text("公司：${application.company}")
                Text("地址：${application.address}")
                Text("时间：${application.startDate} 至 ${application.endDate}")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("审批意见（可选）") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onReject(comment) }) {
                    Text("拒绝")
                }
                Button(onClick = { onApprove(comment) }) {
                    Text("通过")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}