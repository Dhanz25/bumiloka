package com.faiz.bumiloka

import android.content.Context
import androidx.fragment.app.FragmentManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Locale

object LevelHelper {

    private val gson = Gson()

    /**
     * Menghasilkan gelar pengguna berdasarkan level (1 s.d. 10+).
     */
    fun getLevelTitle(level: Int): String {
        return when (level) {
            1 -> "Pemula"
            2 -> "Pengamat Bumi"
            3 -> "Pejuang Lingkungan"
            4 -> "Pahlawan Hijau"
            5 -> "Penjaga Ekosistem"
            6 -> "Pelestari Bumi"
            7 -> "Inovator Hijau"
            8 -> "Pionir Keberlanjutan"
            9 -> "Ksatria Lingkungan"
            10 -> "Pahlawan Bumi Loka"
            else -> "Master Eco Warrior"
        }
    }

    /**
     * Poin/XP yang dibutuhkan untuk menyelesaikan `level` tertentu (untuk naik ke level berikutnya).
     * Level 1: +100
     * Level 2: +125
     * Level 3: +150
     * Level 4: +175
     * Level 5: +200
     * Level 6: +225
     * Level 7: +250
     * Level 8: +275
     * Level 9: +300
     */
    fun getRequiredXpForLevel(level: Int): Int {
        val lvl = if (level <= 0) 1 else level
        return 100 + (lvl - 1) * 25
    }

    /**
     * Akumulasi total poin yang dibutuhkan untuk membuka `targetLevel`.
     * Level 1: 0 point
     * Level 2: 100 point (+100)
     * Level 3: 225 point (+125)
     * Level 4: 375 point (+150)
     * Level 5: 550 point (+175)
     * Level 6: 750 point (+200)
     * Level 7: 975 point (+225)
     * Level 8: 1.225 point (+250)
     * Level 9: 1.500 point (+275)
     * Level 10: 1.800 point (+300)
     */
    fun getCumulativePointsForLevel(targetLevel: Int): Int {
        if (targetLevel <= 1) return 0
        var total = 0
        for (lvl in 1 until targetLevel) {
            total += getRequiredXpForLevel(lvl)
        }
        return total
    }

    /**
     * Menghasilkan string teks format kebutuhan poin seperti:
     * "100 point (+100)", "225 point (+125)", "1.225 point (+250)", dsb.
     */
    fun getPointRequirementText(level: Int): String {
        if (level <= 1) return "0 point"
        val cumulative = getCumulativePointsForLevel(level)
        val increment = getRequiredXpForLevel(level - 1)
        val formattedCum = String.format(Locale("id", "ID"), "%,d", cumulative).replace(',', '.')
        return "$formattedCum point (+$increment)"
    }

    /**
     * Menghitung level tertinggi yang berhasil dibuka berdasarkan akumulasi total point user.
     */
    fun calculateUnlockedLevelFromTotalPoint(totalPoint: Int): Int {
        var unlocked = 1
        var lvl = 2
        while (true) {
            val cumNeeded = getCumulativePointsForLevel(lvl)
            if (totalPoint >= cumNeeded) {
                unlocked = lvl
                lvl++
            } else {
                break
            }
        }
        return unlocked
    }

    fun getDefaultLevels(): List<LevelModel> {
        return listOf(
            LevelModel(1, "Peduli Lingkungan", "Belajar dasar kepedulian lingkungan."),
            LevelModel(2, "Tentang Sampah", "Mulai aksi nyata mengelola sampah."),
            LevelModel(3, "Hemat Air", "Menjaga keseimbangan ekosistem."),
            LevelModel(4, "Energi Terbarukan", "Pemanfaatan energi ramah lingkungan."),
            LevelModel(5, "Penghijauan & Resapan", "Menjaga kelestarian pepohonan dan air."),
            LevelModel(6, "Pengurangan Emisi", "Mengurangi jejak karbon harian."),
            LevelModel(7, "Daur Ulang Kreatif", "Mengolah limbah menjadi produk bernilai."),
            LevelModel(8, "Konservasi Hayati", "Melindungi flora dan fauna lokal."),
            LevelModel(9, "Gaya Hidup Eco", "Menerapkan prinsip edugreen sehari-hari."),
            LevelModel(10, "Pahlawan Bumi Loka", "Menjadi garda terdepan pelindung bumi.")
        )
    }

