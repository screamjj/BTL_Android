package com.example.smartspend.ui.budget

import com.example.smartspend.util.CurrentMonth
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.*
import com.example.smartspend.ui.settings.AppCurrency

fun formatNumberInput(raw: String): String {
    val clean = raw.replace(Regex("[^0-9]"), "")
    if (clean.isEmpty()) return ""
    val parsed = clean.toLongOrNull() ?: return raw
    return NumberFormat.getInstance(Locale("vi", "VN")).format(parsed)
}

fun getCategoryStyle(categoryName: String, iconStr: String = ""): Pair<ImageVector, Color> {
    val nameLower = categoryName.lowercase().trim()
    val iconLower = iconStr.lowercase().trim()

    return when {
        nameLower.contains("ăn uống") || iconLower == "restaurant" ->
            Pair(Icons.Rounded.Restaurant, Color(0xFFFF5722)) // Deep Orange

        nameLower.contains("di chuyển") || iconLower == "directions_car" ->
            Pair(Icons.Rounded.DirectionsCar, Color(0xFF2196F3)) // Blue

        nameLower.contains("mua sắm") || iconLower == "shopping_bag" ->
            Pair(Icons.Rounded.ShoppingBag, Color(0xFF9C27B0)) // Purple

        nameLower.contains("hóa đơn") || nameLower.contains("tiện ích") || iconLower.contains("receipt") ->
            Pair(Icons.Rounded.ReceiptLong, Color(0xFFFF9800)) // Amber / Orange

        nameLower.contains("giải trí") || iconLower == "movie" || iconLower == "sports_esports" ->
            Pair(Icons.Rounded.SportsEsports, Color(0xFFE91E63)) // Pink

        nameLower.contains("học tập") || iconLower == "school" ->
            Pair(Icons.Rounded.School, Color(0xFF3F51B5)) // Indigo

        nameLower.contains("y tế") || nameLower.contains("sức khỏe") || iconLower == "medical_services" ->
            Pair(Icons.Rounded.MedicalServices, Color(0xFF009688)) // Teal

        nameLower.contains("lương") || iconLower == "payments" ->
            Pair(Icons.Rounded.Payments, Color(0xFF4CAF50)) // Green

        nameLower.contains("thưởng") || iconLower == "redeem" ->
            Pair(Icons.Rounded.Redeem, Color(0xFF8BC34A)) // Light Green

        else ->
            Pair(Icons.Rounded.Category, Color(0xFF607D8B)) // Blue Grey
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    viewModel: BudgetViewModel,
    currentCurrency: AppCurrency = AppCurrency.VND,
    onBackClick: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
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
                            text = currentCurrency.format(uiState.remaining),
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
                                text = "Đã dùng: ${currentCurrency.format(uiState.totalSpent)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Hạn mức: ${currentCurrency.format(uiState.totalLimit)}",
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
                    currentCurrency = currentCurrency,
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
    currentCurrency: AppCurrency = AppCurrency.VND,
    onLimitChanged: (Double) -> Unit
) {
    val progress = if (categoryBudget.limit > 0) (categoryBudget.spent / categoryBudget.limit).toFloat().coerceIn(0f, 1f) else 0f
    val isOver = categoryBudget.spent > categoryBudget.limit && categoryBudget.limit > 0
    val isNear = progress >= 0.8f && !isOver

    val (categoryIcon, categoryColor) = getCategoryStyle(categoryBudget.categoryName, categoryBudget.icon)

    val progressColor = when {
        isOver -> Color(0xFFD32F2F)
        isNear -> Color(0xFFFF9800)
        else -> categoryColor
    }

    var limitText by remember(categoryBudget.limit) {
        mutableStateOf(formatNumberInput(categoryBudget.limit.toLong().toString()))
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
                    color = categoryColor.copy(alpha = 0.15f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = null,
                            tint = categoryColor,
                            modifier = Modifier.size(24.dp)
                        )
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
                        text = "Đã tiêu: ${currentCurrency.format(categoryBudget.spent)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOver) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Editable limit field formatted as 3.000.000, 600.000,...
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { newValue ->
                        val cleanDigits = newValue.replace(Regex("[^0-9]"), "")
                        limitText = formatNumberInput(cleanDigits)
                        cleanDigits.toDoubleOrNull()?.let { onLimitChanged(it) }
                    },
                    modifier = Modifier.width(135.dp),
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
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            if (isOver) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "⚠️ Vượt hạn mức ${currentCurrency.format(categoryBudget.spent - categoryBudget.limit)}!",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFD32F2F)
                )
            }
        }
    }
}
