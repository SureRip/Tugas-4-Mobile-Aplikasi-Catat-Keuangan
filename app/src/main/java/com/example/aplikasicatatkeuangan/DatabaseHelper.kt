package com.example.aplikasicatatkeuangan

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME    = "keuangan.db"
        const val DATABASE_VERSION = 1
        const val TABLE_NAME       = "transaksi"
        const val COL_ID           = "id"
        const val COL_JUDUL        = "judul"
        const val COL_NOMINAL      = "nominal"
        const val COL_KATEGORI     = "kategori"
        const val COL_JENIS        = "jenis"
        const val COL_TANGGAL      = "tanggal"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID       INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_JUDUL    TEXT NOT NULL,
                $COL_NOMINAL  INTEGER NOT NULL,
                $COL_KATEGORI TEXT NOT NULL,
                $COL_JENIS    TEXT NOT NULL,
                $COL_TANGGAL  TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // CREATE
    fun insertTransaksi(transaksi: Transaksi): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_JUDUL,    transaksi.judul)
            put(COL_NOMINAL,  transaksi.nominal)
            put(COL_KATEGORI, transaksi.kategori)
            put(COL_JENIS,    transaksi.jenis)
            put(COL_TANGGAL,  transaksi.tanggal)
        }
        val result = db.insert(TABLE_NAME, null, values)
        db.close()
        return result != -1L
    }

    // READ ALL
    fun getAllTransaksi(): List<Transaksi> {
        val list = mutableListOf<Transaksi>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COL_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val transaksi = Transaksi(
                    id       = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    judul    = cursor.getString(cursor.getColumnIndexOrThrow(COL_JUDUL)),
                    nominal  = cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOMINAL)),
                    kategori = cursor.getString(cursor.getColumnIndexOrThrow(COL_KATEGORI)),
                    jenis    = cursor.getString(cursor.getColumnIndexOrThrow(COL_JENIS)),
                    tanggal  = cursor.getString(cursor.getColumnIndexOrThrow(COL_TANGGAL))
                )
                list.add(transaksi)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    // Hitung total pemasukan
    fun getTotalPemasukan(): Long {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COL_NOMINAL) FROM $TABLE_NAME WHERE $COL_JENIS = 'Pemasukan'", null
        )
        var total = 0L
        if (cursor.moveToFirst()) total = cursor.getLong(0)
        cursor.close()
        db.close()
        return total
    }

    // Hitung total pengeluaran
    fun getTotalPengeluaran(): Long {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COL_NOMINAL) FROM $TABLE_NAME WHERE $COL_JENIS = 'Pengeluaran'", null
        )
        var total = 0L
        if (cursor.moveToFirst()) total = cursor.getLong(0)
        cursor.close()
        db.close()
        return total
    }
}