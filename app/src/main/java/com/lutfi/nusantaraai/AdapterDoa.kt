package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterDoa(private val listDoa: List<ModelDoa>) :
    RecyclerView.Adapter<AdapterDoa.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvJudul: TextView = view.findViewById(R.id.tvJudulDoa)
        val tvArab: TextView = view.findViewById(R.id.tvArabDoa)
        val tvLatin: TextView = view.findViewById(R.id.tvLatinDoa)
        val tvArti: TextView = view.findViewById(R.id.tvArtiDoa)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_doa, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val doa = listDoa[position]
        holder.tvJudul.text = doa.judul
        holder.tvArab.text = doa.arab
        holder.tvLatin.text = doa.latin
        holder.tvArti.text = doa.arti
    }

    override fun getItemCount(): Int = listDoa.size
}