package com.faiz.bumiloka

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AktivitasAdapter(private val list: List<AktivitasItem>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ITEM = 1
    }

    private val timeFormat = SimpleDateFormat("HH:mm", Locale("id", "ID"))

    override fun getItemViewType(position: Int): Int {
        return when (list[position]) {
            is AktivitasItem.Header -> TYPE_HEADER
            is AktivitasItem.Item -> TYPE_ITEM
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_header, parent, false)
            HeaderViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_aktivitas, parent, false)
            ItemViewHolder(view)
        }
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = list[position]) {
            is AktivitasItem.Header -> {
                (holder as HeaderViewHolder).tvHeader.text = item.title
            }
            is AktivitasItem.Item -> {
                val h = holder as ItemViewHolder
                val data = item.data
                h.tvTitle.text = data.title

                val categoryLabel = when (data.type.uppercase()) {
                    "KUIS" -> "Kuis"
                    "MATERI" -> "Materi"
                    "MISI" -> "Misi"
                    "TANTANGAN" -> "Tantangan"
                    "LENCANA" -> "Lencana"
                    "XP" -> "Poin XP"
                    else -> "Aktivitas"
                }
                val timeText = if (data.timestamp > 0L) timeFormat.format(Date(data.timestamp)) else ""
                h.tvTime.text = if (timeText.isNotEmpty()) "$categoryLabel • $timeText" else categoryLabel

                if (data.points > 0) {
                    h.tvPoints.visibility = View.VISIBLE
                    h.tvPoints.text = "+${data.points} XP"
                } else {
                    h.tvPoints.visibility = View.GONE
                }

                val (iconRes, bgHex, tintHex) = when (data.type.uppercase()) {
                    "KUIS" -> Triple(R.drawable.ic_quiz, "#E3F2FD", "#1E88E5")
                    "MATERI" -> Triple(R.drawable.ic_book, "#E8F5E9", "#2E7D32")
                    "MISI" -> Triple(R.drawable.ic_misi, "#FFF8E1", "#F57C00")
                    "TANTANGAN" -> Triple(R.drawable.ic_tantangan, "#F3E5F5", "#8E24AA")
                    "LENCANA" -> Triple(R.drawable.ic_medal, "#FFF8E1", "#FFB300")
                    "XP" -> Triple(R.drawable.ic_bolt, "#E8F5E9", "#16A34A")
                    else -> Triple(R.drawable.ic_eco, "#E8F5E9", "#16A34A")
                }

                h.ivIcon.setImageResource(iconRes)
                h.ivIcon.imageTintList = ColorStateList.valueOf(Color.parseColor(tintHex))
                h.iconContainer.backgroundTintList = ColorStateList.valueOf(Color.parseColor(bgHex))
            }
        }
    }

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvHeader: TextView = view.findViewById(R.id.tvHeader)
    }

    class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val iconContainer: FrameLayout = view.findViewById(R.id.iconContainer)
        val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvPoints: TextView = view.findViewById(R.id.tvPoints)
    }
}
