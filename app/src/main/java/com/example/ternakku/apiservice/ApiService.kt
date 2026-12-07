package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.*
import retrofit2.http.*

interface ApiService {

    // REGISTER
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): RegisterResponse

    // LOGIN
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    // READ ALL
    @GET("hewan")
    suspend fun getAllHewan(
        @Header("Authorization") token: String
    ): HewanListResponse

    // READ DETAIL
    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): HewanDetailResponse

    // CREATE
    @POST("hewan")
    suspend fun createHewan(
        @Header("Authorization") token: String,
        @Body request: HewanRequest
    ): HewanDetailResponse

    // UPDATE
    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): HewanDetailResponse

    // DELETE
    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): DeleteResponse
}