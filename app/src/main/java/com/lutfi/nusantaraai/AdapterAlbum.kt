package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterAlbum(
    private val listAlbum: List<ModelAlbum>,
    private val onClick: (ModelAlbum) -> Unit
) : RecyclerView.Adapter<AdapterAlbum.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNamaAlbum)
        val tvJumlah: TextView = view.findViewById(R.id.tvJumlahLagu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_album, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val album = listAlbum[position]
        holder.tvNama.text = album.namaAlbum
        holder.tvJumlah.text = "${album.jumlahLagu} Lagu"
        
        holder.itemView.setOnClickListener {
            onClick(album)
        }
    }

    override fun getItemCount(): Int = listAlbum.size
}