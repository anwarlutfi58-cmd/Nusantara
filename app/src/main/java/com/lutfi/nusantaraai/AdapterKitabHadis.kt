package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterKitabHadis(
    private val listKitab: List<ModelKitab>,
    private val onClick: (ModelKitab) -> Unit
) : RecyclerView.Adapter<AdapterKitabHadis.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNamaKitab)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kitab_hadis, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val kitab = listKitab[position]
        holder.tvNama.text = kitab.nama
        
        holder.itemView.setOnClickListener {
            onClick(kitab)
        }
    }

    override fun getItemCount(): Int = listKitab.size
}