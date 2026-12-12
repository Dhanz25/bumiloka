package com.faiz.bumiloka

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object AktivitasManager {

    private const val PREF_BASE_NAME = "AKTIVITAS_PREF_"
    private const val KEY = "DATA_AKTIVITAS"
    private const val MAX_ITEMS = 200

    private val gson = Gson()

    private fun getUserId(): String {
        return FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
    }

    fun tambahAktivitas(context: Context, title: String, type: String, points: Int) {
        if (title.isEmpty()) return
        val appCtx = context.applicationContext
        val userId = getUserId()
        val list = getAktivitas(appCtx).toMutableList()

        val now = System.currentTimeMillis()

        // Deduplikasi: Jangan tambahkan jika aktivitas dengan judul serupa sudah ada dalam 5 menit (300.000 ms)
        val isDuplicate = list.any { item ->
            item.title.equals(title, ignoreCase = true) && Math.abs(now - item.timestamp) < 300_000L
        }

        if (isDuplicate) return

        val aktivitas = AktivitasModel(
            title = title,
            type = type.uppercase(),
            points = points,
            timestamp = now
        )

        list.add(0, aktivitas)
        if (list.size > MAX_ITEMS) {
            list.subList(MAX_ITEMS, list.size).clear()
        }
        simpanAktivitas(appCtx, list, userId)

        if (userId != "guest") {
            val itemKey = "${aktivitas.timestamp}_${(aktivitas.title.hashCode() and 0x7FFFFFFF)}"
            FirebaseDatabase.getInstance().reference
                .child("users")
                .child(userId)
                .child("riwayat_aktivitas")
                .child(itemKey)
                .setValue(aktivitas)
                .addOnFailureListener { e ->
                    Log.e("AktivitasManager", "Gagal sync aktivitas ke Firebase: ${e.message}")
                }
        }
    }

    fun getAktivitas(context: Context): List<AktivitasModel> {
        val appCtx = context.applicationContext
        val userId = getUserId()
        val pref = appCtx.getSharedPreferences(PREF_BASE_NAME + userId, Context.MODE_PRIVATE)
        val json = pref.getString(KEY, null)

        if (json == null) return emptyList()

        return try {
            val type = object : TypeToken<List<AktivitasModel>>() {}.type
            val parsed: List<AktivitasModel>? = gson.fromJson(json, type)
            val rawList = (parsed ?: emptyList()).sortedByDescending { it.timestamp }

            // Deduplikasi saat dibaca agar riwayat yang terlanjur duplikat di HP terbersihkan
            val deduplicated = mutableListOf<AktivitasModel>()
            for (item in rawList) {
                val isDup = deduplicated.any { existing ->
                    existing.title.equals(item.title, ignoreCase = true) &&
                            Math.abs(existing.timestamp - item.timestamp) < 300_000L
                }
                if (!isDup) {
                    deduplicated.add(item)
                }
            }
            deduplicated
        } catch (e: Exception) {
            Log.e("AktivitasManager", "Gagal parse riwayat aktivitas: ${e.message}")
            emptyList()
        }
    }

    fun syncFromFirebase(context: Context, onComplete: () -> Unit = {}) {
        val appCtx = context.applicationContext
        val userId = getUserId()
        if (userId == "guest") {
            onComplete()
            return
        }

        FirebaseDatabase.getInstance().reference
            .child("users")
            .child(userId)
            .child("riwayat_aktivitas")
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val localList = getAktivitas(appCtx)
                    val mergedMap = linkedMapOf<String, AktivitasModel>()

                    for (item in localList) {
                        mergedMap["${item.timestamp}_${item.title}"] = item
                    }

                    for (child in snapshot.children) {
                        try {
                            val remoteItem = child.getValue(AktivitasModel::class.java)
                            if (remoteItem != null && remoteItem.title.isNotEmpty()) {
                                mergedMap["${remoteItem.timestamp}_${remoteItem.title}"] = remoteItem
                            }
                        } catch (e: Exception) {
                            Log.e("AktivitasManager", "Error parse item Firebase: ${e.message}")
                        }
                    }

                    // Filter perulangan judul yang berdekatan (deduplikasi riwayat)
                    val sortedInput = mergedMap.values.sortedByDescending { it.timestamp }
                    val deduplicated = mutableListOf<AktivitasModel>()

                    for (item in sortedInput) {
                        val isDup = deduplicated.any { existing ->
                            existing.title.equals(item.title, ignoreCase = true) &&
                                    Math.abs(existing.timestamp - item.timestamp) < 300_000L
                        }
                        if (!isDup) {
                            deduplicated.add(item)
                        }
                    }

                    val sorted = deduplicated.take(MAX_ITEMS)
                    simpanAktivitas(appCtx, sorted, userId)
                }
                onComplete()
            }
            .addOnFailureListener {
                onComplete()
            }
    }

    fun clearAktivitas(context: Context) {
        val appCtx = context.applicationContext
        val userId = getUserId()
        appCtx.getSharedPreferences(PREF_BASE_NAME + userId, Context.MODE_PRIVATE)
            .edit().clear().apply()
        if (userId != "guest") {
            FirebaseDatabase.getInstance().reference
                .child("users")
                .child(userId)
                .child("riwayat_aktivitas")
                .removeValue()
        }
    }

    private fun simpanAktivitas(context: Context, list: List<AktivitasModel>, userId: String) {
        val pref = context.getSharedPreferences(PREF_BASE_NAME + userId, Context.MODE_PRIVATE)
        pref.edit().putString(KEY, gson.toJson(list)).apply()
    }
}
