package com.example.aplikasicatatkeuangan

data class Transaksi(
    val id: Int = 0,
    val judul: String,
    val nominal: Long,
    val kategori: String,
    val jenis: String, // "Pemasukan" atau "Pengeluaran"
    val tanggal: String
)