package com.example.smartspend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartspend.data.local.InMemoryDatabase
import com.example.smartspend.ui.auth.LoginScreen
import com.example.smartspend.ui.auth.LoginViewModel
import com.example.smartspend.ui.main.MainScreen
import com.example.smartspend.ui.settings.AppCurrency
import com.example.smartspend.ui.settings.AppTheme
import com.example.smartspend.ui.theme.SmartSpendTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = InMemoryDatabase.repository

        setContent {
            var currentTheme by rememberSaveable { mutableStateOf(AppTheme.SYSTEM) }
            var currentCurrency by rememberSaveable { mutableStateOf(AppCurrency.VND) }
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (currentTheme) {
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
                AppTheme.SYSTEM -> systemDark
            }

            SmartSpendTheme(darkTheme = isDarkTheme) {
                var loggedIn by rememberSaveable { mutableStateOf(false) }
                if (!loggedIn) {
                    val loginViewModel: LoginViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                @Suppress("UNCHECKED_CAST")
                                return LoginViewModel(repository) as T
                            }
                        }
                    )
                    LoginScreen(
                        viewModel = loginViewModel,
                        onLoginSuccess = {
                            loginViewModel.resetLoginState()
                            loggedIn = true
                        }
                    )
                } else {
                    MainScreen(
                        repository = repository,
                        currentTheme = currentTheme,
                        onThemeSelected = { currentTheme = it },
                        currentCurrency = currentCurrency,
                        onCurrencySelected = { currentCurrency = it },
                        onLogout = { loggedIn = false }
                    )
                }
            }
        }
    }
}
