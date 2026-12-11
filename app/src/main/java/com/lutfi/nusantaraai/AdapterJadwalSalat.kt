package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterJadwalSalat(
    private val listJadwal: List<ModelJadwalSalat>,
    private val onClick: (ModelJadwalSalat) -> Unit
) : RecyclerView.Adapter<AdapterJadwalSalat.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNamaSalat)
        val tvWaktu: TextView = view.findViewById(R.id.tvWaktuSalat)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_jadwal_salat, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listJadwal[position]
        holder.tvNama.text = item.nama
        holder.tvWaktu.text = item.waktu
        
        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }

    override fun getItemCount(): Int = listJadwal.size
}