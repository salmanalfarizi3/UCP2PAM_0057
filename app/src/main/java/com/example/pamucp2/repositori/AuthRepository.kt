package com.example.pamucp2.repositori

import com.example.pamucp2.apiservice.TernakApiService
import com.example.pamucp2.data.TokenManager
import com.example.pamucp2.modeldata.LoginRequest
import com.example.pamucp2.modeldata.LoginResponse
import com.example.pamucp2.modeldata.RegisterRequest
import com.example.pamucp2.modeldata.RegisterResponse
import org.json.JSONObject

class AuthRepository(
    private val apiService: TernakApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email = email, password = password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                tokenManager.saveSession(
                    token = body.token,
                    username = body.user.username,
                    email = email
                )
                Result.success(body)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string(), "Login gagal")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(username = username, email = email, password = password)
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage}"))
        }
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    fun getUsername(): String = tokenManager.getUsername()
    fun getEmail(): String = tokenManager.getEmail()
    fun logout() = tokenManager.clearSession()

    private fun parseErrorMessage(rawError: String?, fallback: String): String {
        if (rawError.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(rawError)
            when {
                json.has("errors") -> {
                    val errorsArray = json.getJSONArray("errors")
                    if (errorsArray.length() > 0) {
                        errorsArray.getJSONObject(0).optString("msg", fallback)
                    } else fallback
                }
                json.has("message") -> json.optString("message", fallback)
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}