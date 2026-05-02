package com.example.aplikasicatatkeuangan

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class TransaksiAdapter(private val list: List<Transaksi>) :
    RecyclerView.Adapter<TransaksiAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView   = itemView.findViewById(R.id.cardItem)
        val tvJudul: TextView    = itemView.findViewById(R.id.tvJudul)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val tvNominal: TextView  = itemView.findViewById(R.id.tvNominal)
        val tvTanggal: TextView  = itemView.findViewById(R.id.tvTanggal)
        val tvJenis: TextView    = itemView.findViewById(R.id.tvJenis)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaksi, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transaksi = list[position]
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        holder.tvJudul.text    = transaksi.judul
        holder.tvKategori.text = "📂 ${transaksi.kategori}"
        holder.tvTanggal.text  = "🗓 ${transaksi.tanggal}"
        holder.tvJenis.text    = transaksi.jenis

        if (transaksi.jenis == "Pemasukan") {
            holder.tvNominal.text      = "+ ${formatRupiah.format(transaksi.nominal)}"
            holder.tvNominal.setTextColor(Color.parseColor("#2E7D32"))
            holder.tvJenis.setTextColor(Color.parseColor("#2E7D32"))
            holder.cardView.setCardBackgroundColor(Color.parseColor("#F1F8E9"))
        } else {
            holder.tvNominal.text      = "- ${formatRupiah.format(transaksi.nominal)}"
            holder.tvNominal.setTextColor(Color.parseColor("#B71C1C"))
            holder.tvJenis.setTextColor(Color.parseColor("#B71C1C"))
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"))
        }
    }

    override fun getItemCount(): Int = list.size
}