package com.ktp.ternakku_204.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ktp.ternakku_204.repository.AuthRepository
import com.ktp.ternakku_204.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _loginState = MutableStateFlow<Resource<Unit>?>(null)
    val loginState: StateFlow<Resource<Unit>?> = _loginState.asStateFlow()

    fun onEmailChange(value: String) {
        _email.value = value
        if (_loginState.value is Resource.Error) {
            _loginState.value = null
        }
    }

    fun onPasswordChange(value: String) {
        _password.value = value
        if (_loginState.value is Resource.Error) {
            _loginState.value = null
        }
    }

    fun onLogin() {
        val currentEmail = _email.value.trim()
        val currentPassword = _password.value

        if (currentEmail.isBlank() || currentPassword.isBlank()) {
            _loginState.value = Resource.Error("Email dan password tidak boleh kosong")
            return
        }

        viewModelScope.launch {
            _loginState.value = Resource.Loading
            when (val result = authRepository.login(currentEmail, currentPassword)) {
                is Resource.Success -> {
                    _loginState.value = Resource.Success(Unit)
                }
                is Resource.Error -> {
                    // Pada endpoint login, status 401 berarti kredensial salah,
                    // sehingga tampilkan pesan error langsung dari server.
                    _loginState.value = Resource.Error(result.message, result.code)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun resetState() {
        _loginState.value = null
    }
}
