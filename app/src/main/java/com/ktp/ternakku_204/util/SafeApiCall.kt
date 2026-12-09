package com.ktp.ternakku_204.util

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): Resource<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Resource.Success(body)
            } else {
                Resource.Error("Respons kosong dari server", response.code())
            }
        } else {
            val errorMessage = parseErrorMessage(
                errorJson = response.errorBody()?.string(),
                fallback = response.message().ifBlank { "Terjadi kesalahan (${response.code()})" }
            )
            Resource.Error(errorMessage, response.code())
        }
    } catch (_: IOException) {
        Resource.Error("Tidak dapat terhubung ke server")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Terjadi kesalahan tidak terduga")
    }
}

private fun parseErrorMessage(errorJson: String?, fallback: String): String {
    if (errorJson.isNullOrBlank()) return fallback
    return try {
        val jsonObject = JsonParser.parseString(errorJson).asJsonObject
        val messageElement = jsonObject.get("message")
        if (messageElement != null && !messageElement.isJsonNull) {
            val msg = messageElement.asString
            if (msg.isNotBlank()) return msg
        }

        val errorsElement = jsonObject.get("errors")
        if (errorsElement != null && errorsElement.isJsonArray) {
            val errorsArray = errorsElement.asJsonArray
            if (errorsArray.size() > 0) {
                val firstError = errorsArray[0].asJsonObject
                val msgElement = firstError.get("msg")
                if (msgElement != null && !msgElement.isJsonNull) {
                    val msg = msgElement.asString
                    if (msg.isNotBlank()) return msg
                }
            }
        }
        fallback
    } catch (_: Exception) {
        fallback
    }
}
