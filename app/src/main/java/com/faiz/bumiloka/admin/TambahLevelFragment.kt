package com.faiz.bumiloka.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.faiz.bumiloka.LevelHelper
import com.faiz.bumiloka.LevelModel
import com.faiz.bumiloka.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.firebase.database.FirebaseDatabase

class TambahLevelFragment : Fragment() {

    private val db = FirebaseDatabase.getInstance().reference.child("levels")
    private var editLevelNumber: Int? = null

    private lateinit var etLevelNumber: EditText
    private lateinit var etLevelTitle: EditText
    private lateinit var etLevelDesc: EditText
    private lateinit var btnSimpan: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var toolbar: MaterialToolbar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tambah_level, container, false)

        toolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        etLevelNumber = view.findViewById(R.id.et_level_number)
        etLevelTitle = view.findViewById(R.id.et_level_title)
        etLevelDesc = view.findViewById(R.id.et_level_desc)
        btnSimpan = view.findViewById(R.id.btn_simpan_level)
        progressBar = view.findViewById(R.id.progress_tambah_level)

        arguments?.let { args ->
            if (args.containsKey("level")) {
                editLevelNumber = args.getInt("level")
                toolbar.title = "Edit Level"
                btnSimpan.text = "Update Level"

                etLevelNumber.setText(editLevelNumber.toString())
                etLevelNumber.isEnabled = false // Mencegah ubah nomor level saat edit
                etLevelTitle.setText(args.getString("title", ""))
                etLevelDesc.setText(args.getString("description", ""))
            }
        }

        btnSimpan.setOnClickListener {
            simpanLevel()
        }

        return view
    }

    private fun simpanLevel() {
        val numStr = etLevelNumber.text.toString().trim()
        val title = etLevelTitle.text.toString().trim()
        val desc = etLevelDesc.text.toString().trim()

        if (numStr.isEmpty()) {
            etLevelNumber.error = "Nomor level wajib diisi"
            return
        }

        val levelNum = numStr.toIntOrNull()
        if (levelNum == null || levelNum <= 0) {
            etLevelNumber.error = "Nomor level harus berupa angka > 0"
            return
        }

        if (title.isEmpty()) {
            etLevelTitle.error = "Judul level wajib diisi"
            return
        }

        if (desc.isEmpty()) {
            etLevelDesc.error = "Deskripsi level wajib diisi"
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSimpan.isEnabled = false

        val levelObj = LevelModel(
            level = levelNum,
            title = title,
            description = desc
        )

        val levelData = mapOf(
            "level" to levelObj.level,
            "title" to levelObj.title,
            "description" to levelObj.description
        )

        db.child(levelNum.toString()).setValue(levelData).addOnCompleteListener { task ->
            if (!isAdded) return@addOnCompleteListener
            val ctx = context ?: return@addOnCompleteListener
            progressBar.visibility = View.GONE
            btnSimpan.isEnabled = true

            // Selalu simpan ke penyimpanan lokal sebagai fallback jika Firebase menolak (Permission denied)
            LevelHelper.saveLocalCustomLevel(ctx, levelObj)

            if (task.isSuccessful) {
                Toast.makeText(ctx, "Level berhasil disimpan!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(ctx, "Level disimpan lokal! (Update Aturan Firebase Rules untuk Online Sync)", Toast.LENGTH_LONG).show()
            }
            parentFragmentManager.popBackStack()
        }
    }
}
