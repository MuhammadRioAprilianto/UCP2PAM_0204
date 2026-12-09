package com.ktp.ternakku_204.repository

import android.content.Context
import com.ktp.ternakku_204.network.ApiService
import com.ktp.ternakku_204.network.RetrofitClient
import com.ktp.ternakku_204.util.TokenManager

interface AppContainer {
    val tokenManager: TokenManager
    val apiService: ApiService
    // AuthRepository dan HewanRepository akan ditambahkan setelah repository dibuat
}

class DefaultAppContainer(context: Context) : AppContainer {
    override val tokenManager: TokenManager by lazy {
        TokenManager(context.applicationContext)
    }

    override val apiService: ApiService by lazy {
        RetrofitClient.create(tokenManager)
    }
}
