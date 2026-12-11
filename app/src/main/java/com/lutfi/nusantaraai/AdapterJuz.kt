package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterJuz(
    private val listJuz: List<ModelJuz>,
    private val onClick: (ModelJuz) -> Unit
) : RecyclerView.Adapter<AdapterJuz.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNomor: TextView = view.findViewById(R.id.tvNomorJuz)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_juz, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val juz = listJuz[position]
        holder.tvNomor.text = if (juz.nomor == 30) "Juz 30 (Juz Amma)" else "Juz ${juz.nomor}"
        holder.itemView.setOnClickListener { onClick(juz) }
    }

    override fun getItemCount(): Int = listJuz.size
}