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

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isRegistered: Boolean = false,
    val username: String = "",
    val message: String = "",
    val error: String = ""
)

class AuthViewModel(
    private val repository: RepositoryTernak,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoggedIn = sessionManager.isLoggedIn(),
            username = sessionManager.getUsername().orEmpty()
        )
    )

    val uiState = _uiState.asStateFlow()

    fun register(
        username: String,
        email: String,
        password: String
    ) {
        if (_uiState.value.isLoading) return

        if (username.isBlank() ||
            email.isBlank() ||
            password.isBlank()
        ) {
            showError("Semua kolom wajib diisi")
            return
        }

        if (username.length < 3 || username.any { it.isWhitespace() }) {
            showError("Username minimal 3 karakter tanpa spasi")
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            showError("Format email tidak valid")
            return
        }

        if (password.length < 8) {
            showError("Password minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val response = repository.register(
                    RegisterRequest(
                        username = username.trim(),
                        email = email.trim(),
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

    fun login(
        email: String,
        password: String
    ) {
        if (_uiState.value.isLoading) return

        if (email.isBlank() || password.isBlank()) {
            showError("Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val response = repository.login(
                    LoginRequest(
                        email = email.trim(),
                        password = password
                    )
                )

                sessionManager.saveSession(
                    token = response.token,
                    userId = response.user.id,
                    username = response.user.username
                )

                _uiState.value = AuthUiState(
                    isLoggedIn = true,
                    username = response.user.username,
                    message = response.message
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(getErrorMessage(e))
            }
        }
    }

    fun logout() {
        sessionManager.clearSession()
        _uiState.value = AuthUiState()
    }

    fun resetMessage() {
        _uiState.value = _uiState.value.copy(
            message = "",
            error = "",
            isRegistered = false
        )
    }

    private fun showError(message: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            error = message,
            message = "",
            isRegistered = false
        )
    }

    private fun getErrorMessage(e: Exception): String {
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
                    "Permintaan gagal (${e.code()})"
                }
            }

            is IOException ->
                "Tidak dapat terhubung ke server. Pastikan backend berjalan."

            else ->
                "Terjadi kesalahan. Silakan coba kembali."
        }
    }
}