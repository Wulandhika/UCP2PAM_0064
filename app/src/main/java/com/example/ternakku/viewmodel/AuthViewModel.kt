package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.session.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException

// ==========================================
// AUTH UI STATE
// ==========================================

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isRegistered: Boolean = false,
    val username: String = "",
    val message: String = "",
    val error: String = "",
    val userId: String = ""
)

// ==========================================
// AUTH VIEW MODEL
// ==========================================

class AuthViewModel(
    private val repository: RepositoryTernak,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoggedIn = sessionManager.isLoggedIn(),
            username = sessionManager.getUsername().orEmpty(),
            userId = sessionManager.getUserId().orEmpty()
        )
    )

    val uiState = _uiState.asStateFlow()

    // ======================================
    // REGISTER
    // ======================================

    fun register(
        username: String,
        email: String,
        password: String
    ) {

        if (_uiState.value.isLoading) return

        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        // Validasi kolom kosong

        if (
            cleanUsername.isBlank() ||
            cleanEmail.isBlank() ||
            password.isBlank()
        ) {

            showError("Semua kolom wajib diisi")
            return
        }

        // Validasi username

        if (
            cleanUsername.length < 3 ||
            cleanUsername.any { it.isWhitespace() }
        ) {

            showError(
                "Username minimal 3 karakter tanpa spasi"
            )

            return
        }

        // Validasi email

        if (
            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(cleanEmail)
                .matches()
        ) {

            showError("Format email tidak valid")
            return
        }

        // Validasi password

        if (password.length < 8) {

            showError("Password minimal 8 karakter")
            return
        }

        // Proses register

        _uiState.value = AuthUiState(
            isLoading = true
        )

        viewModelScope.launch {

            try {

                val response = repository.register(
                    RegisterRequest(
                        username = cleanUsername,
                        email = cleanEmail,
                        password = password
                    )
                )

                _uiState.value = AuthUiState(
                    isRegistered = true,
                    message = response.message
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                showError(getErrorMessage(e))
            }
        }
    }

    // ======================================
    // LOGIN
    // ======================================

    fun login(
        email: String,
        password: String
    ) {

        if (_uiState.value.isLoading) return

        val cleanEmail = email.trim()

        // Validasi kolom kosong

        if (
            cleanEmail.isBlank() ||
            password.isBlank()
        ) {

            showError(
                "Email dan password wajib diisi"
            )

            return
        }

        // Validasi format email

        if (
            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(cleanEmail)
                .matches()
        ) {

            showError("Format email tidak valid")
            return
        }

        // Proses login

        _uiState.value = AuthUiState(
            isLoading = true
        )

        viewModelScope.launch {

            try {

                val response = repository.login(
                    LoginRequest(
                        email = cleanEmail,
                        password = password
                    )
                )

                // Pastikan session yang diterima valid

                if (
                    response.token.isBlank() ||
                    response.user.id.isBlank()
                ) {

                    throw IllegalStateException(
                        "Informasi sesi login tidak valid."
                    )
                }

                // Simpan session pengguna

                sessionManager.saveSession(
                    token = response.token,
                    userId = response.user.id,
                    username = response.user.username
                )

                // Perbarui UI State

                _uiState.value = AuthUiState(
                    isLoggedIn = true,
                    username = response.user.username,
                    userId = response.user.id,
                    message = response.message
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                showError(getErrorMessage(e))
            }
        }
    }

    // ======================================
    // MENGAMBIL ID PENGGUNA
    // ======================================

    fun getCurrentUserId(): String {

        return sessionManager
            .getUserId()
            .orEmpty()
    }

    // ======================================
    // MENGAMBIL USERNAME
    // ======================================

    fun getCurrentUsername(): String {

        return sessionManager
            .getUsername()
            .orEmpty()
    }

    // ======================================
    // CEK STATUS LOGIN
    // ======================================

    fun isUserLoggedIn(): Boolean {

        return sessionManager.isLoggedIn()
    }

    // ======================================
    // LOGOUT
    // ======================================

    fun logout() {

        // Hapus session login

        sessionManager.clearSession()

        // Reset seluruh state autentikasi

        _uiState.value = AuthUiState()
    }

    // ======================================
    // RESET PESAN
    // ======================================

    fun resetMessage() {

        _uiState.value = _uiState.value.copy(
            message = "",
            error = "",
            isRegistered = false
        )
    }

    // ======================================
    // MENAMPILKAN ERROR
    // ======================================

    private fun showError(
        message: String
    ) {

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            error = message,
            message = "",
            isRegistered = false
        )
    }

    // ======================================
    // PENANGANAN ERROR API
    // ======================================

    private fun getErrorMessage(
        e: Exception
    ): String {

        return when (e) {

            is HttpException -> {

                try {

                    val body = e.response()
                        ?.errorBody()
                        ?.string()
                        .orEmpty()

                    Json.parseToJsonElement(body)
                        .jsonObject["message"]
                        ?.jsonPrimitive
                        ?.content
                        ?: "Permintaan gagal (${e.code()})"

                } catch (_: Exception) {

                    when (e.code()) {

                        400 ->
                            "Data yang dimasukkan tidak valid."

                        401 ->
                            "Email atau password salah."

                        403 ->
                            "Akses tidak diizinkan."

                        404 ->
                            "Data tidak ditemukan."

                        409 ->
                            "Username atau email sudah digunakan."

                        500 ->
                            "Terjadi kesalahan pada server."

                        else ->
                            "Permintaan gagal (${e.code()})"
                    }
                }
            }

            is IOException ->

                "Tidak dapat terhubung ke server. " +
                        "Pastikan backend berjalan."

            is IllegalStateException ->

                e.message ?: "Informasi sesi tidak valid."

            else ->

                "Terjadi kesalahan. Silakan coba kembali."
        }
    }
}