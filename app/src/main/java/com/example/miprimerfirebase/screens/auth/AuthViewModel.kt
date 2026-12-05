package com.example.miprimerfirebase.screens.auth

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miprimerfirebase.model.service.AccountService
import com.example.miprimerfirebase.model.service.impl.AccountServiceImpl
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class AuthViewModel(
    private val accountService: AccountService = AccountServiceImpl()
) : ViewModel() {
    var email = mutableStateOf("")
    var password = mutableStateOf("")
    var errorMessage = mutableStateOf<String?>(null)

    fun onEmailChange(newValue: String) { email.value = newValue }
    fun onPasswordChange(newValue: String) { password.value = newValue }

    fun onSignInClick(openAndPopUp: (String, String) -> Unit) {
        viewModelScope.launch {
            errorMessage.value = null
            try {
                accountService.authenticate(email.value, password.value)
                openAndPopUp("TASKS_SCREEN", "AUTH_SCREEN")
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Error al iniciar sesión"
            }
        }
    }

    fun onSignUpClick(openAndPopUp: (String, String) -> Unit) {
        if (password.value.length < 6) {
            errorMessage.value = "La contraseña debe tener al menos 6 caracteres"
            return
        }
        viewModelScope.launch {
            errorMessage.value = null
            try {
                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser != null && currentUser.isAnonymous) {
                    accountService.linkAccount(email.value, password.value)
                } else {
                    accountService.signUp(email.value, password.value)
                }
                openAndPopUp("TASKS_SCREEN", "AUTH_SCREEN")
            } catch (e: Exception) {
                try {
                    accountService.signUp(email.value, password.value)
                    openAndPopUp("TASKS_SCREEN", "AUTH_SCREEN")
                } catch (ex: Exception) {
                    errorMessage.value = ex.localizedMessage ?: "Error al registrarse"
                }
            }
        }
    }

    fun onAnonymousClick(openAndPopUp: (String, String) -> Unit) {
        viewModelScope.launch {
            errorMessage.value = null
            try {
                accountService.createAnonymousAccount()
                openAndPopUp("TASKS_SCREEN", "AUTH_SCREEN")
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Error al iniciar sesión anónima"
            }
        }
    }
}
