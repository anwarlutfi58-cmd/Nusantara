package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class ChatItem {
    data class UserMessage(val text: String, val time: String) : ChatItem()
    data class AiMessage(val text: String, val time: String) : ChatItem()
    object Loading : ChatItem()
}

class ChatAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<ChatItem>()

    companion object {
        private const val TYPE_USER = 1
        private const val TYPE_AI = 2
        private const val TYPE_LOADING = 3
    }

    fun addUserMessage(text: String) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        items.add(ChatItem.UserMessage(text, time))
        notifyItemInserted(items.size - 1)
    }

    fun addAiMessage(text: String) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        items.add(ChatItem.AiMessage(text, time))
        notifyItemInserted(items.size - 1)
    }

    fun showLoading() {
        items.add(ChatItem.Loading)
        notifyItemInserted(items.size - 1)
    }

    fun hideLoading() {
        val idx = items.indexOf(ChatItem.Loading)
        if (idx != -1) {
            items.removeAt(idx)
            notifyItemRemoved(idx)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is ChatItem.UserMessage -> TYPE_USER
            is ChatItem.AiMessage -> TYPE_AI
            is ChatItem.Loading -> TYPE_LOADING
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_USER -> {
                val v = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_user, parent, false)
                UserViewHolder(v)
            }
            TYPE_AI -> {
                val v = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_ai, parent, false)
                AiViewHolder(v)
            }
            else -> {
                val v = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_loading, parent, false)
                LoadingViewHolder(v)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ChatItem.UserMessage -> (holder as UserViewHolder).bind(item)
            is ChatItem.AiMessage -> (holder as AiViewHolder).bind(item)
            is ChatItem.Loading -> { /* static */ }
        }
    }

    override fun getItemCount(): Int = items.size

    class UserViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        private val tvPesan: TextView = v.findViewById(R.id.tvPesan)
        private val tvWaktu: TextView = v.findViewById(R.id.tvWaktu)
        fun bind(item: ChatItem.UserMessage) {
            tvPesan.text = item.text
            tvWaktu.text = item.time
        }
    }

    class AiViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        private val tvPesan: TextView = v.findViewById(R.id.tvPesan)
        private val tvWaktu: TextView = v.findViewById(R.id.tvWaktu)
        fun bind(item: ChatItem.AiMessage) {
            // Format sederhana: bold dan enter
            val formatted = item.text
                .replace("\n", "<br>")
                .replace(Regex("\\*\\*(.+?)\\*\\*"), "<b>$1</b>")
            tvPesan.text = android.text.Html.fromHtml(formatted, android.text.Html.FROM_HTML_MODE_LEGACY)
            tvWaktu.text = item.time
        }
    }

    class LoadingViewHolder(v: View) : RecyclerView.ViewHolder(v)
}