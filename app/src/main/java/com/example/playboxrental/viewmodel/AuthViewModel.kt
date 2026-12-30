package com.example.playboxrental.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.playboxrental.data.model.LoginRequest
import com.example.playboxrental.data.model.RegisterRequest
import com.example.playboxrental.data.model.UserData
import com.example.playboxrental.data.remote.ApiClient
import com.example.playboxrental.util.parseErrorMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val user: UserData? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.getService(application)
    private val sessionManager = ApiClient.getSessionManager(application)

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoggedIn = sessionManager.isLoggedIn(),
            user = if (sessionManager.isLoggedIn()) {
                UserData(
                    idUser = sessionManager.getUserId(),
                    nama = sessionManager.getUserName(),
                    email = sessionManager.getUserEmail(),
                    noTelepon = sessionManager.getUserPhone().ifBlank { null },
                    role = sessionManager.getUserRole(),
                    token = sessionManager.getToken()
                )
            } else null
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit = {}) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val response = apiService.login(
                    LoginRequest(
                        email = email.trim(),
                        password = password
                    )
                )
                if (response.isSuccessful && response.body()?.data != null) {
                    val user = response.body()!!.data!!
                    val token = user.token.orEmpty()
                    sessionManager.saveSession(
                        token = token,
                        idUser = user.idUser,
                        nama = user.nama,
                        email = user.email,
                        role = user.role,
                        noTelepon = user.noTelepon
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            user = user,
                            successMessage = response.body()?.message ?: "Login berhasil"
                        )
                    }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(response)
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Tidak dapat terhubung ke server. Pastikan backend berjalan di ${ApiClient.BASE_URL}"
                    )
                }
            }
        }
    }

    fun register(
        nama: String,
        email: String,
        noTelepon: String,
        password: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val response = apiService.register(
                    RegisterRequest(
                        nama = nama.trim(),
                        email = email.trim(),
                        password = password,
                        noTelepon = noTelepon.trim()
                    )
                )
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = response.body()?.message ?: "Registrasi berhasil! Silakan login."
                        )
                    }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(response)
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Tidak dapat terhubung ke server. Pastikan backend berjalan di ${ApiClient.BASE_URL}"
                    )
                }
            }
        }
    }

    fun loadProfile() {
        if (!sessionManager.isLoggedIn()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = apiService.getProfile()
                if (response.isSuccessful && response.body()?.data != null) {
                    val user = response.body()!!.data!!
                    sessionManager.updateProfile(
                        nama = user.nama,
                        email = user.email,
                        noTelepon = user.noTelepon,
                        role = user.role
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = user.copy(token = sessionManager.getToken())
                        )
                    }
                } else {
                    if (response.code() == 401) {
                        logout()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = parseErrorMessage(response)
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat profil dari server"
                    )
                }
            }
        }
    }

    fun logout() {
        sessionManager.clearSession()
        _uiState.value = AuthUiState(isLoggedIn = false, user = null)
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
