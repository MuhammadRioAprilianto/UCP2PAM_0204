package com.ktp.ternakku_204.repository

import com.ktp.ternakku_204.model.LoginRequest
import com.ktp.ternakku_204.model.LoginResponse
import com.ktp.ternakku_204.model.RegisterRequest
import com.ktp.ternakku_204.model.RegisterResponse
import com.ktp.ternakku_204.network.ApiService
import com.ktp.ternakku_204.util.Resource
import com.ktp.ternakku_204.util.TokenManager
import com.ktp.ternakku_204.util.safeApiCall
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    val token: Flow<String?> = tokenManager.token

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        val result = safeApiCall {
            api.login(LoginRequest(email = email, password = password))
        }
        if (result is Resource.Success) {
            tokenManager.saveToken(result.data.token)
        }
        return result
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Resource<RegisterResponse> {
        return safeApiCall {
            api.register(
                RegisterRequest(
                    username = username,
                    email = email,
                    password = password
                )
            )
        }
    }

    suspend fun logout() {
        tokenManager.clear()
    }
}
