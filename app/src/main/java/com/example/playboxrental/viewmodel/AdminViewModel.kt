package com.example.playboxrental.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.playboxrental.data.model.AdminGameItem
import com.example.playboxrental.data.model.ConsoleItem
import com.example.playboxrental.data.model.ConsoleUnit
import com.example.playboxrental.data.model.GameRequest
import com.example.playboxrental.data.model.PackageItem
import com.example.playboxrental.data.model.PackageRequest
import com.example.playboxrental.data.model.RentalData
import com.example.playboxrental.data.model.UnitRequest
import com.example.playboxrental.data.model.UpdateRentalStatusRequest
import com.example.playboxrental.data.remote.ApiClient
import com.example.playboxrental.util.parseErrorMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val isLoading: Boolean = false,
    val isProcessing: Boolean = false,
    val consoles: List<ConsoleItem> = emptyList(),
    val units: List<ConsoleUnit> = emptyList(),
    val packages: List<PackageItem> = emptyList(),
    val games: List<AdminGameItem> = emptyList(),
    val rentals: List<RentalData> = emptyList(),
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.getService(application)

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun loadAllAdminData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val consolesRes = apiService.getConsoles()
                val unitsRes = apiService.getUnits()
                val packagesRes = apiService.getAllPackagesAdmin()
                val gamesRes = apiService.getAllGamesAdmin()
                val rentalsRes = apiService.getAllRentalsAdmin()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        consoles = if (consolesRes.isSuccessful) consolesRes.body()?.data.orEmpty() else it.consoles,
                        units = if (unitsRes.isSuccessful) unitsRes.body()?.data.orEmpty() else it.units,
                        packages = if (packagesRes.isSuccessful) packagesRes.body()?.data.orEmpty() else it.packages,
                        games = if (gamesRes.isSuccessful) gamesRes.body()?.data.orEmpty() else it.games,
                        rentals = if (rentalsRes.isSuccessful) rentalsRes.body()?.data.orEmpty() else it.rentals,
                        errorMessage = when {
                            !gamesRes.isSuccessful -> "Gagal memuat game: ${parseErrorMessage(gamesRes)}"
                            !packagesRes.isSuccessful && packagesRes.code() == 403 -> parseErrorMessage(packagesRes)
                            !rentalsRes.isSuccessful && rentalsRes.code() == 403 -> parseErrorMessage(rentalsRes)
                            else -> null
                        }
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Tidak dapat terhubung ke server admin. Pastikan backend terbaru sudah dijalankan ulang."
                    )
                }
            }
        }
    }

    // === UNIT PS CRUD ===
    fun createUnit(request: UnitRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.createUnit(request)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Unit berhasil ditambahkan"
                        )
                    }
                    loadAllAdminData()
                    onSuccess()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal menambahkan unit PS") }
            }
        }
    }

    fun updateUnit(idUnit: Int, request: UnitRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.updateUnit(idUnit, request)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Unit berhasil diperbarui"
                        )
                    }
                    loadAllAdminData()
                    onSuccess()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal memperbarui unit PS") }
            }
        }
    }

    fun deleteUnit(idUnit: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.deleteUnit(idUnit)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Unit berhasil dihapus"
                        )
                    }
                    loadAllAdminData()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal menghapus unit PS") }
            }
        }
    }

    // === PACKAGE CRUD ===
    fun createPackage(request: PackageRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.createPackage(request)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Paket berhasil ditambahkan"
                        )
                    }
                    loadAllAdminData()
                    onSuccess()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal menambahkan paket") }
            }
        }
    }

    fun updatePackage(idPackage: Int, request: PackageRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.updatePackage(idPackage, request)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Paket berhasil diperbarui"
                        )
                    }
                    loadAllAdminData()
                    onSuccess()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal memperbarui paket") }
            }
        }
    }

    fun deletePackage(idPackage: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.deletePackage(idPackage)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Paket berhasil dihapus/dinonaktifkan"
                        )
                    }
                    loadAllAdminData()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal menghapus paket") }
            }
        }
    }

    // === RENTALS MANAGEMENT ===
    fun updateRentalStatus(
        idRental: Int,
        statusPesanan: String,
        statusPengiriman: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.updateRentalStatus(
                    idRental = idRental,
                    request = UpdateRentalStatusRequest(
                        statusPesanan = statusPesanan,
                        statusPengiriman = statusPengiriman
                    )
                )
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Status pesanan diperbarui"
                        )
                    }
                    loadAllAdminData()
                    onSuccess()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal memperbarui status pesanan") }
            }
        }
    }

    fun confirmUnitReturn(idRental: Int, idDetail: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.confirmUnitReturn(idRental, idDetail)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Pengembalian unit dikonfirmasi"
                        )
                    }
                    loadAllAdminData()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal mengkonfirmasi pengembalian") }
            }
        }
    }

    // === GAMES CRUD ===
    fun createGame(request: GameRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.createGame(request)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Game berhasil ditambahkan"
                        )
                    }
                    loadAllAdminData()
                    onSuccess()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal menambahkan game") }
            }
        }
    }

    fun updateGame(idGame: Int, request: GameRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.updateGame(idGame, request)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Game berhasil diperbarui"
                        )
                    }
                    loadAllAdminData()
                    onSuccess()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal memperbarui game") }
            }
        }
    }

    fun deleteGame(idGame: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                val res = apiService.deleteGame(idGame)
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            successMessage = res.body()?.message ?: "Game berhasil dihapus"
                        )
                    }
                    loadAllAdminData()
                } else {
                    _uiState.update { it.copy(isProcessing = false, errorMessage = parseErrorMessage(res)) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isProcessing = false, errorMessage = "Gagal menghapus game") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
