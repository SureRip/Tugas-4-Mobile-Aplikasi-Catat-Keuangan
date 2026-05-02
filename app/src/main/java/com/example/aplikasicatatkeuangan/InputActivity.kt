package com.example.aplikasicatatkeuangan

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InputActivity : AppCompatActivity() {

    private lateinit var etJudul: EditText
    private lateinit var etNominal: EditText
    private lateinit var spinnerKategori: Spinner
    private lateinit var rbPemasukan: RadioButton
    private lateinit var rbPengeluaran: RadioButton
    private lateinit var btnSimpan: Button
    private lateinit var btnBatal: Button
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_input)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.inputMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper        = DatabaseHelper(this)
        etJudul         = findViewById(R.id.etJudul)
        etNominal       = findViewById(R.id.etNominal)
        spinnerKategori = findViewById(R.id.spinnerKategori)
        rbPemasukan     = findViewById(R.id.rbPemasukan)
        rbPengeluaran   = findViewById(R.id.rbPengeluaran)
        btnSimpan       = findViewById(R.id.btnSimpan)
        btnBatal        = findViewById(R.id.btnBatal)

        // Setup Spinner kategori
        val kategoriList = arrayOf("Pilih Kategori", "Makanan", "Transport", "Belanja", "Hiburan", "Pemasukan/Gaji", "Lainnya")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, kategoriList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKategori.adapter = adapter

        btnSimpan.setOnClickListener {
            if (validasiInput()) {
                simpanData()
            }
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun validasiInput(): Boolean {
        val judul   = etJudul.text.toString().trim()
        val nominal = etNominal.text.toString().trim()

        if (judul.isEmpty()) {
            etJudul.error = "Judul tidak boleh kosong!"
            etJudul.requestFocus()
            return false
        }
        if (nominal.isEmpty()) {
            etNominal.error = "Nominal tidak boleh kosong!"
            etNominal.requestFocus()
            return false
        }
        if (nominal.toLongOrNull() == null || nominal.toLong() <= 0) {
            etNominal.error = "Nominal harus berupa angka positif!"
            etNominal.requestFocus()
            return false
        }
        if (spinnerKategori.selectedItemPosition == 0) {
            Toast.makeText(this, "Pilih kategori terlebih dahulu!", Toast.LENGTH_SHORT).show()
            return false
        }
        if (!rbPemasukan.isChecked && !rbPengeluaran.isChecked) {
            Toast.makeText(this, "Pilih jenis transaksi terlebih dahulu!", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun simpanData() {
        val tanggal = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).format(Date())
        val jenis   = if (rbPemasukan.isChecked) "Pemasukan" else "Pengeluaran"

        val transaksi = Transaksi(
            judul    = etJudul.text.toString().trim(),
            nominal  = etNominal.text.toString().trim().toLong(),
            kategori = spinnerKategori.selectedItem.toString(),
            jenis    = jenis,
            tanggal  = tanggal
        )

        val berhasil = dbHelper.insertTransaksi(transaksi)
        if (berhasil) {
            Toast.makeText(this, "✅ Transaksi berhasil disimpan!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "❌ Gagal menyimpan transaksi!", Toast.LENGTH_SHORT).show()
        }
    }
}