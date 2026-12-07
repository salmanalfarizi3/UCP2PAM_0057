package com.example.pamucp2.repositori

import com.example.pamucp2.apiservice.TernakApiService
import com.example.pamucp2.data.TokenManager
import com.example.pamucp2.modeldata.HewanDto
import com.example.pamucp2.modeldata.HewanRequest
import org.json.JSONObject

class UnauthorizedException(message: String) : Exception(message)

class TernakRepository(
    private val apiService: TernakApiService,
    private val tokenManager: TokenManager
) {
    suspend fun getAllHewan(): Result<List<HewanDto>> {
        if (!tokenManager.isLoggedIn()) {
            return Result.failure(UnauthorizedException("Sesi habis, silakan login kembali."))
        }
        return try {
            val response = apiService.getAllHewan()
            if (response.code() == 401 || response.code() == 403) {
                tokenManager.clearSession()
                return Result.failure(UnauthorizedException("Token tidak valid atau kedaluwarsa."))
            }
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat data")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<HewanDto> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.code() == 401 || response.code() == 403) {
                tokenManager.clearSession()
                return Result.failure(UnauthorizedException("Token tidak valid."))
            }
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Data tidak ditemukan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<HewanDto> {
        return try {
            val response = apiService.createHewan(request)
            if (response.code() == 401 || response.code() == 403) {
                tokenManager.clearSession()
                return Result.failure(UnauthorizedException("Token tidak valid."))
            }
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menambah data")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<HewanDto> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.code() == 401 || response.code() == 403) {
                tokenManager.clearSession()
                return Result.failure(UnauthorizedException("Token tidak valid."))
            }
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui data")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.code() == 401 || response.code() == 403) {
                tokenManager.clearSession()
                return Result.failure(UnauthorizedException("Token tidak valid."))
            }
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus data")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    private fun parseError(raw: String?, fallback: String): String {
        if (raw.isNullOrBlank()) return fallback
        return try {
            JSONObject(raw).optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }
}