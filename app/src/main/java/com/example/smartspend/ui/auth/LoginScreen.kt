package com.example.smartspend.ui.auth

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.smartspend.data.local.dao.*
import com.example.smartspend.data.local.entity.*
import com.example.smartspend.data.repository.SmartSpendRepository
import com.example.smartspend.ui.theme.SmartSpendTheme
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoginSuccessful) {
        if (uiState.isLoginSuccessful) {
            onLoginSuccess()
        }
    }

    if (uiState.showGoogleAccountPicker) {
        GoogleAccountPickerDialog(
            email = uiState.customGoogleEmail,
            otpInput = uiState.googleOtpInput,
            isOtpSent = uiState.isGoogleOtpSent,
            isLoading = uiState.isSendingGoogleOtp,
            statusMessage = uiState.googleOtpStatusMessage,
            errorMessage = uiState.googleErrorMessage,
            onEmailChange = viewModel::updateCustomGoogleEmail,
            onOtpChange = viewModel::updateGoogleOtpInput,
            onSendOtp = { viewModel.sendGoogleEmailOtp() },
            onVerifyOtp = viewModel::verifyGoogleEmailOtp,
            onDismiss = viewModel::dismissGooglePicker
        )
    }

    if (uiState.showRegisterOtpDialog) {
        RegisterOtpDialog(
            otpInput = uiState.registerOtpInput,
            statusMessage = uiState.registerOtpMessage,
            errorMessage = uiState.errorMessage,
            isLoading = uiState.isLoading,
            onOtpChange = viewModel::updateRegisterOtpInput,
            onResendOtp = viewModel::resendRegisterOtp,
            onConfirm = viewModel::confirmRegisterOtp,
            onDismiss = viewModel::dismissRegisterOtpDialog
        )
    }

    if (uiState.showForgotPasswordDialog) {
        ForgotPasswordDialog(
            email = uiState.forgotEmail,
            otpInput = uiState.forgotOtpInput,
            newPassword = uiState.forgotNewPassword,
            isOtpSent = uiState.forgotOtpSent,
            statusMessage = uiState.forgotMessage,
            errorMessage = uiState.forgotError,
            onEmailChange = viewModel::updateForgotEmail,
            onOtpChange = viewModel::updateForgotOtpInput,
            onNewPasswordChange = viewModel::updateForgotNewPassword,
            onSendOtp = viewModel::sendForgotOtp,
            onConfirmReset = viewModel::resetPasswordWithOtp,
            onDismiss = viewModel::dismissForgotPassword
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .wrapContentHeight()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // App Logo
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = "SmartSpend Logo",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "SmartSpend",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Biết tiền đi đâu, tiêu có kế hoạch.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- FORM EMAIL / MẬT KHẨU ---
                    if (uiState.isRegisterMode) {
                        OutlinedTextField(
                            value = uiState.name,
                            onValueChange = viewModel::updateName,
                            label = { Text("Họ tên") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = uiState.email,
                        onValueChange = viewModel::updateEmail,
                        label = { Text("Email") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Email, contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uiState.password,
                        onValueChange = viewModel::updatePassword,
                        label = { Text("Mật khẩu") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!uiState.isRegisterMode) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            TextButton(onClick = { viewModel.openForgotPassword() }) {
                                Text(
                                    text = "Quên mật khẩu?",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (uiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (uiState.isRegisterMode) viewModel.startRegistrationFlow() else viewModel.login()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (uiState.isRegisterMode) "Tạo tài khoản" else "Đăng nhập",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Text(
                            text = "  Hoặc  ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { viewModel.openGooglePicker() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !uiState.isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = "Google Icon",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tiếp tục với Google",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(
                        onClick = { viewModel.toggleMode(!uiState.isRegisterMode) }
                    ) {
                        Text(
                            text = if (uiState.isRegisterMode) "Đã có tài khoản? Đăng nhập ngay" else "Chưa có tài khoản? Tạo tài khoản mới",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RegisterOtpDialog(
    otpInput: String,
    statusMessage: String?,
    errorMessage: String?,
    isLoading: Boolean,
    onOtpChange: (String) -> Unit,
    onResendOtp: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = "Xác thực OTP Đăng ký",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Nhập mã OTP 6 số để hoàn tất tạo tài khoản",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (statusMessage != null) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = otpInput,
                    onValueChange = onOtpChange,
                    label = { Text("Mã OTP 6 số") },
                    leadingIcon = { Icon(Icons.Rounded.Pin, contentDescription = null) },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                TextButton(
                    onClick = onResendOtp,
                    enabled = !isLoading,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Gửi lại mã OTP")
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isLoading && otpInput.length == 6
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Hoàn tất Đăng ký")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Hủy")
            }
        }
    )
}

@Composable
private fun ForgotPasswordDialog(
    email: String,
    otpInput: String,
    newPassword: String,
    isOtpSent: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    onEmailChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onSendOtp: () -> Unit,
    onConfirmReset: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = "Khôi phục mật khẩu",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Nhập email đăng ký để nhận mã OTP khôi phục",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("Email tài khoản") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    singleLine = true,
                    enabled = !isOtpSent,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isOtpSent) {
                    if (statusMessage != null) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = onOtpChange,
                        label = { Text("Mã OTP 6 số") },
                        leadingIcon = { Icon(Icons.Rounded.Pin, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = onNewPasswordChange,
                        label = { Text("Mật khẩu mới") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (isOtpSent) onConfirmReset() else onSendOtp() },
                enabled = if (isOtpSent) otpInput.length == 6 && newPassword.length >= 6 else email.contains("@")
            ) {
                Text(if (isOtpSent) "Đặt lại mật khẩu" else "Gửi mã OTP")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
private fun GoogleAccountPickerDialog(
    email: String,
    otpInput: String,
    isOtpSent: Boolean,
    isLoading: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    onEmailChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onSendOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = "Xác thực tài khoản Gmail",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Nhập Gmail để nhận mã xác thực 6 số",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("Địa chỉ Gmail") },
                    placeholder = { Text("example@gmail.com") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    singleLine = true,
                    enabled = !isOtpSent && !isLoading,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isOtpSent) {
                    if (statusMessage != null) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = onOtpChange,
                        label = { Text("Nhập mã OTP từ Gmail") },
                        leadingIcon = { Icon(Icons.Rounded.Pin, contentDescription = null) },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (isOtpSent) onVerifyOtp() else onSendOtp() },
                enabled = !isLoading && (if (isOtpSent) otpInput.length == 6 else email.contains("@"))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isOtpSent) "Xác nhận & Đăng nhập" else "Gửi mã OTP")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Hủy")
            }
        }
    )
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, device = "id:pixel_6")
@Composable
fun LoginScreenPreview() {
    SmartSpendTheme {
        val repository = object : SmartSpendRepository(
            object : UserDao {
                override suspend fun getUserByEmail(email: String) = null
                override suspend fun getUserByPhone(phoneNumber: String) = null
                override fun getUserById(id: Long) = flowOf<UserEntity?>(null)
                override suspend fun insertUser(user: UserEntity) = 1L
            },
            object : CategoryDao {
                override fun getAllCategories() = flowOf<List<CategoryEntity>>(emptyList())
                override fun getCategoriesByType(type: String) = flowOf<List<CategoryEntity>>(emptyList())
                override suspend fun getCategoryById(id: Long) = null
                override suspend fun insertCategory(category: CategoryEntity) = 1L
                override suspend fun insertCategories(categories: List<CategoryEntity>) {}
            },
            object : TransactionDao {
                override fun getAllTransactions() = flowOf<List<TransactionEntity>>(emptyList())
                override fun getTransactionsByMonth(yearMonth: String) = flowOf<List<TransactionEntity>>(emptyList())
                override fun getAiDraftTransactions() = flowOf<List<TransactionEntity>>(emptyList())
                override suspend fun insertTransaction(transaction: TransactionEntity) = 1L
                override suspend fun insertTransactions(transactions: List<TransactionEntity>) {}
                override suspend fun updateTransaction(transaction: TransactionEntity) {}
                override suspend fun deleteTransaction(transaction: TransactionEntity) {}
                override suspend fun deleteTransactionById(id: Long) {}
            },
            object : BudgetDao {
                override fun getBudgetsByMonth(month: String) = flowOf<List<BudgetEntity>>(emptyList())
                override suspend fun insertBudget(budget: BudgetEntity) = 1L
                override suspend fun insertBudgets(budgets: List<BudgetEntity>) {}
                override suspend fun updateBudget(budget: BudgetEntity) {}
            },
            object : SavingsGoalDao {
                override fun getAllSavingsGoals() = flowOf<List<SavingsGoalEntity>>(emptyList())
                override suspend fun insertSavingsGoal(goal: SavingsGoalEntity) = 1L
                override suspend fun insertSavingsGoals(goals: List<SavingsGoalEntity>) {}
                override suspend fun updateSavingsGoal(goal: SavingsGoalEntity) {}
                override suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) {}
            },
            object : AiRuleDao {
                override fun getAllAiRules() = flowOf<List<AiRuleEntity>>(emptyList())
                override suspend fun insertAiRule(rule: AiRuleEntity) = 1L
                override suspend fun insertAiRules(rules: List<AiRuleEntity>) {}
                override suspend fun deleteAiRule(rule: AiRuleEntity) {}
                override suspend fun deleteAiRuleById(ruleId: Long) {}
            }
        ) {}
        val vm = LoginViewModel(repository)
        LoginScreen(viewModel = vm, onLoginSuccess = {})
    }
}
