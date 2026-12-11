package com.example.smartspend.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartspend.data.local.entity.UserEntity
import com.example.smartspend.data.repository.SmartSpendRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class LoginUiState(
    // Email / Password
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val isRegisterMode: Boolean = false,

    // Registration OTP
    val showRegisterOtpDialog: Boolean = false,
    val registerOtpInput: String = "",
    val registerOtpSent: Boolean = false,
    val registerOtpMessage: String? = null,

    // Forgot Password
    val showForgotPasswordDialog: Boolean = false,
    val forgotEmail: String = "",
    val forgotOtpInput: String = "",
    val forgotNewPassword: String = "",
    val forgotOtpSent: Boolean = false,
    val forgotMessage: String? = null,
    val forgotError: String? = null,

    // Google / Gmail OTP Dialog
    val showGoogleAccountPicker: Boolean = false,
    val customGoogleEmail: String = "",
    val isGoogleOtpSent: Boolean = false,
    val googleOtpInput: String = "",
    val googleOtpStatusMessage: String? = null,
    val googleErrorMessage: String? = null,
    val isSendingGoogleOtp: Boolean = false,

    // Common
    val currentUser: UserEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccessful: Boolean = false,
)

class LoginViewModel(
    private val repository: SmartSpendRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private var currentGeneratedGoogleOtp: String? = null
    private var currentGeneratedRegisterOtp: String? = null
    private var currentGeneratedForgotOtp: String? = null

    // --- Email / Password ---
    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, errorMessage = null) }
    }

    fun toggleMode(isRegister: Boolean) {
        _uiState.update { it.copy(isRegisterMode = isRegister, errorMessage = null) }
    }

    fun login() {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        if (email.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập đầy đủ email và mật khẩu.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val user = repository.getUserByEmail(email)
                if (user != null && user.password == password) {
                    _uiState.update { it.copy(isLoading = false, currentUser = user, isLoginSuccessful = true) }
                } else if (user == null && email == "demo@smartspend.vn" && password == "password123") {
                    val demoUser = UserEntity(id = 1L, email = email, password = password, name = "Demo User")
                    _uiState.update { it.copy(isLoading = false, currentUser = demoUser, isLoginSuccessful = true) }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Email hoặc mật khẩu không chính xác.") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Đã xảy ra lỗi.") }
            }
        }
    }

    // --- Registration OTP Flow ---
    fun startRegistrationFlow() {
        val name = _uiState.value.name.trim()
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng điền đầy đủ thông tin đăng ký.") }
            return
        }
        if (!email.contains("@") || !email.contains(".")) {
            _uiState.update { it.copy(errorMessage = "Địa chỉ email không hợp lệ.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Mật khẩu phải có ít nhất 6 ký tự.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Email này đã được đăng ký tài khoản.") }
                return@launch
            }

            val otp = String.format("%06d", Random.nextInt(100000, 999999))
            val result = EmailOtpSender.sendOtpEmail(email, otp)

            if (result.isSuccess) {
                currentGeneratedRegisterOtp = otp
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showRegisterOtpDialog = true,
                        registerOtpInput = "",
                        registerOtpSent = true,
                        registerOtpMessage = "Mã OTP 6 số đã được gửi đến $email. Vui lòng kiểm tra hộp thư (kể cả thư rác/spam)."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Gửi email OTP đăng ký thất bại."
                    )
                }
            }
        }
    }

    fun resendRegisterOtp() {
        val email = _uiState.value.email.trim()
        if (email.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val otp = String.format("%06d", Random.nextInt(100000, 999999))
            val result = EmailOtpSender.sendOtpEmail(email, otp)

            if (result.isSuccess) {
                currentGeneratedRegisterOtp = otp
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        registerOtpInput = "",
                        registerOtpMessage = "Mã OTP 6 số mới đã được gửi đến $email. Vui lòng kiểm tra hộp thư."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Gửi lại mã OTP thất bại."
                    )
                }
            }
        }
    }

    fun updateRegisterOtpInput(otp: String) {
        val digits = otp.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(registerOtpInput = digits, errorMessage = null) }
    }

    fun dismissRegisterOtpDialog() {
        currentGeneratedRegisterOtp = null
        _uiState.update { it.copy(showRegisterOtpDialog = false, registerOtpInput = "") }
    }

    fun confirmRegisterOtp() {
        val input = _uiState.value.registerOtpInput.trim()
        val expected = currentGeneratedRegisterOtp

        if (input.length != 6 || input != expected) {
            _uiState.update { it.copy(errorMessage = "Mã OTP không chính xác, vui lòng thử lại.") }
            return
        }

        val name = _uiState.value.name.trim()
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val newUser = UserEntity(email = email, password = password, name = name, authProvider = "EMAIL")
                val id = repository.registerUser(newUser)
                currentGeneratedRegisterOtp = null
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showRegisterOtpDialog = false,
                        currentUser = newUser.copy(id = id),
                        isLoginSuccessful = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Lỗi đăng ký tài khoản.") }
            }
        }
    }

    // --- Forgot Password Flow ---
    fun openForgotPassword() {
        currentGeneratedForgotOtp = null
        _uiState.update {
            it.copy(
                showForgotPasswordDialog = true,
                forgotEmail = _uiState.value.email,
                forgotOtpInput = "",
                forgotNewPassword = "",
                forgotOtpSent = false,
                forgotMessage = null,
                forgotError = null
            )
        }
    }

    fun dismissForgotPassword() {
        currentGeneratedForgotOtp = null
        _uiState.update { it.copy(showForgotPasswordDialog = false, forgotError = null) }
    }

    fun updateForgotEmail(email: String) {
        _uiState.update { it.copy(forgotEmail = email, forgotError = null) }
    }

    fun updateForgotOtpInput(otp: String) {
        val digits = otp.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(forgotOtpInput = digits, forgotError = null) }
    }

    fun updateForgotNewPassword(pass: String) {
        _uiState.update { it.copy(forgotNewPassword = pass, forgotError = null) }
    }

    fun sendForgotOtp() {
        val email = _uiState.value.forgotEmail.trim()
        if (!email.contains("@") || !email.contains(".")) {
            _uiState.update { it.copy(forgotError = "Email không hợp lệ.") }
            return
        }

        viewModelScope.launch {
            val user = repository.getUserByEmail(email)
            if (user == null && email != "demo@smartspend.vn") {
                _uiState.update { it.copy(forgotError = "Chưa có tài khoản nào đăng ký với email này.") }
                return@launch
            }

            val otp = String.format("%06d", Random.nextInt(100000, 999999))
            currentGeneratedForgotOtp = otp
            _uiState.update {
                it.copy(
                    forgotOtpSent = true,
                    forgotMessage = "Mã OTP khôi phục 6 số ($otp) đã được gửi đến $email.",
                    forgotError = null
                )
            }
        }
    }

    fun resetPasswordWithOtp() {
        val email = _uiState.value.forgotEmail.trim()
        val otpInput = _uiState.value.forgotOtpInput.trim()
        val newPass = _uiState.value.forgotNewPassword
        val expected = currentGeneratedForgotOtp

        if (expected == null || !uiState.value.forgotOtpSent) {
            _uiState.update { it.copy(forgotError = "Vui lòng bấm gửi mã OTP trước.") }
            return
        }
        if (otpInput != expected) {
            _uiState.update { it.copy(forgotError = "Mã OTP không chính xác.") }
            return
        }
        if (newPass.length < 6) {
            _uiState.update { it.copy(forgotError = "Mật khẩu mới phải có ít nhất 6 ký tự.") }
            return
        }

        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                repository.registerUser(existing.copy(password = newPass))
            }
            currentGeneratedForgotOtp = null
            _uiState.update {
                it.copy(
                    showForgotPasswordDialog = false,
                    email = email,
                    password = newPass,
                    errorMessage = null
                )
            }
        }
    }

    // --- Google / Gmail OTP Sign-In ---
    fun openGooglePicker() {
        currentGeneratedGoogleOtp = null
        _uiState.update {
            it.copy(
                showGoogleAccountPicker = true,
                customGoogleEmail = "",
                isGoogleOtpSent = false,
                googleOtpInput = "",
                googleOtpStatusMessage = null,
                googleErrorMessage = null,
                isSendingGoogleOtp = false,
                errorMessage = null
            )
        }
    }

    fun dismissGooglePicker() {
        currentGeneratedGoogleOtp = null
        _uiState.update {
            it.copy(
                showGoogleAccountPicker = false,
                customGoogleEmail = "",
                isGoogleOtpSent = false,
                googleOtpInput = "",
                googleErrorMessage = null
            )
        }
    }

    fun updateCustomGoogleEmail(email: String) {
        _uiState.update { it.copy(customGoogleEmail = email, googleErrorMessage = null) }
    }

    fun updateGoogleOtpInput(otp: String) {
        val digitsOnly = otp.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(googleOtpInput = digitsOnly, googleErrorMessage = null) }
    }

    fun sendGoogleEmailOtp(targetEmail: String = _uiState.value.customGoogleEmail) {
        val cleanEmail = targetEmail.trim()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            _uiState.update { it.copy(googleErrorMessage = "Địa chỉ Gmail không hợp lệ.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    customGoogleEmail = cleanEmail,
                    isSendingGoogleOtp = true,
                    googleErrorMessage = null
                )
            }

            val otp = String.format("%06d", Random.nextInt(100000, 999999))
            val result = EmailOtpSender.sendOtpEmail(cleanEmail, otp)

            if (result.isSuccess) {
                currentGeneratedGoogleOtp = otp
                _uiState.update {
                    it.copy(
                        isSendingGoogleOtp = false,
                        isGoogleOtpSent = true,
                        googleOtpInput = "",
                        googleOtpStatusMessage = "Đã gửi mã OTP 6 số tới $cleanEmail. Vui lòng kiểm tra hộp thư Gmail."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSendingGoogleOtp = false,
                        googleErrorMessage = result.exceptionOrNull()?.localizedMessage ?: "Gửi email thất bại."
                    )
                }
            }
        }
    }

    fun verifyGoogleEmailOtp() {
        val cleanEmail = _uiState.value.customGoogleEmail.trim()
        val input = _uiState.value.googleOtpInput.trim()
        val expected = currentGeneratedGoogleOtp

        if (expected == null) {
            _uiState.update { it.copy(googleErrorMessage = "Vui lòng gửi mã OTP trước.") }
            return
        }
        if (input.length != 6) {
            _uiState.update { it.copy(googleErrorMessage = "Vui lòng nhập đủ 6 chữ số OTP.") }
            return
        }
        if (input != expected) {
            _uiState.update { it.copy(googleErrorMessage = "Mã OTP không đúng. Vui lòng kiểm tra lại email.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSendingGoogleOtp = true,
                    googleErrorMessage = null
                )
            }
            try {
                val user = repository.loginOrRegisterWithGoogle(
                    email = cleanEmail,
                    displayName = cleanEmail.substringBefore("@")
                )
                currentGeneratedGoogleOtp = null
                _uiState.update {
                    it.copy(
                        showGoogleAccountPicker = false,
                        isSendingGoogleOtp = false,
                        currentUser = user,
                        isLoginSuccessful = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSendingGoogleOtp = false,
                        googleErrorMessage = e.localizedMessage ?: "Lỗi đăng nhập Gmail."
                    )
                }
            }
        }
    }

    fun resetLoginState() {
        _uiState.update { it.copy(isLoginSuccessful = false, isLoading = false, errorMessage = null) }
    }
}
