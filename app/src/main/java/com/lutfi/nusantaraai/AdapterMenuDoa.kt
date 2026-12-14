package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Daftar menu vertikal satu baris satu menu, seperti daftar menu WhatsApp.
 * Tiap baris diumumkan pembaca layar satu kali: judul beserta keterangannya.
 */
class AdapterMenuDoa(
    private val daftar: List<Pair<String, String>>,
    private val saatDiketuk: (Int) -> Unit
) : RecyclerView.Adapter<AdapterMenuDoa.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvJudul: TextView = view.findViewById(R.id.tvJudulMenuDoa)
        val tvKeterangan: TextView = view.findViewById(R.id.tvKeteranganMenuDoa)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu_doa, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (judul, keterangan) = daftar[position]
        holder.tvJudul.text = judul
        holder.tvKeterangan.text = keterangan
        holder.tvKeterangan.visibility =
            if (keterangan.isBlank()) View.GONE else View.VISIBLE
        // Satu pengumuman per baris untuk TalkBack/CSR.
        holder.itemView.contentDescription =
            if (keterangan.isBlank()) judul else "$judul, $keterangan"
        holder.itemView.setOnClickListener { saatDiketuk(holder.bindingAdapterPosition) }
    }

    override fun getItemCount(): Int = daftar.size
}
