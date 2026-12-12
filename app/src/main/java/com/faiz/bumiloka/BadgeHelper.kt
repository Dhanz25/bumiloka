package com.faiz.bumiloka

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.faiz.bumiloka.model.Badge
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object BadgeHelper {

    private const val PREF_NAME = "BADGE_PREF"

    /**
     * Otomatis memberikan lencana "Langkah Awal" dari database untuk profil lengkap (hanya 1x di awal).
     */
    fun tambahBadgeProfilLengkap(context: Context, showPopup: Boolean = true) {
        val appCtx = context.applicationContext
        val db = FirebaseDatabase.getInstance().reference

        db.child("badges").get().addOnSuccessListener { snapshot ->
            var targetBadgeId: String? = null
            if (snapshot.exists()) {
                // 1. Cari lencana dengan nama "Langkah Awal" di database /badges
                for (child in snapshot.children) {
                    val key = child.key ?: ""
                    val nama = child.child("nama").value?.toString() ?: ""
                    if (nama.equals("Langkah Awal", ignoreCase = true) || key.equals("langkah_awal", ignoreCase = true)) {
                        targetBadgeId = key
                        break
                    }
                }
            }

            val finalId = targetBadgeId ?: "langkah_awal"
            tambahBadge(appCtx, finalId, showPopup)
            if (finalId != "langkah_awal") {
                val pref = appCtx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                pref.edit().putBoolean("langkah_awal", true).apply()
            }
        }.addOnFailureListener {
            tambahBadge(appCtx, "langkah_awal", showPopup)
        }
    }

    /**
     * Otomatis memberikan lencana untuk kenaikan level berdasarkan lencana yang ada di database /badges.
     */
    fun tambahBadgeForLevel(context: Context, level: Int, showPopup: Boolean = true) {
        if (level < 1) return

        val appCtx = context.applicationContext
        val db = FirebaseDatabase.getInstance().reference

        db.child("badges").get().addOnSuccessListener { snapshot ->
            var matchedId: String? = null
            if (snapshot.exists()) {
                for (child in snapshot.children) {
                    val bLevel = (child.child("level").value as? Long)?.toInt() ?: -1
                    if (bLevel == level) {
                        matchedId = child.key
                        break
                    }
                }
            }
            if (matchedId != null) {
                tambahBadge(appCtx, matchedId, showPopup)
            } else {
                val defaultId = "badge_level_$level"
                if (snapshot.hasChild(defaultId)) {
                    tambahBadge(appCtx, defaultId, showPopup)
                }
            }
        }
    }

    fun tambahBadge(context: Context, badgeId: String, showPopup: Boolean = false) {
        if (badgeId.isEmpty()) return

        val appCtx = context.applicationContext
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val pref = appCtx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val isNewBadge = !pref.getBoolean(badgeId, false)

        // Simpan status kepemilikan lokal
        pref.edit().putBoolean(badgeId, true).apply()

        // Simpan ke cloud pengguna (TIDAK pernah mengubah /badges admin)
        val db = FirebaseDatabase.getInstance().reference
        db.child("users").child(userId).child("badges_earned").child(badgeId).setValue(true)
        db.child("users").child(userId).child("lencana").child(badgeId).setValue(true)

        if (isNewBadge) {
            db.child("users").child(userId).child("totalLencana").get().addOnSuccessListener {
                val currentTotal = (it.value as? Long)?.toInt() ?: 0
                db.child("users").child(userId).child("totalLencana").setValue(currentTotal + 1)
            }

            db.child("badges").child(badgeId).get()
                .addOnSuccessListener { snapshot ->
                    val badge = snapshot.getValue(Badge::class.java)
                    val namaBadge = badge?.nama ?: "Lencana Baru"
                    val label = "Mendapatkan Lencana: $namaBadge"
                    AktivitasManager.tambahAktivitas(appCtx, label, "LENCANA", 0)
                }
        }

        if (showPopup && !pref.getBoolean("${badgeId}_popup_shown", false)) {
            fetchAndShowBadgePopup(context, badgeId)
            pref.edit().putBoolean("${badgeId}_popup_shown", true).apply()
        }
    }

    private fun fetchAndShowBadgePopup(context: Context, badgeId: String) {
        FirebaseDatabase.getInstance().reference.child("badges").child(badgeId).get()
            .addOnSuccessListener { snapshot ->
                val badge = snapshot.getValue(Badge::class.java)
                if (badge != null) {
                    badge.id = snapshot.key ?: badgeId
                    showBadgePopup(context, badge)
                }
            }
    }

    private fun showBadgePopup(context: Context, badge: Badge) {
        try {
            val inflater = LayoutInflater.from(context)
            val dialogView = inflater.inflate(R.layout.popup_badge_earned, null)
            val dialog = AlertDialog.Builder(context).setView(dialogView).create()

            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

            val ivBadge = dialogView.findViewById<ImageView>(R.id.ivBadgeLarge)
            val tvTitle = dialogView.findViewById<TextView>(R.id.tvBadgeTitle)
            val btnKlaim = dialogView.findViewById<Button>(R.id.btnKlaim)

            tvTitle.text = badge.nama
            BadgeVisualHelper.renderBadge(ivBadge, badge.nama, badge.level)

            btnKlaim.setOnClickListener { dialog.dismiss() }
            dialog.show()
        } catch (e: Exception) {
            Log.e("BadgeHelper", "Error popup: ${e.message}")
        }
    }

    fun getTotalBadge(context: Context): Int {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return pref.all.count { it.value == true && !it.key.endsWith("_popup_shown") }
    }

    fun punyaBadge(context: Context, badgeId: String, badgeName: String = ""): Boolean {
        if (badgeId.isEmpty() && badgeName.isEmpty()) return false
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (pref.getBoolean(badgeId, false)) return true
        if (badgeId.equals("langkah_awal", ignoreCase = true) || badgeName.equals("Langkah Awal", ignoreCase = true)) {
            return pref.getBoolean("langkah_awal", false) || (badgeId.isNotEmpty() && pref.getBoolean(badgeId, false))
        }
        return false
    }

    fun syncBadges(context: Context, onComplete: ((Int) -> Unit)? = null) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            onComplete?.invoke(0)
            return
        }

        val appCtx = context.applicationContext
        val db = FirebaseDatabase.getInstance().reference

        db.child("users").child(userId).get().addOnSuccessListener { userSnapshot ->
            val pref = appCtx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

            val rawOwnedIds = mutableSetOf<String>()
            userSnapshot.child("badges_earned").children.forEach { child ->
                if (child.value == true || child.value == 1L) {
                    child.key?.let { rawOwnedIds.add(it) }
                }
            }
            userSnapshot.child("lencana").children.forEach { child ->
                if (child.value == true || child.value == 1L) {
                    child.key?.let { rawOwnedIds.add(it) }
                }
            }

            val isProfileComplete = userSnapshot.child("isProfileComplete").getValue(Boolean::class.java) ?: false
            val currentLevel = (userSnapshot.child("level").value as? Long)?.toInt() ?: 1

            val tantanganSelesai = mutableSetOf<String>()
            userSnapshot.child("tantangan_selesai").children.forEach { child ->
                if (child.value == true || child.value == 1L) {
                    child.key?.let { tantanganSelesai.add(it) }
                }
            }

            val prefTantangan = appCtx.getSharedPreferences("TANTANGAN_STATUS_$userId", Context.MODE_PRIVATE)

            db.child("badges").get().addOnSuccessListener { badgeSnapshot ->
                var langkahAwalId: String? = null
                val levelBadgeMap = mutableMapOf<Int, String>()
                val validBadgeIds = mutableSetOf<String>()

                if (badgeSnapshot.exists()) {
                    for (child in badgeSnapshot.children) {
                        val key = child.key ?: continue
                        validBadgeIds.add(key)

                        val nama = child.child("nama").value?.toString() ?: ""
                        val bLevel = (child.child("level").value as? Long)?.toInt() ?: -1

                        if (nama.equals("Langkah Awal", ignoreCase = true) || key.equals("langkah_awal", ignoreCase = true)) {
                            langkahAwalId = key
                        }
                        if (bLevel >= 1) { // Semua lencana level (mulai dari level 1 untuk kenaikan ke level 2)
                            levelBadgeMap[bLevel] = key
                        }
                    }
                }
                val finalLangkahAwalId = langkahAwalId ?: "langkah_awal"

                db.child("bonus_tantangan").get().addOnSuccessListener { bonusSnapshot ->
                    val completedBadgeIds = mutableSetOf<String>()
                    val prefBonus = appCtx.getSharedPreferences("BONUS_PROGRESS_$userId", Context.MODE_PRIVATE)

                    if (bonusSnapshot.exists()) {
                        for (child in bonusSnapshot.children) {
                            val challengeId = child.key ?: ""
                            val bIdInChallenge = child.child("badgeId").value?.toString() ?: ""
                            val targetDaysInChallenge = (child.child("targetDays").value as? Long)?.toInt() ?: 1
                            val doneCount = prefBonus.getInt("done_$challengeId", 0)

                            if (bIdInChallenge.isNotEmpty()) {
                                val isDone = tantanganSelesai.contains(challengeId) ||
                                        tantanganSelesai.contains("bonus_$challengeId") ||
                                        prefTantangan.getBoolean("challenge_${challengeId}_selesai", false) ||
                                        (targetDaysInChallenge > 0 && doneCount >= targetDaysInChallenge)
                                if (isDone) {
                                    completedBadgeIds.add(bIdInChallenge)
                                }
                            }
                        }
                    }

                    db.child("tantangan").get().addOnSuccessListener { tantanganSnapshot ->
                        if (tantanganSnapshot.exists()) {
                            for (child in tantanganSnapshot.children) {
                                val challengeId = child.key ?: ""
                                val bIdInChallenge = child.child("badgeId").value?.toString() ?: ""
                                if (bIdInChallenge.isNotEmpty()) {
                                    val isDone = tantanganSelesai.contains(challengeId) ||
                                            prefTantangan.getBoolean("challenge_${challengeId}_selesai", false)
                                    if (isDone) {
                                        completedBadgeIds.add(bIdInChallenge)
                                    }
                                }
                            }
                        }

                        val legitimateOwnedIds = mutableSetOf<String>()

                        // A. Profile complete reward: "Langkah Awal"
                        if (isProfileComplete) {
                            legitimateOwnedIds.add("langkah_awal")
                            legitimateOwnedIds.add(finalLangkahAwalId)
                        }

                        // B. Level reward (Level 1+)
                        for ((lvl, bId) in levelBadgeMap) {
                            if (currentLevel > lvl) { // Contoh: currentLevel 2 (baru naik) berhak mendapat lencana level 1
                                legitimateOwnedIds.add(bId)
                            }
                        }

                        // C. Challenge or explicitly completed badges
                        for (bId in rawOwnedIds) {
                            if (!validBadgeIds.contains(bId) && bId != "langkah_awal") continue

                            if (bId == finalLangkahAwalId || bId == "langkah_awal") {
                                if (isProfileComplete) legitimateOwnedIds.add(bId)
                                continue
                            }

                            if (levelBadgeMap.containsValue(bId)) {
                                val lvl = levelBadgeMap.entries.firstOrNull { it.value == bId }?.key ?: 999
                                if (currentLevel >= lvl) legitimateOwnedIds.add(bId)
                                continue
                            }

                            val isChallengeDone = tantanganSelesai.contains(bId) ||
                                    completedBadgeIds.contains(bId) ||
                                    prefTantangan.getBoolean("challenge_${bId}_selesai", false)

                            if (isChallengeDone) {
                                legitimateOwnedIds.add(bId)
                            }
                        }

                        // Clean local PREF
                        pref.edit().clear().apply()
                        val editor = pref.edit()
                        legitimateOwnedIds.forEach { id ->
                            editor.putBoolean(id, true)
                            editor.putBoolean("${id}_popup_shown", true)
                        }
                        editor.apply()

                        // Remove spurious badge IDs from Firebase
                        val spuriousInEarned = rawOwnedIds.filter { !legitimateOwnedIds.contains(it) }
                        val missingInEarned = legitimateOwnedIds.filter { !rawOwnedIds.contains(it) }
                        val currentTotalInFirebase = (userSnapshot.child("totalLencana").value as? Long)?.toInt() ?: -1

                        val updates = mutableMapOf<String, Any?>()

                        if (spuriousInEarned.isNotEmpty()) {
                            spuriousInEarned.forEach { id ->
                                updates["users/$userId/badges_earned/$id"] = null
                                updates["users/$userId/lencana/$id"] = null
                            }
                        }

                        if (missingInEarned.isNotEmpty()) {
                            missingInEarned.forEach { id ->
                                updates["users/$userId/badges_earned/$id"] = true
                                updates["users/$userId/lencana/$id"] = true
                            }
                        }

                        if (currentTotalInFirebase != legitimateOwnedIds.size) {
                            updates["users/$userId/totalLencana"] = legitimateOwnedIds.size
                        }

                        if (updates.isNotEmpty()) {
                            db.updateChildren(updates)
                        }

                        onComplete?.invoke(legitimateOwnedIds.size)
                    }.addOnFailureListener { onComplete?.invoke(0) }
                }.addOnFailureListener { onComplete?.invoke(0) }
            }.addOnFailureListener {
                onComplete?.invoke(0)
            }
        }.addOnFailureListener {
            onComplete?.invoke(getTotalBadge(context))
        }
    }
}