    fun getLocalCustomLevels(context: Context): List<LevelModel> {
        val pref = context.getSharedPreferences("CUSTOM_LEVELS_PREF", Context.MODE_PRIVATE)
        val jsonStr = pref.getString("custom_levels_json", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<LevelModel>>() {}.type
            gson.fromJson(jsonStr, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveLocalCustomLevel(context: Context, level: LevelModel) {
        val current = getLocalCustomLevels(context).toMutableList()
        current.removeAll { it.level == level.level }
        current.add(level)
        current.sortBy { it.level }
        context.getSharedPreferences("CUSTOM_LEVELS_PREF", Context.MODE_PRIVATE)
            .edit().putString("custom_levels_json", gson.toJson(current)).apply()
    }

    fun deleteLocalCustomLevel(context: Context, levelNum: Int) {
        val current = getLocalCustomLevels(context).toMutableList()
        current.removeAll { it.level == levelNum }
        context.getSharedPreferences("CUSTOM_LEVELS_PREF", Context.MODE_PRIVATE)
            .edit().putString("custom_levels_json", gson.toJson(current)).apply()
    }

    /**
     * Mengambil seluruh level yang tersedia (Default + Lokal + Firebase).
     */
    fun getAllLevels(context: Context, callback: (List<LevelModel>) -> Unit) {
        val dbLevels = FirebaseDatabase.getInstance().reference.child("levels")
        dbLevels.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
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
                getDefaultLevels().forEach { map[it.level] = it }
                getLocalCustomLevels(context).forEach { map[it.level] = it }
                firebaseLevels.forEach { map[it.level] = it }

                callback(map.values.sortedBy { it.level })
            }

            override fun onCancelled(error: DatabaseError) {
                val map = mutableMapOf<Int, LevelModel>()
                getDefaultLevels().forEach { map[it.level] = it }
                getLocalCustomLevels(context).forEach { map[it.level] = it }
                callback(map.values.sortedBy { it.level })
            }
        })
    }

    /**
     * Mengambil level aktif yang sedang dipilih oleh user (untuk filter konten).
     */
    fun getCurrentLevel(context: Context, callback: (Int) -> Unit) {
        val localLevel = getCurrentLevelLocal(context)
        callback(localLevel)
    }

    fun getHighestUnlockedLevel(callback: (Int) -> Unit) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return callback(1)
        val db = FirebaseDatabase.getInstance().reference.child("users").child(userId)
        
        db.get().addOnSuccessListener { snapshot ->
            val highest = (snapshot.child("highestUnlockedLevel").value as? Long)?.toInt() ?: 1
            val totalPoint = (snapshot.child("totalPoint").value as? Long)?.toInt() ?: 0
            val levelFromPoint = calculateUnlockedLevelFromTotalPoint(totalPoint)
            val finalHighest = Math.max(highest, levelFromPoint)
            callback(finalHighest)
        }.addOnFailureListener {
            callback(1)
        }
    }

    fun getCurrentLevelLocal(context: Context): Int {
        val pref = context.getSharedPreferences("LEVEL_SYSTEM", Context.MODE_PRIVATE)
        return pref.getInt("current_level", 1)
    }

    /**
     * Menyimpan level yang dipilih secara eksplisit oleh user.
     */
    fun saveSelectedLevel(context: Context, level: Int, onComplete: () -> Unit = {}) {
        val pref = context.getSharedPreferences("LEVEL_SYSTEM", Context.MODE_PRIVATE)
        pref.edit().putInt("current_level", level).apply()

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseDatabase.getInstance().reference.child("users").child(userId)
        db.child("level").setValue(level).addOnSuccessListener { onComplete() }
    }

    fun resetProgressPerLevel(context: Context, userId: String, nextLevel: Int, sisaXP: Int, onComplete: () -> Unit) {
        val prefSystem = context.getSharedPreferences("LEVEL_SYSTEM", Context.MODE_PRIVATE)
        prefSystem.edit().putInt("current_level", nextLevel).apply()

        // Berikan lencana untuk level sebelumnya yang baru diselesaikan
        val completedLevel = nextLevel - 1
        if (completedLevel >= 1) {
            BadgeHelper.tambahBadgeForLevel(context, completedLevel, showPopup = true)
        }

        val db = FirebaseDatabase.getInstance().reference.child("users").child(userId)
        db.get().addOnSuccessListener { snapshot ->
            val currentHighest = (snapshot.child("highestUnlockedLevel").value as? Long)?.toInt() ?: 1
            val finalHighest = Math.max(currentHighest, nextLevel)

            val updates = mutableMapOf<String, Any>(
                "level" to nextLevel,
                "xp" to sisaXP,
                "misiTercapai" to 0,
                "highestUnlockedLevel" to finalHighest
            )
            db.updateChildren(updates).addOnSuccessListener { onComplete() }
        }.addOnFailureListener {
            val updates = mutableMapOf<String, Any>(
                "level" to nextLevel,
                "xp" to sisaXP,
                "misiTercapai" to 0,
                "highestUnlockedLevel" to nextLevel
            )
            db.updateChildren(updates).addOnSuccessListener { onComplete() }
        }
    }

    fun openQuizFragment(level: Int, index: Int, fragmentManager: FragmentManager) {
        val quizId = when(level) {
            1 -> index.toString()
            2 -> (index + 3).toString()
            3 -> (index + 6).toString()
            else -> index.toString()
        }
        val fragment = QuizSoalFragment.newInstance(quizId, level)
        fragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}
