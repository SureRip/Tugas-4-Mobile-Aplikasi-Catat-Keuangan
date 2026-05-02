package com.example.aplikasicatatkeuangan

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvSaldo: TextView
    private lateinit var tvPemasukan: TextView
    private lateinit var tvPengeluaran: TextView
    private lateinit var tvKosong: TextView
    private lateinit var fabTambah: FloatingActionButton
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper      = DatabaseHelper(this)
        recyclerView  = findViewById(R.id.recyclerView)
        tvSaldo       = findViewById(R.id.tvSaldo)
        tvPemasukan   = findViewById(R.id.tvPemasukan)
        tvPengeluaran = findViewById(R.id.tvPengeluaran)
        tvKosong      = findViewById(R.id.tvKosong)
        fabTambah     = findViewById(R.id.fabTambah)

        recyclerView.layoutManager = LinearLayoutManager(this)

        fabTambah.setOnClickListener {
            startActivity(Intent(this, InputActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        val formatRupiah     = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val listTransaksi    = dbHelper.getAllTransaksi()
        val totalPemasukan   = dbHelper.getTotalPemasukan()
        val totalPengeluaran = dbHelper.getTotalPengeluaran()
        val saldo            = totalPemasukan - totalPengeluaran

        tvSaldo.text       = formatRupiah.format(saldo)
        tvPemasukan.text   = formatRupiah.format(totalPemasukan)
        tvPengeluaran.text = formatRupiah.format(totalPengeluaran)

        if (listTransaksi.isEmpty()) {
            tvKosong.visibility     = android.view.View.VISIBLE
            recyclerView.visibility = android.view.View.GONE
        } else {
            tvKosong.visibility     = android.view.View.GONE
            recyclerView.visibility = android.view.View.VISIBLE
            recyclerView.adapter    = TransaksiAdapter(listTransaksi)
        }
    }
}