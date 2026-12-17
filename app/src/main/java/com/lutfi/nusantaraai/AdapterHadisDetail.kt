package com.lutfi.nusantaraai

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AdapterHadisDetail(private val listHadis: List<ModelHadis>) :
    RecyclerView.Adapter<AdapterHadisDetail.ViewHolder>() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNomor: TextView = view.findViewById(R.id.tvNomorHadis)
        val tvArab: TextView = view.findViewById(R.id.tvTeksArab)
        val tvTerjemahan: TextView = view.findViewById(R.id.tvTerjemahan)
        val btnSyarah: Button = view.findViewById(R.id.btnSyarahAi)
        val pbSyarah: ProgressBar = view.findViewById(R.id.pbSyarah)
        val tvHasilSyarah: TextView = view.findViewById(R.id.tvHasilSyarah)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hadis_detail, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val hadis = listHadis[position]
        holder.tvNomor.text = "Hadis No. ${hadis.nomor}"
        holder.tvArab.text = hadis.arab
        holder.tvTerjemahan.text = hadis.terjemahan

        holder.btnSyarah.setOnClickListener {
            holder.btnSyarah.visibility = View.GONE
            holder.pbSyarah.visibility = View.VISIBLE
            
            val context = holder.itemView.context
            (context as? androidx.appcompat.app.AppCompatActivity)?.lifecycleScope?.launch {
                val hasil = panggilSyarahAi(context, hadis.arab)
                holder.pbSyarah.visibility = View.GONE
                
                if (hasil.teks != null) {
                    holder.tvHasilSyarah.text = hasil.teks
                    holder.tvHasilSyarah.visibility = View.VISIBLE
                } else {
                    Toast.makeText(context, hasil.pesan, Toast.LENGTH_LONG).show()
                    holder.btnSyarah.visibility = View.VISIBLE
                }
            }
        }
    }

    private suspend fun panggilSyarahAi(context: Context, teksArab: String): GeminiAi.Hasil =
        withContext(Dispatchers.IO) {
            val systemPrompt = "Anda adalah ulama ahli hadis. Berikan terjemahan bahasa Indonesia dan penjelasan (syarah) singkat dari hadis yang diberikan. ATURAN WAJIB: JANGAN pernah menulis kalimat pembuka seperti 'Berikut terjemahannya' atau 'Sebagai AI'. Langsung berikan format:\n\n**Terjemahan:**\n[teks terjemahan]\n\n**Syarah:**\n[penjelasan]"
            GeminiAi.panggil(context, client, teksArab, systemPrompt)
        }

    override fun getItemCount(): Int = listHadis.size
}