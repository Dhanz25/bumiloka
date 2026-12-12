package com.faiz.bumiloka

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object TantanganStatusHelper {

    fun isTantanganSelesai(context: Context, challengeId: String): Boolean {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
        val prefs = context.getSharedPreferences("TANTANGAN_STATUS_$userId", Context.MODE_PRIVATE)
        return prefs.getBoolean("challenge_${challengeId}_selesai", false)
    }

    fun syncAllProgress(context: Context?, level: Int, type: String, id: String, skor: Int = 0, quizTitle: String = "") {
        val ctx = context ?: return
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
        val kuisPref = ctx.getSharedPreferences("KUIS_${userId}_LEVEL_$level", Context.MODE_PRIVATE)
        val globalKuisPref = ctx.getSharedPreferences("KUIS_$userId", Context.MODE_PRIVATE)
        val misiPref = ctx.getSharedPreferences("MISI_${userId}_LEVEL_$level", Context.MODE_PRIVATE)
        val tantanganPref = ctx.getSharedPreferences("TANTANGAN_STATUS_$userId", Context.MODE_PRIVATE)

        val cleanId = id.replace("kuis_", "").trim()

        when (type) {
            "MATERI" -> {
                val wasMisi1Done = misiPref.getBoolean("misi1_selesai", false)
                if (!wasMisi1Done) {
                    misiPref.edit().putBoolean("misi1_selesai", true).apply()
                    AktivitasHelper.tambahMisiSelesai(ctx, "Misi Materi Level $level", showNotification = true, recordActivity = false)
                }
                tantanganPref.edit().putBoolean("materi_${cleanId}_selesai", true).apply()
                
                if (userId != "guest") {
                    if (!wasMisi1Done) ProgressSyncHelper.saveProgressToFirebase(userId, "MISI_$level", "misi1_selesai", true)
                    ProgressSyncHelper.saveProgressToFirebase(userId, "CHALLENGE", "materi_${cleanId}_selesai", true)
                }
            }
            "QUIZ" -> {
                kuisPref.edit().apply {
                    putBoolean("kuis_${id}_selesai", true)
                    putInt("kuis_${id}_skor", skor)
                    putBoolean("kuis_${cleanId}_selesai", true)
                    putInt("kuis_${cleanId}_skor", skor)

                    val idInt = cleanId.toIntOrNull() ?: 1
                    val quizIndex = if (idInt % 3 == 0) 3 else idInt % 3
                    putBoolean("quiz${quizIndex}_selesai", true)
                    putInt("quiz${quizIndex}_nilai", skor)

                    if (quizIndex == 1) putBoolean("materi1_selesai", true)
                    if (quizIndex == 2) putBoolean("quiz2_selesai", true)
                    if (quizIndex == 3) putBoolean("quiz3_selesai", true)
                }.commit()

                globalKuisPref.edit().apply {
                    putBoolean("kuis_${id}_selesai", true)
                    putInt("kuis_${id}_skor", skor)
                    putBoolean("kuis_${cleanId}_selesai", true)
                    putInt("kuis_${cleanId}_skor", skor)
                }.commit()

                if (userId != "guest") {
                    ProgressSyncHelper.saveProgressToFirebase(userId, "KUIS_$level", "kuis_${cleanId}_selesai", true)
                    ProgressSyncHelper.saveProgressToFirebase(userId, "KUIS_$level", "kuis_${cleanId}_skor", skor)
                    
                    val wasMisi2Done = misiPref.getBoolean("misi2_selesai", false)
                    val wasMisi3Done = misiPref.getBoolean("misi3_selesai", false)
                    
                    if (skor > 0 && !wasMisi2Done) {
                        ProgressSyncHelper.saveProgressToFirebase(userId, "MISI_$level", "misi2_selesai", true)
                        misiPref.edit().putBoolean("misi2_selesai", true).apply()
                        AktivitasHelper.tambahMisiSelesai(ctx, "Misi Kuis Level $level", showNotification = true, recordActivity = false)
                    }
                    
                    if (skor >= 75 && !wasMisi3Done) {
                        ProgressSyncHelper.saveProgressToFirebase(userId, "MISI_$level", "misi3_selesai", true)
                        misiPref.edit().putBoolean("misi3_selesai", true).apply()
                        AktivitasHelper.tambahMisiSelesai(ctx, "Misi Skor Level $level", showNotification = true, recordActivity = false)
                    }
                }

                // Cek dan Buka Tips per Level HANYA JIKA 3 Kuis di level tersebut bernilai 100
                checkAndUnlockLevelTips(ctx, level)
            }
        }
        checkAutoCompletedChallenges(ctx, level)
    }

    fun checkAndUnlockLevelTips(context: Context, level: Int): Boolean {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
        val kuisPref = context.getSharedPreferences("KUIS_${userId}_LEVEL_$level", Context.MODE_PRIVATE)
        val globalPref = context.getSharedPreferences("KUIS_$userId", Context.MODE_PRIVATE)

        // Hitung berapa banyak kuis unik di level ini yang memiliki skor >= 100
        val uniqueQuizzesWith100 = mutableSetOf<String>()
        for ((key, value) in kuisPref.all) {
            if (key.startsWith("kuis_") && key.endsWith("_skor")) {
                if (value is Int && value >= 100) {
                    val quizId = key.removePrefix("kuis_").removeSuffix("_skor")
                    uniqueQuizzesWith100.add(quizId)
                }
            }
        }

        // Minimal 3 kuis dengan skor 100 di level yang sama untuk membuka tips
        val isLevelCompleteWith100 = uniqueQuizzesWith100.size >= 3
        val tipKey = "tips_materi$level"

        if (isLevelCompleteWith100) {
            kuisPref.edit().putBoolean(tipKey, true).putBoolean("tips_level_$level", true).apply()
            globalPref.edit().putBoolean(tipKey, true).putBoolean("tips_level_$level", true).apply()

            if (userId != "guest") {
                ProgressSyncHelper.saveProgressToFirebase(userId, "TIPS", tipKey, true)
                ProgressSyncHelper.saveProgressToFirebase(userId, "TIPS", "tips_level_$level", true)
            }
        }

        return isLevelCompleteWith100
    }

    fun isLevelTipsUnlocked(context: Context, level: Int): Boolean {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
        val globalPref = context.getSharedPreferences("KUIS_$userId", Context.MODE_PRIVATE)
        return globalPref.getBoolean("tips_level_$level", false) || checkAndUnlockLevelTips(context, level)
    }

    private fun checkAutoCompletedChallenges(context: Context, level: Int) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseDatabase.getInstance().reference
        val tantanganPref = context.getSharedPreferences("TANTANGAN_STATUS_$userId", Context.MODE_PRIVATE)

        db.child("tantangan").get().addOnSuccessListener { snapshot ->
            for (child in snapshot.children) {
                try {
                    val map = child.value as? Map<*, *> ?: continue
                    val tId = child.key ?: ""
                    val tLevel = (map["level"] as? Long)?.toInt() ?: 1
                    if (tLevel != level || isTantanganSelesai(context, tId)) continue

                    val tType = map["type"]?.toString() ?: "SINGLE"
                    val tJudul = map["judul"]?.toString() ?: ""
                    val tMateriId = map["materiId"]?.toString() ?: ""
                    val tQuizId = map["quizId"]?.toString() ?: ""
                    val tBadgeId = map["badgeId"]?.toString() ?: ""

                    if (tType == "SINGLE") {
                        val hasMateri = tMateriId.isNotEmpty()
                        val hasQuiz = tQuizId.isNotEmpty()

                        // Jangan auto-complete jika materi DAN kuis dua-duanya tidak ada
                        if (!hasMateri && !hasQuiz) continue

                        val matDone = hasMateri && tantanganPref.getBoolean("materi_${tMateriId}_selesai", false)
                        val quizDone = hasQuiz && tantanganPref.getBoolean("quiz_${tQuizId}_selesai", false)

                        // Jika tantangan selesai (Materi & Kuis beres)
                        if ((hasMateri || hasQuiz) && (!hasMateri || matDone) && (!hasQuiz || quizDone)) {
                            setTantanganSelesai(context, tId, tMateriId, tQuizId, 100, tJudul)
                            // OTOMATIS BERIKAN LENCANA JIKA ADA
                            if (tBadgeId.isNotEmpty()) {
                                BadgeHelper.tambahBadge(context, tBadgeId, true)
                            }
                        }
                    }
                } catch (e: Exception) { e.printStackTrace() }
            }
        }
    }

    fun setTantanganSelesai(
        context: Context?,
        challengeId: String,
        materiId: String,
        quizId: String,
        skor: Int,
        judulTantangan: String = ""
    ) {
        val ctx = context ?: return
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val prefs = ctx.getSharedPreferences("TANTANGAN_STATUS_$userId", Context.MODE_PRIVATE)
        val key = "challenge_${challengeId}_selesai"

        if (prefs.getBoolean(key, false)) return
        prefs.edit().putBoolean(key, true).apply()

        val label = if (judulTantangan.isNotEmpty()) {
            "Menyelesaikan Tantangan: $judulTantangan"
        } else {
            "Menyelesaikan Tantangan"
        }
        AktivitasManager.tambahAktivitas(ctx, label, "TANTANGAN", 0)

        val db = FirebaseDatabase.getInstance().reference.child("users").child(userId)
        db.child("tantangan_selesai").child(challengeId).setValue(true)
        ProgressSyncHelper.saveProgressToFirebase(userId, "CHALLENGE", key, true)
    }
}
