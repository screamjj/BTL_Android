package com.example.smartspend.ui.savings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smartspend.data.local.entity.SavingsGoalEntity
import com.example.smartspend.ui.budget.formatNumberInput
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsGoalsScreen(
    viewModel: SavingsGoalsViewModel,
    onBackClick: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencyFormat = remember { NumberFormat.getInstance(Locale("vi", "VN")) }
    val context = LocalContext.current

    var goalName by remember { mutableStateOf("") }
    var targetAmountStr by remember { mutableStateOf("") }
    var targetDateStr by remember { mutableStateOf("2027-06") }
    var formError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Mục tiêu tiết kiệm",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Dành tiền cho điều bạn muốn",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Trở lại")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(uiState.goals) { goal ->
                SavingsGoalCard(
                    goal = goal,
                    currencyFormat = currencyFormat,
                    onUpdateAmount = { newAmount ->
                        viewModel.updateCurrentAmount(goal, newAmount)
                    },
                    onDelete = {
                        viewModel.deleteGoal(goal)
                        Toast.makeText(context, "Đã xóa mục tiêu '${goal.title}'", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // Add Goal Form Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Thêm mục tiêu tiết kiệm mới",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = goalName,
                            onValueChange = {
                                goalName = it
                                formError = null
                            },
                            label = { Text("Tên mục tiêu (VD: Mua Laptop)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = targetAmountStr,
                            onValueChange = { newValue ->
                                val clean = newValue.replace(Regex("[^0-9]"), "")
                                targetAmountStr = formatNumberInput(clean)
                                formError = null
                            },
                            label = { Text("Số tiền cần đạt (VNĐ)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        OutlinedTextField(
                            value = targetDateStr,
                            onValueChange = {
                                targetDateStr = it
                                formError = null
                            },
                            label = { Text("Dự kiến đạt (VD: 2027-06)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )

                        if (formError != null) {
                            Text(
                                text = formError!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Button(
                            onClick = {
                                val amt = targetAmountStr.replace(".", "").toDoubleOrNull()
                                if (goalName.isBlank()) {
                                    formError = "Vui lòng nhập tên mục tiêu tiết kiệm."
                                    return@Button
                                }
                                if (amt == null || amt <= 0) {
                                    formError = "Vui lòng nhập số tiền mục tiêu hợp lệ (lớn hơn 0 đ)."
                                    return@Button
                                }

                                viewModel.addSavingsGoal(goalName.trim(), amt, targetDateStr.trim())
                                Toast.makeText(context, "Đã thêm mục tiêu '${goalName.trim()}' thành công!", Toast.LENGTH_SHORT).show()
                                goalName = ""
                                targetAmountStr = ""
                                formError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tạo mục tiêu", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun SavingsGoalCard(
    goal: SavingsGoalEntity,
    currencyFormat: NumberFormat,
    onUpdateAmount: (Double) -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
    val pct = (progress * 100).toInt()
    val remainingMonths = 8
    val monthlyNeeded = if (remainingMonths > 0) (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0) / remainingMonths else 0.0

    var currentAmountText by remember(goal.currentAmount) {
        mutableStateOf(if (goal.currentAmount > 0) goal.currentAmount.toLong().toString() else "")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Dự kiến ${goal.targetDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Rounded.Delete, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${currencyFormat.format(goal.currentAmount)} đ / ${currencyFormat.format(goal.targetAmount)} đ ($pct%)",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Cần ${currencyFormat.format(monthlyNeeded)} đ/tháng",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Direct input field for specific current saved amount
            OutlinedTextField(
                value = currentAmountText,
                onValueChange = { newValue ->
                    val cleanDigits = newValue.replace(Regex("[^0-9]"), "")
                    currentAmountText = formatNumberInput(cleanDigits)
                    val parsed = cleanDigits.toDoubleOrNull() ?: 0.0
                    onUpdateAmount(parsed)
                },
                label = { Text("Số tiền đã tích lũy (VNĐ)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Savings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            )
        }
    }
}
