package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterLagu(
    private val listLagu: List<ModelLagu>,
    private val onClick: (ModelLagu, Int) -> Unit
) : RecyclerView.Adapter<AdapterLagu.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvJudul: TextView = view.findViewById(R.id.tvJudulLagu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lagu, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val lagu = listLagu[position]
        holder.tvJudul.text = lagu.judul
        
        holder.itemView.setOnClickListener {
            onClick(lagu, position)
        }
    }

    override fun getItemCount(): Int = listLagu.size
}