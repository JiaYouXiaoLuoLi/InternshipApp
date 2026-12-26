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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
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
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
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

        OutlinedButton(
            onClick = { showStartPicker = true },
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (startDate.isEmpty()) "开始日期：点击选择" else "开始日期：$startDate",
                modifier = Modifier.fillMaxWidth()
            )
        }
        OutlinedButton(
            onClick = { showEndPicker = true },
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (endDate.isEmpty()) "结束日期：点击选择" else "结束日期：$endDate",
                modifier = Modifier.fillMaxWidth()
            )
        }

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
                            localError = "请选择开始日期和结束日期"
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

    if (showStartPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseIsoDateToUtcMillis(startDate) ?: currentUtcDateMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        startDate = formatUtcDate(it)
                        localError = null
                    }
                    showStartPicker = false
                }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("取消")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showEndPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseIsoDateToUtcMillis(endDate)
                ?: parseIsoDateToUtcMillis(startDate)
                ?: currentUtcDateMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        endDate = formatUtcDate(it)
                        localError = null
                    }
                    showEndPicker = false
                }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("取消")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun isValidIsoDate(value: String): Boolean {
    if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(value)) return false
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        format.parse(value) != null
    } catch (e: ParseException) {
        false
    }
}

private fun parseIsoDateToUtcMillis(value: String): Long? {
    if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(value)) return null
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        format.parse(value)?.time
    } catch (e: ParseException) {
        null
    }
}

private fun formatUtcDate(millis: Long): String {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return format.format(Date(millis))
}

private fun currentUtcDateMillis(): Long {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return format.parse(format.format(Date()))!!.time
}