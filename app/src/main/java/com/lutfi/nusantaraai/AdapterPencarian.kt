package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Daftar hasil pencarian Al-Qur'an: satu baris per hasil, label
 * Indonesia jelas dan dibaca TalkBack sekali saja per baris.
 * Ketuk baris langsung memutar hasil itu (ditangani pemanggil).
 */
class AdapterPencarian(
    private val daftarLabel: List<String>,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<AdapterPencarian.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLabel: TextView = view.findViewById(R.id.tvNomorJuz)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_juz, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val label = daftarLabel[position]
        holder.tvLabel.text = label
        // Satu pengumuman per baris: label dibaca dari barisnya,
        // teks di dalamnya tidak dibaca ulang.
        holder.tvLabel.importantForAccessibility =
            View.IMPORTANT_FOR_ACCESSIBILITY_NO
        holder.itemView.contentDescription = label
        holder.itemView.setOnClickListener { onClick(position) }
    }

    override fun getItemCount(): Int = daftarLabel.size
}
