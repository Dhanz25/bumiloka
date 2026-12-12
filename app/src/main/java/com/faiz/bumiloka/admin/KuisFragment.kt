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
import com.faiz.bumiloka.adapters.AdminKuisAdapter
import com.faiz.bumiloka.data.QuizDataSeeder
import com.faiz.bumiloka.databinding.FragmentKuisBinding
import com.faiz.bumiloka.model.Kuis

class KuisFragment : Fragment() {

    private var _binding: FragmentKuisBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminViewModel by viewModels()
    private lateinit var adapter: AdminKuisAdapter
    private var fullList = listOf<Kuis>()
    private var currentQuery = ""
    private var currentLevel = 0 // 0 means all levels
    private var hasAutoSeeded = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKuisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        setupRecyclerView()
        setupSearchView()
        setupChipGroup()
        observeViewModel()

        binding.fabTambahKuis.setOnClickListener {
            navigateToTambah(null)
        }

        viewModel.fetchKuis()
    }

    private fun setupRecyclerView() {
        adapter = AdminKuisAdapter(
            onEdit = { navigateToTambah(it) },
            onDelete = { showDeleteConfirmation(it) }
        )
        binding.rvKuis.layoutManager = LinearLayoutManager(requireContext())
        binding.rvKuis.adapter = adapter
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
        val filtered = fullList.filter { kuis ->
            val matchesQuery = currentQuery.isBlank() || kuis.judul.contains(currentQuery, ignoreCase = true)
            val matchesLevel = currentLevel == 0 || kuis.level == currentLevel
            matchesQuery && matchesLevel
        }
        adapter.submitList(filtered)
        binding.layoutEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.rvKuis.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun observeViewModel() {
        viewModel.kuisList.observe(viewLifecycleOwner) { list ->
            fullList = list.sortedByDescending { it.createdAt }
            filterList()

            // Otomatis seeder jika ada kuis standar yang belum masuk ke sistem Firebase atau jika ada duplikat/ekstra
            val existingTitles = list.map { it.judul.trim().lowercase() }.toSet()
            val hasMissingSeedQuiz = QuizDataSeeder.SEED_QUIZZES.any {
                it.judul.trim().lowercase() !in existingTitles
            }
            val hasExtraOrDuplicateQuiz = list.size != QuizDataSeeder.SEED_QUIZZES.size

            if (!hasAutoSeeded && (hasMissingSeedQuiz || hasExtraOrDuplicateQuiz)) {
                hasAutoSeeded = true
                runImportQuizzes(showToast = false)
            }
        }
    }

    private fun runImportQuizzes(showToast: Boolean = true) {
        if (!isAdded) return
        if (showToast) Toast.makeText(requireContext(), "Memasukkan ${QuizDataSeeder.SEED_QUIZZES.size} paket kuis ke sistem...", Toast.LENGTH_SHORT).show()

        QuizDataSeeder.seedAllQuizzes { success, message ->
            if (isAdded) {
                if (showToast) Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                viewModel.fetchKuis()
            }
        }
    }

    private fun showDeleteConfirmation(kuis: Kuis) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Kuis")
            .setMessage("Yakin ingin menghapus kuis \"${kuis.judul}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteKuis(kuis.id) { success ->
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

    private fun navigateToTambah(kuis: Kuis?) {
        val fragment = TambahKuisFragment().apply {
            arguments = Bundle().apply {
                kuis?.let {
                    putString("id", it.id)
                    putString("edukasiId", it.edukasiId)
                    putString("judul", it.judul)
                    putString("deskripsi", it.deskripsi)
                    putString("imageUrl", it.imageUrl)
                    putInt("poinReward", it.poinReward)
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
