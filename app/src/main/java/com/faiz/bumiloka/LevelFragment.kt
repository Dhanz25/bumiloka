package com.faiz.bumiloka

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class LevelFragment : Fragment(R.layout.fragment_level) {

    private lateinit var rvLevel: RecyclerView
    private var highestUnlocked = 1
    private var activeLevel = 1

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val appBar = view.findViewById<View>(R.id.appBar)
        ViewCompat.setOnApplyWindowInsetsListener(appBar) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        rvLevel = view.findViewById(R.id.rvLevel)

        toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        loadLevels()
    }

    private fun loadLevels() {
        if (!isAdded) return
        val ctx = context ?: return
        LevelHelper.getHighestUnlockedLevel { highest: Int ->
            highestUnlocked = highest
            LevelHelper.getCurrentLevel(ctx) { current: Int ->
                activeLevel = current
                fetchLevelsFromFirebase()
            }
        }
    }

    private fun fetchLevelsFromFirebase() {
        val ctx = context ?: return
        val dbLevels = FirebaseDatabase.getInstance().reference.child("levels")
        dbLevels.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return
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

                val map = mutableMapOf<Int, LevelModel>()
                LevelHelper.getDefaultLevels().forEach { map[it.level] = it }
                LevelHelper.getLocalCustomLevels(ctx).forEach { map[it.level] = it }
                firebaseLevels.forEach { map[it.level] = it }

                setupRecyclerView(map.values.sortedBy { it.level })
            }

            override fun onCancelled(error: DatabaseError) {
                if (!isAdded) return
                val map = mutableMapOf<Int, LevelModel>()
                LevelHelper.getDefaultLevels().forEach { map[it.level] = it }
                LevelHelper.getLocalCustomLevels(ctx).forEach { map[it.level] = it }
                setupRecyclerView(map.values.sortedBy { it.level })
            }
        })
    }

    private fun setupRecyclerView(levels: List<LevelModel>) {
        val ctx = context ?: return
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            FirebaseDatabase.getInstance().reference.child("users").child(userId).get().addOnSuccessListener { snapshot ->
                if (!isAdded) return@addOnSuccessListener
                val totalPoint = (snapshot.child("totalPoint").value as? Long)?.toInt() ?: 0
                val highest = Math.max(highestUnlocked, LevelHelper.calculateUnlockedLevelFromTotalPoint(totalPoint))

                levels.forEach {
                    it.isUnlocked = UnlockLevelHelper.isLevelUnlocked(it.level, highest, totalPoint)
                    it.isActive = it.level == activeLevel
                }

                rvLevel.layoutManager = LinearLayoutManager(ctx)
                rvLevel.adapter = LevelAdapter(levels) { selected ->
                    if (selected.isUnlocked) {
                        LevelHelper.saveSelectedLevel(ctx, selected.level) {
                            if (!isAdded) return@saveSelectedLevel
                            Toast.makeText(ctx, "Berhasil beralih ke Level ${selected.level}", Toast.LENGTH_SHORT).show()
                            parentFragmentManager.popBackStack()
                        }
                    } else {
                        val reqText = LevelHelper.getPointRequirementText(selected.level)
                        Toast.makeText(ctx, "Membutuhkan $reqText untuk membuka!", Toast.LENGTH_SHORT).show()
                    }
                }
            }.addOnFailureListener {
                levels.forEach {
                    it.isUnlocked = it.level <= highestUnlocked
                    it.isActive = it.level == activeLevel
                }
                rvLevel.layoutManager = LinearLayoutManager(ctx)
                rvLevel.adapter = LevelAdapter(levels) { selected ->
                    if (selected.isUnlocked) {
                        LevelHelper.saveSelectedLevel(ctx, selected.level) {
                            if (!isAdded) return@saveSelectedLevel
                            Toast.makeText(ctx, "Berhasil beralih ke Level ${selected.level}", Toast.LENGTH_SHORT).show()
                            parentFragmentManager.popBackStack()
                        }
                    } else {
                        Toast.makeText(ctx, "Selesaikan level sebelumnya untuk membuka!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            levels.forEach {
                it.isUnlocked = it.level <= highestUnlocked
                it.isActive = it.level == activeLevel
            }
            rvLevel.layoutManager = LinearLayoutManager(ctx)
            rvLevel.adapter = LevelAdapter(levels) { selected ->
                if (selected.isUnlocked) {
                    LevelHelper.saveSelectedLevel(ctx, selected.level) {
                        if (!isAdded) return@saveSelectedLevel
                        Toast.makeText(ctx, "Berhasil beralih ke Level ${selected.level}", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.popBackStack()
                    }
                } else {
                    Toast.makeText(ctx, "Selesaikan level sebelumnya untuk membuka!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
