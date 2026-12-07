package com.example.pamucp2.modeldata


data class TernakUiModel(
    val id: Int,
    val nama: String,
    val jenis: String,       // Sapi, Kambing, Domba, Ayam, Bebek
    val ras: String,
    val umurBulan: Int,
    val beratKg: Double,
    val statusKesehatan: String, // Sehat, Perlu Pantauan, Sakit
    val kandang: String,
    val catatan: String
)

object DummyTernakData {
    val sampleList = listOf(
        TernakUiModel(1, "Sapi Limousin #A01", "Sapi", "Limousin", 24, 485.0, "Sehat", "Kandang A1", "Nafsu makan baik, vaksinasi rutin lengkap."),
        TernakUiModel(2, "Kambing Etawa #B04", "Kambing", "Peranakan Etawa", 14, 42.5, "Sehat", "Kandang B2", "Produksi susu stabil 2 liter/hari."),
        TernakUiModel(3, "Domba Garut #C02", "Domba", "Garut", 10, 34.0, "Perlu Pantauan", "Kandang C1", "Sedang masa adaptasi pakan baru."),
        TernakUiModel(4, "Ayam Kampung #D12", "Ayam", "Kampung Unggul", 5, 1.8, "Sehat", "Kandang D3", "Kelompok petelur produktif.")
    )
}