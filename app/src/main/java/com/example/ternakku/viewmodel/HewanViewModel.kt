package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.session.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class HewanUiState(
    val isLoading: Boolean = false,
    val daftarHewan: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val filterStatus: String = "semua",
    val error: String = "",
    val message: String = "",
    val isSuccess: Boolean = false
) {

    val totalHewan: Int
        get() = daftarHewan.size

    val totalTersedia: Int
        get() = daftarHewan.count {
            it.status.equals("tersedia", ignoreCase = true)
        }

    val totalTerjual: Int
        get() = daftarHewan.count {
            it.status.equals("terjual", ignoreCase = true)
        }

    val filteredHewan: List<Hewan>
        get() = daftarHewan.filter { hewan ->

            val cocokPencarian =
                hewan.nama.contains(
                    searchQuery.trim(),
                    ignoreCase = true
                ) ||
                        hewan.jenis.contains(
                            searchQuery.trim(),
                            ignoreCase = true
                        )

            val cocokStatus =
                filterStatus == "semua" ||
                        hewan.status.equals(
                            filterStatus,
                            ignoreCase = true
                        )

            cocokPencarian && cocokStatus
        }
}

class HewanViewModel(
    private val repository: RepositoryTernak,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())

    val uiState = _uiState.asStateFlow()

    // Mengambil token dari session
    private fun requireToken(): String {
        return sessionManager.getToken()
            ?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException(
                "Sesi login tidak tersedia. Silakan login kembali."
            )
    }

    // Menangani permintaan API
    private fun execute(
        action: suspend () -> Unit
    ) {

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                error = "",
                message = "",
                isSuccess = false
            )
        }

        viewModelScope.launch {

            try {

                action()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        error = getErrorMessage(e)
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    // READ - Mengambil semua data hewan
    fun getAllHewan() {

        execute {

            val response = repository.getAllHewan(
                requireToken()
            )

            if (!response.success) {
                throw IllegalStateException(response.message)
            }

            _uiState.update {
                it.copy(
                    daftarHewan = response.data.orEmpty()
                )
            }
        }
    }

    // READ - Mengambil detail hewan
    fun getHewanById(id: Int) {

        execute {

            _uiState.update {
                it.copy(selectedHewan = null)
            }

            val response = repository.getHewanById(
                requireToken(),
                id
            )

            if (!response.success) {
                throw IllegalStateException(response.message)
            }

            _uiState.update {
                it.copy(
                    selectedHewan = response.data
                )
            }
        }
    }

    // CREATE - Menambahkan hewan
    fun createHewan(request: HewanRequest) {

        if (!validateRequest(request)) return

        execute {

            val response = repository.createHewan(
                requireToken(),
                request
            )

            if (!response.success) {
                throw IllegalStateException(response.message)
            }

            _uiState.update {
                it.copy(
                    message = response.message,
                    isSuccess = true
                )
            }
        }
    }

    // UPDATE - Mengubah data hewan
    fun updateHewan(
        id: Int,
        request: HewanRequest
    ) {

        if (!validateRequest(request)) return

        execute {

            val response = repository.updateHewan(
                requireToken(),
                id,
                request
            )

            if (!response.success) {
                throw IllegalStateException(response.message)
            }

            _uiState.update {
                it.copy(
                    selectedHewan = response.data,
                    message = response.message,
                    isSuccess = true
                )
            }
        }
    }

    // DELETE - Menghapus hewan
    fun deleteHewan(id: Int) {

        execute {

            val response = repository.deleteHewan(
                requireToken(),
                id
            )

            if (!response.success) {
                throw IllegalStateException(response.message)
            }

            _uiState.update { state ->
                state.copy(
                    daftarHewan = state.daftarHewan.filter {
                        it.id != id
                    },
                    selectedHewan = null,
                    message = response.message,
                    isSuccess = true
                )
            }
        }
    }

    // SEARCH - Pencarian nama dan jenis hewan
    fun searchHewan(query: String) {

        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    // Filter berdasarkan status
    fun filterByStatus(status: String) {

        _uiState.update {
            it.copy(filterStatus = status)
        }
    }

    // Validasi data hewan
    private fun validateRequest(
        request: HewanRequest
    ): Boolean {

        val error = when {

            request.nama.isBlank() ->
                "Nama hewan wajib diisi"

            request.jenis.isBlank() ->
                "Jenis hewan wajib diisi"

            request.harga <= 0 ->
                "Harga harus lebih dari 0"

            request.status !in listOf(
                "tersedia",
                "terjual"
            ) ->
                "Status hewan tidak valid"

            else -> ""
        }

        _uiState.update {
            it.copy(
                error = error,
                message = "",
                isSuccess = false
            )
        }

        return error.isBlank()
    }

    // Menghapus pesan setelah aksi berhasil
    fun resetMessage() {

        _uiState.update {
            it.copy(
                error = "",
                message = "",
                isSuccess = false
            )
        }
    }

    // Membersihkan detail hewan
    fun clearSelectedHewan() {

        _uiState.update {
            it.copy(selectedHewan = null)
        }
    }

    // Menangani kesalahan jaringan
    private fun getErrorMessage(
        exception: Exception
    ): String {

        return when (exception) {

            is IOException ->
                "Tidak dapat terhubung ke server. Pastikan backend aktif."

            is HttpException -> {

                when (exception.code()) {

                    400 -> "Data yang dimasukkan tidak valid."

                    401 -> "Sesi login berakhir. Silakan login kembali."

                    404 -> "Data hewan tidak ditemukan."

                    500 -> "Terjadi kesalahan pada server."

                    else -> "Terjadi kesalahan HTTP ${exception.code()}."
                }
            }

            else ->
                exception.message
                    ?: "Terjadi kesalahan."
        }
    }
}