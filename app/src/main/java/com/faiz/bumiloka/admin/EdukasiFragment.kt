package com.faiz.bumiloka.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.faiz.bumiloka.R
import com.faiz.bumiloka.adapters.AdminEdukasiAdapter
import com.faiz.bumiloka.databinding.FragmentEdukasiAdminBinding
import com.faiz.bumiloka.model.Edukasi

class EdukasiFragment : Fragment() {

    private var _binding: FragmentEdukasiAdminBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminViewModel by viewModels()
    private lateinit var adapter: AdminEdukasiAdapter
    private var fullList = listOf<Edukasi>()
    private var currentQuery = ""
    private var currentLevel = 0 // 0 means all levels

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEdukasiAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        setupRecyclerView()
        setupSearchView()
        setupChipGroup()
        observeViewModel()

        binding.fabAdd.setOnClickListener {
            navigateToTambah(null)
        }

        viewModel.fetchEdukasi()
    }

    private fun setupRecyclerView() {
        adapter = AdminEdukasiAdapter(
            onEdit = { navigateToTambah(it) },
            onDelete = { showDeleteConfirmation(it) },
            onDetail = { showDetail(it) }
        )
        binding.rvEdukasi.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEdukasi.adapter = adapter
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText.orEmpty()
                filterList()
                return true
            }
        })
    }

    private fun setupChipGroup() {
        val ctx = context ?: return
        com.faiz.bumiloka.LevelHelper.getAllLevels(ctx) { levelList ->
            if (!isAdded) return@getAllLevels

            val chipGroup = binding.chipGroupLevel
            for (i in chipGroup.childCount - 1 downTo 0) {
                val view = chipGroup.getChildAt(i)
                if (view.id != R.id.chip_all) {
                    chipGroup.removeView(view)
                }
            }

            for (levelObj in levelList) {
                val chip = com.google.android.material.chip.Chip(android.view.ContextThemeWrapper(requireContext(), com.google.android.material.R.style.Widget_Material3_Chip_Filter)).apply {
                    id = View.generateViewId()
                    text = "Level ${levelObj.level}"
                    tag = levelObj.level
                    isCheckable = true
                    isClickable = true
                }
                chipGroup.addView(chip)
            }

            chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
                val checkedId = checkedIds.firstOrNull() ?: R.id.chip_all
                if (checkedId == R.id.chip_all) {
                    currentLevel = 0
                } else {
                    val checkedChip = group.findViewById<com.google.android.material.chip.Chip>(checkedId)
                    currentLevel = (checkedChip?.tag as? Int) ?: 0
                }
                filterList()
            }
        }
    }

    private fun filterList() {
        val filtered = fullList.filter { edukasi ->
            val matchesQuery = currentQuery.isBlank() || edukasi.title.contains(currentQuery, ignoreCase = true)
            val matchesLevel = currentLevel == 0 || edukasi.level == currentLevel
            matchesQuery && matchesLevel
        }
        adapter.submitList(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun observeViewModel() {
        viewModel.edukasiList.observe(viewLifecycleOwner) { list ->
            fullList = list.sortedByDescending { it.createdAt }
            filterList()
        }
    }

    private fun showDeleteConfirmation(edukasi: Edukasi) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Materi")
            .setMessage("Yakin ingin menghapus \"${edukasi.title}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteEdukasi(edukasi.id) { success ->
                    if (success) {
                        Toast.makeText(requireContext(), "Berhasil dihapus", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Gagal menghapus", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDetail(edukasi: Edukasi) {
        val detailMsg = StringBuilder()
        detailMsg.append("Level: ${edukasi.level}\n\n")
        detailMsg.append("Deskripsi: ${edukasi.description}\n\n")
        
        detailMsg.append("Section 1: ${edukasi.section1Title.ifEmpty { edukasi.isiTitle }}\n")
        detailMsg.append("Content: ${edukasi.section1Content.ifEmpty { edukasi.content }}\n\n")
        
        detailMsg.append("Section 2: ${edukasi.section2Title.ifEmpty { edukasi.pentingTitle }}\n")
        detailMsg.append("Content: ${edukasi.section2Content.ifEmpty { edukasi.pentingContent }}\n\n")
        
        detailMsg.append("Section 3: ${edukasi.section3Title.ifEmpty { edukasi.contohTitle }}\n")
        detailMsg.append("Content: ${edukasi.section3Content.ifEmpty { edukasi.contohContent }}")

        AlertDialog.Builder(requireContext())
            .setTitle(edukasi.title)
            .setMessage(detailMsg.toString())
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun navigateToTambah(edukasi: Edukasi?) {
        val fragment = TambahEdukasiFragment().apply {
            arguments = Bundle().apply {
                edukasi?.let {
                    putString("id", it.id)
                    putInt("level", it.level)
                    putString("title", it.title)
                    putString("description", it.description)
                    putString("imageUrl", it.imageUrl)
                    
                    putString("section1Title", it.section1Title.ifEmpty { it.isiTitle })
                    putString("section1Content", it.section1Content.ifEmpty { it.content })
                    putString("section2Title", it.section2Title.ifEmpty { it.pentingTitle })
                    putString("section2Content", it.section2Content.ifEmpty { it.pentingContent })
                    putString("section3Title", it.section3Title.ifEmpty { it.contohTitle })
                    putString("section3Content", it.section3Content.ifEmpty { it.contohContent })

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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
