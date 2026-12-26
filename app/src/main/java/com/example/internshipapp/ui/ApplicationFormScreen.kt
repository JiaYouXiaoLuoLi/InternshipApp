package com.example.internshipapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.internshipapp.data.User
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ApplicationFormScreen(
    user: User,
    modifier: Modifier = Modifier,
    onCancel: () -> Unit,
    onSubmit: (company: String, address: String, startDate: String, endDate: String) -> Unit,
    isSubmitting: Boolean = false,
    errorMessage: String? = null
) {
    var company by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayError = localError ?: errorMessage

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "新建实习申请",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "申请人：${user.displayName}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = company,
            onValueChange = {
                company = it
                localError = null
            },
            label = { Text("公司名称") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = address,
            onValueChange = {
                address = it
                localError = null
            },
            label = { Text("实习地址") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = startDate,
            onValueChange = {
                startDate = it
                localError = null
            },
            label = { Text("开始日期") },
            placeholder = { Text("YYYY-MM-DD，例如 2026-12-20") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = endDate,
            onValueChange = {
                endDate = it
                localError = null
            },
            label = { Text("结束日期") },
            placeholder = { Text("YYYY-MM-DD") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        displayError?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                enabled = !isSubmitting,
                modifier = Modifier.weight(1f)
            ) {
                Text("取消")
            }
            Button(
                onClick = {
                    val normalizedCompany = company.trim()
                    val normalizedAddress = address.trim()
                    val normalizedStart = startDate.trim()
                    val normalizedEnd = endDate.trim()

                    when {
                        normalizedCompany.isEmpty() || normalizedAddress.isEmpty() -> {
                            localError = "请填写公司名称和实习地址"
                        }

                        normalizedStart.isEmpty() || normalizedEnd.isEmpty() -> {
                            localError = "请填写开始日期和结束日期"
                        }

                        !isValidIsoDate(normalizedStart) || !isValidIsoDate(normalizedEnd) -> {
                            localError = "日期格式应为 YYYY-MM-DD，例如 2026-12-20"
                        }

                        normalizedEnd < normalizedStart -> {
                            localError = "结束日期不能早于开始日期"
                        }

                        else -> {
                            localError = null
                            onSubmit(
                                normalizedCompany,
                                normalizedAddress,
                                normalizedStart,
                                normalizedEnd
                            )
                        }
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isSubmitting) "提交中..." else "提交申请")
            }
        }
    }
}

private fun isValidIsoDate(value: String): Boolean {
    if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(value)) return false
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        format.parse(value) != null
    } catch (e: ParseException) {
        false
    }
}