package com.ktp.ternakku_204.repository

import com.ktp.ternakku_204.model.ApiResponse
import com.ktp.ternakku_204.model.Hewan
import com.ktp.ternakku_204.model.HewanRequest
import com.ktp.ternakku_204.model.MessageResponse
import com.ktp.ternakku_204.network.ApiService
import com.ktp.ternakku_204.util.Resource
import com.ktp.ternakku_204.util.safeApiCall

class HewanRepository(
    private val api: ApiService
) {
    suspend fun getAll(): Resource<List<Hewan>> {
        return when (val result = safeApiCall { api.getHewan() }) {
            is Resource.Success -> Resource.Success(result.data.data ?: emptyList())
            is Resource.Error -> result
            is Resource.Loading -> result
        }
    }

    suspend fun getById(id: Int): Resource<Hewan> {
        return mapSingleData(
            result = safeApiCall { api.getHewanById(id) },
            emptyMessage = "Data hewan tidak ditemukan"
        )
    }

    suspend fun create(req: HewanRequest): Resource<Hewan> {
        return mapSingleData(
            result = safeApiCall { api.createHewan(req) },
            emptyMessage = "Gagal menambahkan data hewan"
        )
    }

    suspend fun update(id: Int, req: HewanRequest): Resource<Hewan> {
        return mapSingleData(
            result = safeApiCall { api.updateHewan(id, req) },
            emptyMessage = "Gagal memperbarui data hewan"
        )
    }

    suspend fun delete(id: Int): Resource<MessageResponse> {
        return safeApiCall { api.deleteHewan(id) }
    }

    private fun mapSingleData(
        result: Resource<ApiResponse<Hewan>>,
        emptyMessage: String
    ): Resource<Hewan> {
        return when (result) {
            is Resource.Success -> {
                val data = result.data.data
                if (data != null) {
                    Resource.Success(data)
                } else {
                    Resource.Error(result.data.message.ifBlank { emptyMessage })
                }
            }
            is Resource.Error -> result
            is Resource.Loading -> result
        }
    }
}
