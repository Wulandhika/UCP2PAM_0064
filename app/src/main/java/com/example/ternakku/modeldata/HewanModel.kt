package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Int,
    val status: String = "tersedia"
)

@Serializable
data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan> = emptyList()
)

@Serializable
data class HewanDetailResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan? = null
)

@Serializable
data class DeleteResponse(
    val success: Boolean,
    val message: String
)