package com.example.pamucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pamucp2.modeldata.HewanDto
import com.example.pamucp2.modeldata.HewanRequest
import com.example.pamucp2.repositori.TernakRepository
import com.example.pamucp2.repositori.UnauthorizedException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class KatalogUiState(
    val isLoading: Boolean = false,
    val hewanList: List<HewanDto> = emptyList(),
    val selectedHewan: HewanDto? = null,
    val errorMessage: String? = null,
    val actionSuccess: Boolean = false,
    val isUnauthorized: Boolean = false
)

class KatalogViewModel(
    private val ternakRepository: TernakRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KatalogUiState())
    val uiState: StateFlow<KatalogUiState> = _uiState.asStateFlow()

    fun loadAllHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            ternakRepository.getAllHewan().fold(
                onSuccess = { list ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        hewanList = list,
                        errorMessage = null
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message,
                        isUnauthorized = err is UnauthorizedException
                    )
                }
            )
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            ternakRepository.getHewanById(id).fold(
                onSuccess = { hewan ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedHewan = hewan
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message,
                        isUnauthorized = err is UnauthorizedException
                    )
                }
            )
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: Int,
        status: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, actionSuccess = false)
            val request = HewanRequest(
                nama = nama,
                jenis = jenis,
                tanggalLahir = tanggalLahir?.ifBlank { null },
                harga = harga,
                status = status
            )
            ternakRepository.createHewan(request).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false, actionSuccess = true)
                    loadAllHewan()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message,
                        isUnauthorized = err is UnauthorizedException
                    )
                }
            )
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: Int,
        status: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, actionSuccess = false)
            val request = HewanRequest(
                nama = nama,
                jenis = jenis,
                tanggalLahir = tanggalLahir?.ifBlank { null },
                harga = harga,
                status = status
            )
            ternakRepository.updateHewan(id, request).fold(
                onSuccess = { updated ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedHewan = updated,
                        actionSuccess = true
                    )
                    loadAllHewan()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message,
                        isUnauthorized = err is UnauthorizedException
                    )
                }
            )
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, actionSuccess = false)
            ternakRepository.deleteHewan(id).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false, actionSuccess = true)
                    loadAllHewan()
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = err.message,
                        isUnauthorized = err is UnauthorizedException
                    )
                }
            )
        }
    }

    fun resetActionSuccess() {
        _uiState.value = _uiState.value.copy(actionSuccess = false, errorMessage = null)
    }

    companion object {
        fun provideFactory(ternakRepository: TernakRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return KatalogViewModel(ternakRepository) as T
                }
            }
    }
}