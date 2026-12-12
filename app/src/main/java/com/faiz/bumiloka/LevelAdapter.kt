package com.faiz.bumiloka

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class LevelAdapter(
    private val list: List<LevelModel>,
    private val onItemClick: (LevelModel) -> Unit
) : RecyclerView.Adapter<LevelAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.cardLevel)
        val ivIcon: ImageView = view.findViewById(R.id.ivLevelIcon)
        val tvNumber: TextView = view.findViewById(R.id.tvLevelNumber)
        val tvTitle: TextView = view.findViewById(R.id.tvLevelTitle)
        val ivLock: ImageView = view.findViewById(R.id.ivLockStatus)
        val tvActive: TextView = view.findViewById(R.id.tvActiveBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_level, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        val theme = LevelVisualHelper.getTheme(item.level)

        holder.tvNumber.text = "Level ${item.level}"
        val reqText = LevelHelper.getPointRequirementText(item.level)
        if (item.level <= 1) {
            holder.tvTitle.text = item.title
        } else {
            holder.tvTitle.text = "${item.title}\n$reqText"
        }

        // Set ikon sesuai level
        holder.ivIcon.setImageResource(theme.iconRes)

        val accentColor = Color.parseColor(theme.accentColorHex)

        if (item.isUnlocked) {
            holder.ivLock.visibility = View.GONE
            holder.card.alpha = 1.0f
            holder.card.isEnabled = true
            holder.ivIcon.imageTintList = ColorStateList.valueOf(accentColor)

            if (item.isActive) {
                holder.tvActive.visibility = View.VISIBLE
                holder.card.strokeColor = accentColor
                holder.card.strokeWidth = 6
                holder.card.setCardBackgroundColor(Color.parseColor("#F4FFF3"))
            } else {
                holder.tvActive.visibility = View.GONE
                holder.card.strokeColor = accentColor
                holder.card.strokeWidth = 3
                holder.card.setCardBackgroundColor(Color.WHITE)
            }
        } else {
            holder.ivLock.visibility = View.VISIBLE
            holder.ivLock.setImageResource(R.drawable.lock)
            holder.card.alpha = 0.5f
            holder.card.strokeWidth = 0
            holder.ivIcon.imageTintList = ColorStateList.valueOf(Color.GRAY)
            holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, android.R.color.darker_gray))
            holder.tvActive.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = list.size
}
