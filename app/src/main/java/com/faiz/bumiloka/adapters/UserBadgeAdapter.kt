package com.faiz.bumiloka.adapters

import android.app.Dialog
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.faiz.bumiloka.BadgeHelper
import com.faiz.bumiloka.BadgeVisualHelper
import com.faiz.bumiloka.R
import com.faiz.bumiloka.model.Badge
import com.google.android.material.button.MaterialButton

class UserBadgeAdapter(private val badgeList: List<Badge>) :
    RecyclerView.Adapter<UserBadgeAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivBadgeIcon: ImageView = view.findViewById(R.id.ivBadgeIcon)
        val tvBadgeName: TextView = view.findViewById(R.id.tvBadgeName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_badge_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val badge = badgeList[position]
        holder.tvBadgeName.text = badge.nama
        
        BadgeVisualHelper.renderBadge(holder.ivBadgeIcon, badge.nama, badge.level)
        
        val context = holder.itemView.context
        val isOwned = BadgeHelper.punyaBadge(context, badge.id, badge.nama)
        
        if (isOwned) {
            holder.ivBadgeIcon.colorFilter = null
            holder.ivBadgeIcon.alpha = 1.0f
            holder.tvBadgeName.alpha = 1.0f
        } else {
            val matrix = ColorMatrix()
            matrix.setSaturation(0f)
            val filter = ColorMatrixColorFilter(matrix)
            holder.ivBadgeIcon.colorFilter = filter
            holder.ivBadgeIcon.alpha = 0.5f
            holder.tvBadgeName.alpha = 0.5f
        }
        
        holder.itemView.setOnClickListener {
            showBadgeDialog(context, badge, isOwned)
        }
    }

    private fun showBadgeDialog(context: android.content.Context, badge: Badge, isOwned: Boolean) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_badge_detail)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        
        // Atur lebar dialog agar responsif dan tidak membesar berlebihan di layar lebar
        val displayMetrics = context.resources.displayMetrics
        val maxWidth = (displayMetrics.widthPixels * 0.85).toInt()
        val maxPx = (360 * displayMetrics.density).toInt()
        val finalWidth = minOf(maxWidth, maxPx)
        dialog.window?.setLayout(
            finalWidth,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val ivIcon = dialog.findViewById<ImageView>(R.id.ivBadgeIcon)
        val tvName = dialog.findViewById<TextView>(R.id.tvBadgeName)
        val tvDesc = dialog.findViewById<TextView>(R.id.tvBadgeDescription)
        val btnClose = dialog.findViewById<MaterialButton>(R.id.btnClose)

        tvName.text = badge.nama
        val descText = if (isOwned) {
            if (badge.deskripsi.isNotEmpty()) badge.deskripsi else "Lencana apresiasi BumiLoka."
        } else {
            if (badge.kriteria.isNotEmpty()) "Kriteria: ${badge.kriteria}" else if (badge.deskripsi.isNotEmpty()) badge.deskripsi else "Belum didapatkan"
        }
        tvDesc.text = descText
        
        BadgeVisualHelper.renderBadge(ivIcon, badge.nama, badge.level)
        
        if (!isOwned) {
            val matrix = ColorMatrix()
            matrix.setSaturation(0f)
            ivIcon.colorFilter = ColorMatrixColorFilter(matrix)
            ivIcon.alpha = 0.5f
        }

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun getItemCount(): Int = badgeList.size
}
