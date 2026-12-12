package com.faiz.bumiloka.data

import com.faiz.bumiloka.model.Badge
import com.faiz.bumiloka.model.BonusChallengeModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object BonusChallengeDataSeeder {

    data class BonusSeedItem(
        val judul: String,
        val deskripsi: String,
        val badgeNama: String,
        val kriteriaBadge: String,
        val targetDays: Int,
        val type: String = "COMMITMENT",
        val materiKeyword: String = ""
    )

    val SEED_BONUS = listOf(
        BonusSeedItem(
            judul = "Pilah Sampah 3 Hari Berturut-turut",
            deskripsi = "Pisahkan sampah organik (sisa makanan, daun) dan anorganik (plastik, kertas, kaleng) di rumah atau kos ke dalam dua wadah berbeda setiap hari selama 3 hari.",
            badgeNama = "Jagoan Pilah",
            kriteriaBadge = "Pilah sampah organik & anorganik selama 3 hari berturut-turut.",
            targetDays = 3,
            type = "COMMITMENT",
            materiKeyword = "sampah"
        ),
        BonusSeedItem(
            judul = "Hemat Listrik dan Air Harian",
            deskripsi = "Cabut charger setelah selesai dipakai, matikan lampu dan perangkat elektronik di ruangan kosong, serta gunakan air bersih secukupnya selama 5 hari berturut-turut.",
            badgeNama = "Hemat Energi",
            kriteriaBadge = "Hemat listrik dan air harian selama 5 hari berturut-turut.",
            targetDays = 5,
            type = "COMMITMENT",
            materiKeyword = "hemat"
        ),
        BonusSeedItem(
            judul = "Tuntaskan Modul Edukasi",
            deskripsi = "Baca satu modul edukasi lingkungan di BumiLoka sampai tuntas, pahami poin pentingnya, lalu selesaikan kuisnya untuk menguji pemahamanmu.",
            badgeNama = "Cendekia Hijau",
            kriteriaBadge = "Baca dan selesaikan modul edukasi lingkungan di BumiLoka.",
            targetDays = 1,
            type = "COMMITMENT",
            materiKeyword = "peduli"
        ),
        BonusSeedItem(
            judul = "7 Hari Aksi Peduli Bumi",
            deskripsi = "Terapkan minimal satu kebiasaan ramah lingkungan setiap hari selama satu minggu penuh—misalnya berjalan kaki untuk jarak dekat, merawat tanaman, atau membersihkan sampah di lingkungan sekitar.",
            badgeNama = "Aksi Nyata",
            kriteriaBadge = "Lakukan kebiasaan ramah lingkungan setiap hari selama 7 hari.",
            targetDays = 7,
            type = "COMMITMENT",
            materiKeyword = "peduli"
        ),
        BonusSeedItem(
            judul = "3 Hari Tanpa Plastik Sekali Pakai",
            deskripsi = "Bawa tas belanja kain, botol minum (tumbler), atau wadah makan sendiri saat beraktivitas dan hindari penggunaan kantong kresek serta sedotan plastik sekali pakai selama 3 hari berturut-turut.",
            badgeNama = "Bebas Plastik",
            kriteriaBadge = "Hindari sampah plastik sekali pakai selama 3 hari berturut-turut.",
            targetDays = 3,
            type = "COMMITMENT",
            materiKeyword = "daur ulang"
        )
    )

    fun seedAllBonusChallenges(onComplete: (Boolean, String) -> Unit) {
        val db = FirebaseDatabase.getInstance().reference

        // 1. Dapatkan / Buat Lencana terlebih dahulu
        db.child("badges").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(badgeSnapshot: DataSnapshot) {
                val badgeMap = mutableMapOf<String, String>() // Nama (lowercase) -> ID

                for (child in badgeSnapshot.children) {
                    val nama = child.child("nama").value?.toString()?.trim()?.lowercase() ?: ""
                    if (nama.isNotEmpty()) {
                        badgeMap[nama] = child.key ?: ""
                    }
                }

                // Pastikan Lencana "Langkah Awal" selalu ada di /badges dengan ID "langkah_awal"
                val cleanLangkahAwal = "langkah awal"
                if (!badgeMap.containsKey(cleanLangkahAwal)) {
                    val langkahAwalRef = db.child("badges").child("langkah_awal")
                    val langkahAwalBadge = Badge(
                        id = "langkah_awal",
                        nama = "Langkah Awal",
                        deskripsi = "Lencana apresiasi untuk langkah pertamamu melengkapi profil di BumiLoka.",
                        imageUrl = "",
                        level = 0,
                        kriteria = "Lengkapi profil pengguna di BumiLoka.",
                        createdAt = System.currentTimeMillis()
                    )
                    langkahAwalRef.setValue(langkahAwalBadge)
                    badgeMap[cleanLangkahAwal] = "langkah_awal"
                }

                // Buat lencana yang belum ada di database /badges
                SEED_BONUS.forEach { seed ->
                    val cleanBadgeNama = seed.badgeNama.trim().lowercase()
                    if (!badgeMap.containsKey(cleanBadgeNama)) {
                        val newRef = db.child("badges").push()
                        val newId = newRef.key ?: ""
                        val newBadge = Badge(
                            id = newId,
                            nama = seed.badgeNama,
                            deskripsi = "Lencana ${seed.badgeNama} dari tantangan bonus BumiLoka.",
                            imageUrl = "",
                            level = 1,
                            kriteria = seed.kriteriaBadge,
                            createdAt = System.currentTimeMillis()
                        )
                        newRef.setValue(newBadge)
                        badgeMap[cleanBadgeNama] = newId
                    }
                }

                // 2. Dapatkan Materi / Edukasi untuk dihubungkan
                db.child("edukasi").addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(edukasiSnapshot: DataSnapshot) {
                        val edukasiList = mutableListOf<Pair<String, String>>() // ID, Title Lower
                        for (child in edukasiSnapshot.children) {
                            val title = child.child("title").value?.toString()?.trim()?.lowercase() ?: ""
                            val key = child.key ?: ""
                            edukasiList.add(Pair(key, title))
                        }

                        // 3. Masukkan / Update Tantangan Bonus
                        db.child("bonus_tantangan").addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(bonusSnapshot: DataSnapshot) {
                                val existingBonusMap = mutableMapOf<String, String>() // Judul lower -> ID
                                for (child in bonusSnapshot.children) {
                                    val judul = child.child("judul").value?.toString()?.trim()?.lowercase() ?: ""
                                    if (judul.isNotEmpty()) {
                                        existingBonusMap[judul] = child.key ?: ""
                                    }
                                }

                                var successCount = 0
                                val total = SEED_BONUS.size

                                SEED_BONUS.forEachIndexed { index, seedItem ->
                                    val cleanJudul = seedItem.judul.trim().lowercase()
                                    val existingId = existingBonusMap[cleanJudul]
                                    val bonusRef = if (!existingId.isNullOrEmpty()) {
                                        db.child("bonus_tantangan").child(existingId)
                                    } else {
                                        db.child("bonus_tantangan").push()
                                    }
                                    val bonusId = bonusRef.key ?: "bonus_${index + 1}"

                                    val badgeId = badgeMap[seedItem.badgeNama.trim().lowercase()] ?: ""

                                    val matchedMateriId = edukasiList.firstOrNull {
                                        seedItem.materiKeyword.isNotEmpty() && it.second.contains(seedItem.materiKeyword)
                                    }?.first ?: (edukasiList.firstOrNull()?.first ?: "")

                                    val item = BonusChallengeModel(
                                        id = bonusId,
                                        judul = seedItem.judul,
                                        deskripsi = seedItem.deskripsi,
                                        badgeId = badgeId,
                                        materiId = matchedMateriId,
                                        type = seedItem.type,
                                        targetDays = seedItem.targetDays,
                                        quizId = "",
                                        aktif = true,
                                        createdAt = System.currentTimeMillis()
                                    )

                                    bonusRef.setValue(item).addOnCompleteListener { task ->
                                        if (task.isSuccessful) successCount++
                                        if (index == total - 1) {
                                            onComplete(true, "Berhasil mengunggah $total Tantangan Bonus ke sistem!")
                                        }
                                    }
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {
                                onComplete(false, "Gagal mengunggah tantangan bonus: ${error.message}")
                            }
                        })
                    }

                    override fun onCancelled(error: DatabaseError) {
                        onComplete(false, "Gagal membaca data edukasi: ${error.message}")
                    }
                })
            }

            override fun onCancelled(error: DatabaseError) {
                onComplete(false, "Gagal membaca data lencana: ${error.message}")
            }
        })
    }
}
