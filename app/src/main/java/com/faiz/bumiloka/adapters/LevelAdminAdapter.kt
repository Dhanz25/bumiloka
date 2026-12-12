package com.faiz.bumiloka.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.faiz.bumiloka.LevelModel
import com.faiz.bumiloka.R

class LevelAdminAdapter(
    private val list: List<LevelModel>,
    private val onEdit: (LevelModel) -> Unit,
    private val onDelete: (LevelModel) -> Unit
) : RecyclerView.Adapter<LevelAdminAdapter.LevelViewHolder>() {

    class LevelViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumber: TextView = view.findViewById(R.id.tv_level_number)
        val tvTitle: TextView = view.findViewById(R.id.tv_level_title)
        val tvDesc: TextView = view.findViewById(R.id.tv_level_desc)
        val btnEdit: ImageButton = view.findViewById(R.id.btn_edit_level)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_delete_level)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LevelViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_level_admin, parent, false)
        return LevelViewHolder(view)
    }

    override fun onBindViewHolder(holder: LevelViewHolder, position: Int) {
        val item = list[position]
        holder.tvNumber.text = item.level.toString()
        holder.tvTitle.text = item.title
        holder.tvDesc.text = item.description

        holder.btnEdit.setOnClickListener { onEdit(item) }
        holder.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = list.size
}
