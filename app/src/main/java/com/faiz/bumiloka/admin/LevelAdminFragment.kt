package com.faiz.bumiloka.admin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.faiz.bumiloka.LevelHelper
import com.faiz.bumiloka.LevelModel
import com.faiz.bumiloka.R
import com.faiz.bumiloka.adapters.LevelAdminAdapter
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.*

class LevelAdminFragment : Fragment() {

    private val db = FirebaseDatabase.getInstance().reference.child("levels")
    private lateinit var rvLevel: RecyclerView
    private lateinit var adapter: LevelAdminAdapter
    private lateinit var tvEmpty: TextView
    private val levelList = mutableListOf<LevelModel>()
    private var dbListener: ValueEventListener? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_level_admin, container, false)

        view.findViewById<MaterialToolbar>(R.id.toolbar)?.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        tvEmpty = view.findViewById(R.id.tv_empty_level)
        rvLevel = view.findViewById(R.id.rv_level_admin)
        rvLevel.layoutManager = LinearLayoutManager(requireContext())

        adapter = LevelAdminAdapter(
            levelList,
            onEdit = { navigateToTambah(it) },
            onDelete = { deleteLevel(it) }
        )
        rvLevel.adapter = adapter

        view.findViewById<FloatingActionButton>(R.id.fab_tambah_level).setOnClickListener {
            navigateToTambah(null)
        }

        loadLevels()
        return view
    }

    private fun loadLevels() {
        dbListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return
                val ctx = context ?: return
                val firebaseLevels = mutableListOf<LevelModel>()

                if (snapshot.exists() && snapshot.hasChildren()) {
                    for (child in snapshot.children) {
                        try {
                            val levelNum = (child.child("level").value as? Long)?.toInt()
                                ?: child.key?.toIntOrNull() ?: 1
                            val title = child.child("title").value?.toString() ?: ""
                            val desc = child.child("description").value?.toString() ?: ""
                            firebaseLevels.add(LevelModel(level = levelNum, title = title, description = desc))
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                levelList.clear()
                levelList.addAll(mergeWithLocalAndDefault(ctx, firebaseLevels))
                adapter.notifyDataSetChanged()
                tvEmpty.visibility = if (levelList.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                if (!isAdded) return
                val ctx = context ?: return
                levelList.clear()
                levelList.addAll(mergeWithLocalAndDefault(ctx, emptyList()))
                adapter.notifyDataSetChanged()
                tvEmpty.visibility = View.GONE
            }
        }
        db.addValueEventListener(dbListener!!)
    }

    private fun getDefaultLevels(): List<LevelModel> {
        return listOf(
            LevelModel(1, "Peduli Lingkungan", "Belajar dasar kepedulian lingkungan."),
            LevelModel(2, "Tentang Sampah", "Mulai aksi nyata mengelola sampah."),
            LevelModel(3, "Hemat Air", "Menjaga keseimbangan ekosistem.")
        )
    }

    private fun mergeWithLocalAndDefault(ctx: Context, firebaseLevels: List<LevelModel>): List<LevelModel> {
        val map = mutableMapOf<Int, LevelModel>()

        // 1. Default levels (1, 2, 3)
        getDefaultLevels().forEach { map[it.level] = it }

        // 2. Local custom levels
        LevelHelper.getLocalCustomLevels(ctx).forEach { map[it.level] = it }

        // 3. Firebase levels
        firebaseLevels.forEach { map[it.level] = it }

        return map.values.sortedBy { it.level }
    }

    private fun deleteLevel(item: LevelModel) {
        val ctx = context ?: return
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Level")
            .setMessage("Yakin ingin menghapus Level ${item.level} (${item.title})?")
            .setPositiveButton("Hapus") { _, _ ->
                LevelHelper.deleteLocalCustomLevel(ctx, item.level)
                db.child(item.level.toString()).removeValue()
                Toast.makeText(requireContext(), "Level berhasil dihapus", Toast.LENGTH_SHORT).show()
                loadLevels()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun navigateToTambah(item: LevelModel?) {
        val fragment = TambahLevelFragment().apply {
            arguments = Bundle().apply {
                item?.let {
                    putInt("level", it.level)
                    putString("title", it.title)
                    putString("description", it.description)
                }
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dbListener?.let { db.removeEventListener(it) }
    }
}
