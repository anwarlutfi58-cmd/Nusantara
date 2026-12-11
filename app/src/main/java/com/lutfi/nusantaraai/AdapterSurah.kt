package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterSurah(
    private val listSurah: List<ModelSurah>,
    private val onClick: (ModelSurah) -> Unit
) : RecyclerView.Adapter<AdapterSurah.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNomor: TextView = view.findViewById(R.id.tvNomorSurah)
        val tvNama: TextView = view.findViewById(R.id.tvNamaSurah)
        val tvAyat: TextView = view.findViewById(R.id.tvJumlahAyat)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_surah, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val surah = listSurah[position]
        holder.tvNomor.text = surah.nomor.toString()
        holder.tvNama.text = surah.nama
        holder.tvAyat.text = "${surah.jumlahAyat} Ayat"
        
        holder.itemView.setOnClickListener {
            onClick(surah)
        }
    }

    override fun getItemCount(): Int = listSurah.size
}