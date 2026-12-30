package com.example.playboxrental.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.playboxrental.data.model.ConsoleUnit
import com.example.playboxrental.data.model.CreateRentalItemRequest
import com.example.playboxrental.data.model.CreateRentalRequest
import com.example.playboxrental.data.model.CreateRentalResponseData
import com.example.playboxrental.data.model.RentalData
import com.example.playboxrental.data.remote.ApiClient
import com.example.playboxrental.util.parseErrorMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RentalUiState(
    val isLoadingUnits: Boolean = false,
    val availableUnits: List<ConsoleUnit> = emptyList(),
    val availabilityChecked: Boolean = false,
    val isSubmittingBooking: Boolean = false,
    val bookingSuccess: CreateRentalResponseData? = null,
    val isLoadingHistory: Boolean = false,
    val myRentals: List<RentalData> = emptyList(),
    val errorMessage: String? = null
)

class RentalViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.getService(application)

    private val _uiState = MutableStateFlow(RentalUiState())
    val uiState: StateFlow<RentalUiState> = _uiState.asStateFlow()

    fun checkAvailability(
        mulai: String,
        selesai: String,
        namaPsFilter: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingUnits = true,
                    errorMessage = null,
                    availabilityChecked = false
                )
            }
            try {
                val response = apiService.checkUnitAvailability(mulai = mulai, selesai = selesai)
                if (response.isSuccessful) {
                    val allUnits = response.body()?.data.orEmpty()
                    val filtered = if (!namaPsFilter.isNullOrBlank()) {
                        allUnits.filter { it.namaPs.equals(namaPsFilter, ignoreCase = true) }
                    } else {
                        allUnits
                    }
                    _uiState.update {
                        it.copy(
                            isLoadingUnits = false,
                            availableUnits = filtered,
                            availabilityChecked = true
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoadingUnits = false,
                            availableUnits = emptyList(),
                            availabilityChecked = true,
                            errorMessage = parseErrorMessage(response)
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingUnits = false,
                        availableUnits = emptyList(),
                        availabilityChecked = true,
                        errorMessage = "Gagal mengecek ketersediaan unit ke server."
                    )
                }
            }
        }
    }

    fun createRental(
        namaPenerima: String,
        noTeleponPenerima: String,
        alamatPengantaran: String,
        catatan: String?,
        idUnit: Int,
        idPackage: Int,
        tanggalMulaiSewa: String,
        tanggalSelesaiSewa: String,
        onSuccess: (CreateRentalResponseData) -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmittingBooking = true,
                    errorMessage = null,
                    bookingSuccess = null
                )
            }
            try {
                val request = CreateRentalRequest(
                    namaPenerima = namaPenerima.trim(),
                    noTeleponPenerima = noTeleponPenerima.trim(),
                    alamatPengantaran = alamatPengantaran.trim(),
                    catatan = catatan?.trim()?.ifBlank { null },
                    items = listOf(
                        CreateRentalItemRequest(
                            idUnit = idUnit,
                            idPackage = idPackage,
                            tanggalMulaiSewa = tanggalMulaiSewa,
                            tanggalSelesaiSewa = tanggalSelesaiSewa
                        )
                    )
                )
                val response = apiService.createRental(request)
                if (response.isSuccessful && response.body()?.data != null) {
                    val data = response.body()!!.data!!
                    _uiState.update {
                        it.copy(
                            isSubmittingBooking = false,
                            bookingSuccess = data
                        )
                    }
                    loadMyRentals()
                    onSuccess(data)
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmittingBooking = false,
                            errorMessage = parseErrorMessage(response)
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmittingBooking = false,
                        errorMessage = "Gagal mengirim pemesanan. Pastikan backend aktif."
                    )
                }
            }
        }
    }

    fun loadMyRentals() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHistory = true, errorMessage = null) }
            try {
                val response = apiService.getMyRentals()
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoadingHistory = false,
                            myRentals = response.body()?.data.orEmpty()
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoadingHistory = false,
                            errorMessage = parseErrorMessage(response)
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingHistory = false,
                        errorMessage = "Gagal memuat riwayat pesanan dari server."
                    )
                }
            }
        }
    }

    fun resetAvailability() {
        _uiState.update {
            it.copy(
                availableUnits = emptyList(),
                availabilityChecked = false
            )
        }
    }

    fun clearBookingResult() {
        _uiState.update { it.copy(bookingSuccess = null, errorMessage = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
