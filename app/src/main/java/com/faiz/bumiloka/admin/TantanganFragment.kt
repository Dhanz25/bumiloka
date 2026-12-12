package com.faiz.bumiloka.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.faiz.bumiloka.R
import com.faiz.bumiloka.adapters.TantanganAdapter
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.*
import com.faiz.bumiloka.model.Tantangan

class TantanganFragment : Fragment() {

    private val db = FirebaseDatabase.getInstance().reference.child("tantangan")
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TantanganAdapter
    private lateinit var tvEmpty: TextView
    private val tantanganList = mutableListOf<Tantangan>()
    private var dbListener: ValueEventListener? = null
    private var hasAutoSeeded = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tantangan2, container, false)

        view.findViewById<MaterialToolbar>(R.id.toolbar)?.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        tvEmpty = view.findViewById(R.id.tv_empty_tantangan)
        recyclerView = view.findViewById(R.id.rv_tantangan)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = TantanganAdapter(
            tantanganList,
            onEdit = { navigateToTambah(it) },
            onDelete = { deleteTantangan(it) },
            onToggleAktif = { toggleAktif(it) }
        )
        recyclerView.adapter = adapter

        view.findViewById<FloatingActionButton>(R.id.fab_tambah_tantangan).setOnClickListener {
            navigateToTambah(null)
        }

        loadTantangan()
        return view
    }

    private fun loadTantangan() {
        dbListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return
                tantanganList.clear()
                for (child in snapshot.children) {
                    try {
                        val t = child.getValue(Tantangan::class.java)?.copy(id = child.key ?: "")
                        t?.let { tantanganList.add(it) }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                tantanganList.sortByDescending { it.createdAt }
                adapter.notifyDataSetChanged()
                tvEmpty.visibility = if (tantanganList.isEmpty()) View.VISIBLE else View.GONE
                recyclerView.visibility = if (tantanganList.isEmpty()) View.GONE else View.VISIBLE

                val existingTitles = tantanganList.map { it.judul.trim().lowercase() }.toSet()
                val hasMissing = com.faiz.bumiloka.data.TantanganDataSeeder.SEED_TANTANGAN.any {
                    it.judul.trim().lowercase() !in existingTitles
                }
                if (!hasAutoSeeded && hasMissing) {
                    hasAutoSeeded = true
                    com.faiz.bumiloka.data.TantanganDataSeeder.seedAllTantangan { _, _ -> }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                if (isAdded) {
                    Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
        db.addValueEventListener(dbListener!!)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dbListener?.let { db.removeEventListener(it) }
    }

    private fun deleteTantangan(tantangan: Tantangan) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Hapus Tantangan")
            .setMessage("Yakin ingin menghapus \"${tantangan.judul}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                db.child(tantangan.id).removeValue()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun toggleAktif(tantangan: Tantangan) {
        db.child(tantangan.id).child("aktif").setValue(!tantangan.aktif)
    }

    private fun navigateToTambah(tantangan: Tantangan?) {
        val fragment = TambahTantanganFragment().apply {
            arguments = Bundle().apply {
                tantangan?.let {
                    putString("id", it.id)
                    putString("judul", it.judul)
                    putString("deskripsi", it.deskripsi)
                    putString("imageUrl", it.imageUrl)
                    putString("type", it.type)
                    putInt("targetCount", it.targetCount)
                    putString("badgeId", it.badgeId)
                    putString("materiId", it.materiId)
                    putString("quizId", it.quizId)
                    putInt("level", it.level)
                    putBoolean("aktif", it.aktif)
                    putLong("createdAt", it.createdAt)
                }
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}
