package com.lutfi.nusantaraai

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class AdapterAyat(
    private val listAyat: List<ModelAyat>,
    private val textSize: Float,
    private val textColor: Int,
    private val isHighlightEnabled: Boolean = true,
    // Ketuk ayat mana saja memilih ayat itu, misalnya untuk
    // difavoritkan dengan tombol Favorit ayat ini.
    private val onAyatDipilih: (Int) -> Unit = {}
) : RecyclerView.Adapter<AdapterAyat.ViewHolder>() {

    private var currentHighlightIndex = -1

    fun setHighlight(index: Int) {
        if (!isHighlightEnabled) return
        val oldIndex = currentHighlightIndex
        currentHighlightIndex = index
        if (oldIndex != -1) notifyItemChanged(oldIndex)
        if (index != -1) notifyItemChanged(index)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.cardAyat)
        val tvNomor: TextView = view.findViewById(R.id.tvNomorAyat)
        val tvArab: TextView = view.findViewById(R.id.tvArabAyat)
        val tvTerjemahan: TextView = view.findViewById(R.id.tvTerjemahanAyat)
        val tvTafsir: TextView = view.findViewById(R.id.tvTafsirAyat)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ayat, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ayat = listAyat[position]
        holder.tvNomor.text = "Ayat ${ayat.nomor}"
        holder.tvArab.text = ayat.arab
        holder.tvTerjemahan.text = ayat.terjemahan
        holder.tvTafsir.text = "Tafsir: ${ayat.tafsir}"
        holder.card.setOnClickListener {
            setHighlight(position)
            onAyatDipilih(ayat.nomor)
        }
        holder.tvArab.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, textSize)
        holder.tvArab.setTextColor(textColor)

        if (isHighlightEnabled && position == currentHighlightIndex) {
            holder.card.setStrokeColor(Color.YELLOW)
            holder.card.strokeWidth = 4
            holder.card.setCardBackgroundColor(Color.parseColor("#334155"))
        } else {
            holder.card.setStrokeColor(Color.TRANSPARENT)
            holder.card.strokeWidth = 0
            holder.card.setCardBackgroundColor(Color.parseColor("#1E293B"))
        }
    }

    override fun getItemCount(): Int = listAyat.size
}