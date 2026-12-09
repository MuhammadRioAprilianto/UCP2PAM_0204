package com.ktp.ternakku_204.repository

import android.content.Context
import com.ktp.ternakku_204.network.ApiService
import com.ktp.ternakku_204.network.RetrofitClient
import com.ktp.ternakku_204.util.TokenManager

interface AppContainer {
    val tokenManager: TokenManager
    val apiService: ApiService
    val authRepository: AuthRepository
    val hewanRepository: HewanRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    override val tokenManager: TokenManager by lazy {
        TokenManager(context.applicationContext)
    }

    override val apiService: ApiService by lazy {
        RetrofitClient.create(tokenManager)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, tokenManager)
    }

    override val hewanRepository: HewanRepository by lazy {
        HewanRepository(apiService)
    }
}
