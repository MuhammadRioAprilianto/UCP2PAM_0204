package com.ktp.ternakku_204.network

import com.ktp.ternakku_204.model.ApiResponse
import com.ktp.ternakku_204.model.Hewan
import com.ktp.ternakku_204.model.HewanRequest
import com.ktp.ternakku_204.model.LoginRequest
import com.ktp.ternakku_204.model.LoginResponse
import com.ktp.ternakku_204.model.MessageResponse
import com.ktp.ternakku_204.model.RegisterRequest
import com.ktp.ternakku_204.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getHewan(): Response<ApiResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<ApiResponse<Hewan>>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<ApiResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<ApiResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<MessageResponse>
}
