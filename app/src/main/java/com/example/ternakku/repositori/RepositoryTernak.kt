package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ApiService
import com.example.ternakku.modeldata.*

class RepositoryTernak(
    private val apiService: ApiService
) {

    suspend fun register(
        request: RegisterRequest
    ): RegisterResponse {
        return apiService.register(request)
    }

    suspend fun login(
        request: LoginRequest
    ): LoginResponse {
        return apiService.login(request)
    }

    suspend fun getAllHewan(
        token: String
    ): HewanListResponse {
        return apiService.getAllHewan("Bearer $token")
    }

    suspend fun getHewanById(
        token: String,
        id: Int
    ): HewanDetailResponse {
        return apiService.getHewanById("Bearer $token", id)
    }

    suspend fun createHewan(
        token: String,
        request: HewanRequest
    ): HewanDetailResponse {
        return apiService.createHewan("Bearer $token", request)
    }

    suspend fun updateHewan(
        token: String,
        id: Int,
        request: HewanRequest
    ): HewanDetailResponse {
        return apiService.updateHewan("Bearer $token", id, request)
    }

    suspend fun deleteHewan(
        token: String,
        id: Int
    ): DeleteResponse {
        return apiService.deleteHewan("Bearer $token", id)
    }
}