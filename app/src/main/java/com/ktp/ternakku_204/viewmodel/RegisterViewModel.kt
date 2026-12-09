package com.ktp.ternakku_204.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ktp.ternakku_204.model.RegisterResponse
import com.ktp.ternakku_204.repository.AuthRepository
import com.ktp.ternakku_204.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _usernameError = MutableStateFlow<String?>(null)
    val usernameError: StateFlow<String?> = _usernameError.asStateFlow()

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    private val _registerState = MutableStateFlow<Resource<RegisterResponse>?>(null)
    val registerState: StateFlow<Resource<RegisterResponse>?> = _registerState.asStateFlow()

    fun onUsernameChange(value: String) {
        _username.value = value
        if (_usernameError.value != null) _usernameError.value = null
        if (_registerState.value is Resource.Error) _registerState.value = null
    }

    fun onEmailChange(value: String) {
        _email.value = value
        if (_emailError.value != null) _emailError.value = null
        if (_registerState.value is Resource.Error) _registerState.value = null
    }

    fun onPasswordChange(value: String) {
        _password.value = value
        if (_passwordError.value != null) _passwordError.value = null
        if (_registerState.value is Resource.Error) _registerState.value = null
    }

    fun register() {
        val u = _username.value.trim()
        val e = _email.value.trim()
        val p = _password.value

        var isValid = true

        if (u.length < 3 || u.contains(" ")) {
            _usernameError.value = "Username minimal 3 karakter tanpa spasi"
            isValid = false
        } else {
            _usernameError.value = null
        }

        if (e.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            _emailError.value = "Format email tidak valid"
            isValid = false
        } else {
            _emailError.value = null
        }

        if (p.length < 8) {
            _passwordError.value = "Password minimal 8 karakter"
            isValid = false
        } else {
            _passwordError.value = null
        }

        if (!isValid) return

        viewModelScope.launch {
            _registerState.value = Resource.Loading
            when (val result = authRepository.register(u, e, p)) {
                is Resource.Success -> {
                    _registerState.value = Resource.Success(result.data)
                }
                is Resource.Error -> {
                    _registerState.value = Resource.Error(result.message, result.code)
                }
                is Resource.Loading -> Unit
            }
        }
    }
}
