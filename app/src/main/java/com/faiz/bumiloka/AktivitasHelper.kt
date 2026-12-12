package com.faiz.bumiloka

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.Toast
import com.faiz.bumiloka.data.local.NotificationDatabase
import com.faiz.bumiloka.data.model.NotificationEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AktivitasHelper {

    private fun safeToInt(value: Any?): Int {
        return when (value) {
            is Long -> value.toInt()
            is Int -> value
            is Double -> value.toInt()
            is String -> value.toIntOrNull() ?: 0
            else -> 0
        }
    }

    private fun saveLocalNotification(context: Context, title: String, body: String, category: String = "Sistem") {
        val database = NotificationDatabase.getDatabase(context.applicationContext)
        val dao = database.notificationDao()
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
        CoroutineScope(Dispatchers.IO).launch {
            dao.insertNotification(
                NotificationEntity(
                    title = title,
                    body = body,
                    timestamp = System.currentTimeMillis(),
                    category = category,
                    userId = userId
                )
            )
        }
    }

    fun tambahPoint(
        context: Context?,
        tambahanXP: Int,
        sumber: String = "Aktivitas",
        showNotification: Boolean = true,
        recordActivity: Boolean = true
    ) {
        val ctx = context ?: return
        val appCtx = ctx.applicationContext
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        if (recordActivity && tambahanXP > 0) {
            AktivitasManager.tambahAktivitas(
                appCtx,
                "Mendapatkan +$tambahanXP XP dari $sumber",
                "XP",
                tambahanXP
            )
        }

        val db = FirebaseDatabase.getInstance().reference.child("users").child(userId)

        db.get().addOnSuccessListener { snapshot ->
            try {
                var currentLevel = if (snapshot.exists()) {
                    safeToInt(snapshot.child("level").value).let { if (it <= 0) 1 else it }
                } else 1
                var currentXP = if (snapshot.exists()) safeToInt(snapshot.child("xp").value) else 0
                var totalPoint = if (snapshot.exists()) safeToInt(snapshot.child("totalPoint").value) else 0

                Log.d("AktivitasHelper", "XP Awal: $currentXP, Tambahan: $tambahanXP dari $sumber")

                currentXP += tambahanXP
                totalPoint += tambahanXP

                var requiredXP = LevelHelper.getRequiredXpForLevel(currentLevel)
                var naikLevel = false
                while (currentXP >= requiredXP) {
                    currentXP -= requiredXP
                    currentLevel++
                    naikLevel = true
                    requiredXP = LevelHelper.getRequiredXpForLevel(currentLevel)
                }

                var highestUnlocked = if (snapshot.exists()) safeToInt(snapshot.child("highestUnlockedLevel").value) else 1
                if (highestUnlocked <= 0) highestUnlocked = 1

                if (currentLevel > highestUnlocked) {
                    highestUnlocked = currentLevel
                }

                val levelFromPoints = LevelHelper.calculateUnlockedLevelFromTotalPoint(totalPoint)
                if (levelFromPoints > highestUnlocked) {
                    highestUnlocked = levelFromPoints
                }

                Log.d("AktivitasHelper", "XP Akhir: $currentXP, Level Baru: $currentLevel, Naik Level: $naikLevel, Highest: $highestUnlocked")

                val updates = mapOf(
                    "level" to currentLevel,
                    "xp" to currentXP,
                    "totalPoint" to totalPoint,
                    "highestUnlockedLevel" to highestUnlocked
                )

                val requiredForNext = LevelHelper.getRequiredXpForLevel(currentLevel)
                db.updateChildren(updates).addOnSuccessListener {
                    Handler(Looper.getMainLooper()).post {
                        if (!naikLevel) {
                            Toast.makeText(appCtx, "+$tambahanXP XP ($currentXP/$requiredForNext)", Toast.LENGTH_SHORT).show()
                        }
                    }

                    if (showNotification) {
                        val msg = if (naikLevel) "Luar biasa! Kamu mencapai Level $currentLevel!"
                        else "Selamat! Kamu mendapatkan +$tambahanXP XP dari $sumber."
                        saveLocalNotification(appCtx, if (naikLevel) "Naik Level!" else "Poin Didapat!", msg, "Reward")
                    }
                }

                if (naikLevel) {
                    val completedLevel = currentLevel - 1
                    if (completedLevel >= 1) {
                        BadgeHelper.tambahBadgeForLevel(appCtx, completedLevel, showPopup = true)
                    }
                    
                    if (ctx is Activity && !ctx.isFinishing) {
                        showLevelUpPopup(ctx, userId, currentLevel, currentXP)
                    }
                }
            } catch (e: Exception) {
                Log.e("AktivitasHelper", "Error: ${e.message}")
            }
        }
    }

    private fun showLevelUpPopup(context: Context, userId: String, nextLevel: Int, sisaXP: Int) {
        try {
            val inflater = LayoutInflater.from(context)
            val notifView = inflater.inflate(R.layout.popup_naiklevel, null)
            val notifDialog = AlertDialog.Builder(context)
                .setView(notifView)
                .setCancelable(false)
                .create()

            notifDialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            notifDialog.show()

            notifView.findViewById<Button>(R.id.btnLanjutPopup)?.setOnClickListener {
                notifDialog.dismiss()
                LevelHelper.resetProgressPerLevel(context, userId, nextLevel, sisaXP) {
                    val intent = Intent(context, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent)
                }
            }
        } catch (e: Exception) {
            Log.e("AktivitasHelper", "Dialog Error: ${e.message}")
        }
    }

    fun tambahMisiSelesai(
        context: Context?,
        sumber: String = "Misi",
        showNotification: Boolean = true,
        recordActivity: Boolean = true
    ) {
        val ctx = context ?: return
        val appCtx = ctx.applicationContext
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        if (recordActivity) {
            AktivitasManager.tambahAktivitas(appCtx, "Menyelesaikan $sumber", "MISI", 0)
        }

        val db = FirebaseDatabase.getInstance().reference.child("users").child(userId)

        db.child("misiTercapai").get().addOnSuccessListener { snapshot ->
            val currentMisi = safeToInt(snapshot.value)
            db.child("misiTercapai").setValue(currentMisi + 1).addOnSuccessListener {
                if (showNotification) {
                    saveLocalNotification(appCtx, "Misi Selesai", "$sumber telah kamu selesaikan.", "Aktivitas")
                }
            }
        }
    }
}
