package com.faiz.bumiloka

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object UnlockLevelHelper {

    fun checkAndUnlockNextLevel(context: Context, currentLevel: Int) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val prefMisi = context.getSharedPreferences("MISI_${userId}_LEVEL_$currentLevel", Context.MODE_PRIVATE)
        
        val misi1 = prefMisi.getBoolean("misi1_selesai", false)
        val misi2 = prefMisi.getBoolean("misi2_selesai", false)
        val misi3 = prefMisi.getBoolean("misi3_selesai", false)

        if (misi1 && misi2 && misi3) {
            unlockNextLevel(context, currentLevel + 1)
        }
    }

    fun unlockNextLevel(context: Context, nextLevel: Int) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseDatabase.getInstance().reference.child("users").child(userId)

        db.child("highestUnlockedLevel").get().addOnSuccessListener { snapshot ->
            val highest = (snapshot.value as? Long)?.toInt() ?: 1

            if (nextLevel > highest) {
                db.child("highestUnlockedLevel").setValue(nextLevel)
                
                // Lencana yang diberikan adalah dari level yang diselesaikan (sebelumnya)
                val completedLevel = nextLevel - 1
                if (completedLevel >= 1) {
                    BadgeHelper.tambahBadgeForLevel(context, completedLevel, showPopup = true)
                }
                
                Log.d("UnlockLevel", "Level $nextLevel berhasil dibuka!")
            }
        }.addOnFailureListener { e ->
            Log.e("UnlockLevel", "Gagal unlock level: ${e.message}")
        }
    }

    fun isLevelUnlocked(level: Int, highestUnlocked: Int, totalPoint: Int = 0): Boolean {
        if (level <= 1) return true
        val cumPointsNeeded = LevelHelper.getCumulativePointsForLevel(level)
        return level <= highestUnlocked || totalPoint >= cumPointsNeeded
    }
}
