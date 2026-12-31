package com.example.playboxrental.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.playboxrental.data.model.ConsoleItem
import com.example.playboxrental.data.model.ConsoleUnit
import com.example.playboxrental.data.model.GameItem
import com.example.playboxrental.data.model.PackageItem
import com.example.playboxrental.data.remote.ApiClient
import com.example.playboxrental.util.parseErrorMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val consoles: List<ConsoleItem> = emptyList(),
    val packages: List<PackageItem> = emptyList(),
    val units: List<ConsoleUnit> = emptyList(),
    val isLoadingUnits: Boolean = false,
    val gamesByConsole: Map<Int, List<GameItem>> = emptyMap(),
    val isLoadingGames: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.getService(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            var error: String? = null
            var consolesList = _uiState.value.consoles
            var packagesList = _uiState.value.packages

            try {
                val consoleRes = apiService.getConsoles()
                if (consoleRes.isSuccessful) {
                    consolesList = consoleRes.body()?.data.orEmpty()
                } else {
                    error = parseErrorMessage(consoleRes)
                }
            } catch (_: Exception) {
                error = "Tidak dapat terhubung ke server untuk memuat konsol."
            }

            try {
                val packageRes = apiService.getPackages()
                if (packageRes.isSuccessful) {
                    packagesList = packageRes.body()?.data.orEmpty()
                } else if (error == null) {
                    error = parseErrorMessage(packageRes)
                }
            } catch (_: Exception) {
                if (error == null) {
                    error = "Tidak dapat terhubung ke server untuk memuat paket."
                }
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    consoles = consolesList,
                    packages = packagesList,
                    errorMessage = error
                )
            }
        }
    }

    fun loadGamesForConsole(idConsole: Int) {
        viewModelScope.launch {
            val hasCache = _uiState.value.gamesByConsole.containsKey(idConsole)
            if (!hasCache) {
                _uiState.update { it.copy(isLoadingGames = true) }
            }
            try {
                val response = apiService.getGamesByConsole(idConsole)
                if (response.isSuccessful) {
                    val games = response.body()?.data.orEmpty()
                    _uiState.update { state ->
                        state.copy(
                            isLoadingGames = false,
                            gamesByConsole = state.gamesByConsole + (idConsole to games)
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoadingGames = false) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoadingGames = false) }
            }
        }
    }

    fun clearGamesCache() {
        _uiState.update { it.copy(gamesByConsole = emptyMap()) }
    }

    fun loadUnits() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingUnits = true) }
            try {
                val response = apiService.getUnits()
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoadingUnits = false,
                            units = response.body()?.data.orEmpty()
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoadingUnits = false) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoadingUnits = false) }
            }
        }
    }

    fun getPackageById(packageId: Int): PackageItem? {
        return _uiState.value.packages.find { it.idPackage == packageId }
    }
}
