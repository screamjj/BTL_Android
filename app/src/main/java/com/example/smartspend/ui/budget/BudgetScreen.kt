package com.example.smartspend.ui.budget

import com.example.smartspend.util.CurrentMonth
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    viewModel: BudgetViewModel,
    onBackClick: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencyFormat = remember { NumberFormat.getInstance(Locale("vi", "VN")) }
    var expandedThreshold by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Ngân sách tài chính",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Quản lý hạn mức tiêu dùng & cảnh báo chi tiêu",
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Overall Budget Summary Card
            item {
                val isOverTotal = uiState.totalSpent > uiState.totalLimit && uiState.totalLimit > 0
                val totalProgress = if (uiState.totalLimit > 0) (uiState.totalSpent / uiState.totalLimit).toFloat().coerceIn(0f, 1f) else 0f
                val totalPercent = if (uiState.totalLimit > 0) ((uiState.totalSpent / uiState.totalLimit) * 100).toInt() else 0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F8278)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tổng ngân sách tháng ${CurrentMonth.number()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isOverTotal) Color(0xFFFFCDD2) else Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "$totalPercent% đã dùng",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isOverTotal) Color(0xFFC62828) else Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "${currencyFormat.format(uiState.remaining)} đ",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (uiState.remaining >= 0) "dư địa còn lại" else "đã vượt quá hạn mức!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        LinearProgressIndicator(
                            progress = { totalProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isOverTotal) Color(0xFFFF8A80) else Color(0xFF80CBC4),
                            trackColor = Color.White.copy(alpha = 0.3f)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Đã dùng: ${currencyFormat.format(uiState.totalSpent)} đ",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Hạn mức: ${currencyFormat.format(uiState.totalLimit)} đ",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Category header with warning threshold dropdown
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Rounded.Category, contentDescription = null, tint = Color(0xFF0F8278))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hạn mức theo danh mục",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Cảnh báo ở",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box {
                            OutlinedButton(
                                onClick = { expandedThreshold = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("${uiState.warningThreshold}%", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                Icon(imageVector = Icons.Rounded.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            DropdownMenu(
                                expanded = expandedThreshold,
                                onDismissRequest = { expandedThreshold = false }
                            ) {
                                listOf(70, 80, 90, 100).forEach { threshold ->
                                    DropdownMenuItem(
                                        text = { Text("$threshold%") },
                                        onClick = {
                                            viewModel.updateWarningThreshold(threshold)
                                            expandedThreshold = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category budget items with editable limit
            items(uiState.categoryBudgets) { catBudget ->
                CategoryBudgetCard(
                    categoryBudget = catBudget,
                    currencyFormat = currencyFormat,
                    onLimitChanged = { newLimit ->
                        viewModel.updateCategoryLimit(catBudget.categoryId, newLimit)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}

@Composable
fun CategoryBudgetCard(
    categoryBudget: CategoryBudgetUiModel,
    currencyFormat: NumberFormat,
    onLimitChanged: (Double) -> Unit
) {
    val progress = if (categoryBudget.limit > 0) (categoryBudget.spent / categoryBudget.limit).toFloat().coerceIn(0f, 1f) else 0f
    val isOver = categoryBudget.spent > categoryBudget.limit && categoryBudget.limit > 0
    val isNear = progress >= 0.8f && !isOver

    val statusColor = when {
        isOver -> Color(0xFFD32F2F)
        isNear -> Color(0xFFFF9800)
        else -> Color(0xFF0F8278)
    }

    var limitText by remember(categoryBudget.limit) { mutableStateOf(categoryBudget.limit.toLong().toString()) }

    val iconVector = when (categoryBudget.icon) {
        "restaurant" -> Icons.Rounded.Restaurant
        "shopping_bag" -> Icons.Rounded.ShoppingBag
        "directions_car" -> Icons.Rounded.DirectionsCar
        "receipt_long" -> Icons.Rounded.ReceiptLong
        "sports_esports" -> Icons.Rounded.SportsEsports
        "school", "medical_services" -> Icons.Rounded.School
        else -> Icons.Rounded.Category
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = iconVector, contentDescription = null, tint = statusColor, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = categoryBudget.categoryName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Đã tiêu: ${currencyFormat.format(categoryBudget.spent)} đ",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOver) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Editable limit field
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { newValue ->
                        limitText = newValue
                        newValue.toDoubleOrNull()?.let { onLimitChanged(it) }
                    },
                    modifier = Modifier.width(115.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            if (isOver) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "⚠️ Vượt hạn mức ${currencyFormat.format(categoryBudget.spent - categoryBudget.limit)} đ!",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFD32F2F)
                )
            }
        }
    }
}
