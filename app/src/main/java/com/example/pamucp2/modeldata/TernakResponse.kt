package com.example.pamucp2.modeldata

import com.google.gson.annotations.SerializedName

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<HewanDto>
)

data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: HewanDto
)

data class DeleteHewanResponse(
    val success: Boolean,
    val message: String
)