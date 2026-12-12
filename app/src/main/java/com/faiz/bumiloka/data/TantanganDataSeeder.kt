package com.faiz.bumiloka.data

import com.faiz.bumiloka.model.Tantangan
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object TantanganDataSeeder {

    data class TantanganSeedItem(
        val judul: String,
        val deskripsi: String,
        val level: Int,
        val type: String,
        val materiTitle: String,
        val quizTitle: String,
        val targetCount: Int = 1
    )

    val SEED_TANTANGAN = listOf(
        // Tantangan 1 (Level 1)
        TantanganSeedItem(
            judul = "Misi Sadar Alam",
            deskripsi = "Pelajari dasar kepedulian lingkungan dan selesaikan kuisnya untuk langkah pertamamu.",
            level = 1,
            type = "SINGLE",
            materiTitle = "Peduli Lingkungan",
            quizTitle = "Kuis Peduli Lingkungan"
        ),
        // Tantangan 2 (Level 1)
        TantanganSeedItem(
            judul = "Aksi Lingkungan Bersih",
            deskripsi = "Pahami pentingnya kebersihan rumah serta selokan, lalu uji pemahamanmu di kuis.",
            level = 1,
            type = "SINGLE",
            materiTitle = "Kebersihan Lingkungan Sekitar",
            quizTitle = "Kuis Kebersihan Lingkungan"
        ),
        // Tantangan 3 (Level 1)
        TantanganSeedItem(
            judul = "Mulai Kebiasaan Hijau",
            deskripsi = "Temukan kekuatan kebiasaan kecil harian dan tuntaskan kuisnya untuk naik ke level berikutnya.",
            level = 1,
            type = "SINGLE",
            materiTitle = "Kebiasaan Kecil Berdampak Besar",
            quizTitle = "Kuis Kebiasaan Hijau"
        ),
        // Tantangan 4 (Level 2)
        TantanganSeedItem(
            judul = "Kenali Jenis Sampah",
            deskripsi = "Pelajari jenis-jenis sampah dan prinsip 3R, lalu selesaikan kuis sebagai bekal pengelolaan sampah.",
            level = 2,
            type = "SINGLE",
            materiTitle = "Sampah",
            quizTitle = "Kuis Tentang Sampah"
        ),
        // Tantangan 5 (Level 2)
        TantanganSeedItem(
            judul = "Pilah & Olah Kompos",
            deskripsi = "Kuasai cara memilah sampah rumah tangga serta membuat kompos, lalu kerjakan kuisnya.",
            level = 2,
            type = "SINGLE",
            materiTitle = "Pilah Sampah & Kompos",
            quizTitle = "Kuis Pilah Sampah & Kompos"
        ),
        // Tantangan 6 (Level 2)
        TantanganSeedItem(
            judul = "Tantangan Daur Ulang",
            deskripsi = "Pelajari cara mengolah barang bekas bernilai guna dan selesaikan kuis daur ulangnya.",
            level = 2,
            type = "SINGLE",
            materiTitle = "Daur Ulang",
            quizTitle = "Kuis Daur Ulang"
        ),
        // Tantangan 7 (Level 3)
        TantanganSeedItem(
            judul = "Misi Hemat Air",
            deskripsi = "Pelajari cara bijak memakai air di rumah dan buktikan pemahamanmu lewat kuis.",
            level = 3,
            type = "SINGLE",
            materiTitle = "Hemat Air",
            quizTitle = "Kuis Hemat Air"
        ),
        // Tantangan 8 (Level 3)
        TantanganSeedItem(
            judul = "Penjaga Sumber Air",
            deskripsi = "Pahami pentingnya menjaga cadangan air bersih serta tuntaskan kuis konservasi air.",
            level = 3,
            type = "SINGLE",
            materiTitle = "Konservasi Air",
            quizTitle = "Kuis Konservasi Air"
        ),
        // Tantangan 9 (Level 3)
        TantanganSeedItem(
            judul = "Aksi Resapan Hujan",
            deskripsi = "Kenali manfaat lubang biopori dan panen air hujan, lalu selesaikan kuisnya.",
            level = 3,
            type = "SINGLE",
            materiTitle = "Biopori & Panen Air Hujan",
            quizTitle = "Kuis Biopori & Panen Air Hujan"
        ),
        // Tantangan 10 (Level 4)
        TantanganSeedItem(
            judul = "Jejak Listrik Harian",
            deskripsi = "Ketahui asal listrik rumah tangga dan dampak energi fosil, lalu kerjakan kuisnya.",
            level = 4,
            type = "SINGLE",
            materiTitle = "Sumber Energi & Listrik",
            quizTitle = "Kuis Sumber Energi & Listrik"
        ),
        // Tantangan 11 (Level 4)
        TantanganSeedItem(
            judul = "Misi Hemat Listrik",
            deskripsi = "Pelajari trik mudah menekan pemborosan listrik di rumah dan uji pemahamanmu di kuis.",
            level = 4,
            type = "SINGLE",
            materiTitle = "Hemat Listrik di Rumah",
            quizTitle = "Kuis Hemat Listrik di Rumah"
        ),
        // Tantangan 12 (Level 4)
        TantanganSeedItem(
            judul = "Kenali Energi Bersih",
            deskripsi = "Jelajahi potensi energi surya, angin, dan air, lalu tuntaskan kuis energi terbarukan.",
            level = 4,
            type = "SINGLE",
            materiTitle = "Energi Terbarukan",
            quizTitle = "Kuis Energi Terbarukan"
        ),
        // Tantangan 13 (Level 5)
        TantanganSeedItem(
            judul = "Tolak Plastik Harian",
            deskripsi = "Pahami bahaya sampah plastik sekali pakai dan selesaikan kuis prinsip Refuse.",
            level = 5,
            type = "SINGLE",
            materiTitle = "Bahaya Plastik Sekali Pakai",
            quizTitle = "Kuis Bahaya Plastik Sekali Pakai"
        ),
        // Tantangan 14 (Level 5)
        TantanganSeedItem(
            judul = "Waspada Mikroplastik",
            deskripsi = "Pelajari bagaimana plastik berubah menjadi mikroplastik dan cara mencegahnya lewat kuis.",
            level = 5,
            type = "SINGLE",
            materiTitle = "Ancaman Mikroplastik",
            quizTitle = "Kuis Ancaman Mikroplastik"
        ),
        // Tantangan 15 (Level 5)
        TantanganSeedItem(
            judul = "Beralih ke Pakai Ulang",
            deskripsi = "Kenali perlengkapan hijau pengganti plastik harian dan tuntaskan kuisnya.",
            level = 5,
            type = "SINGLE",
            materiTitle = "Pengganti Plastik Harian",
            quizTitle = "Kuis Pengganti Plastik Harian"
        ),
        // Tantangan 16 (Level 6)
        TantanganSeedItem(
            judul = "Misi Besar Penghijauan",
            deskripsi = "Tuntaskan seluruh materi dan kuis penghijauan mulai dari manfaat pohon, berkebun di lahan sempit, hingga merawat ruang hijau.",
            level = 6,
            type = "MULTIPLE",
            materiTitle = "Penghijauan",
            quizTitle = "Kuis Penghijauan"
        ),
        // Tantangan 17 (Level 7)
        TantanganSeedItem(
            judul = "Misi Besar Udara Bersih",
            deskripsi = "Kuasai seluruh rangkaian materi dan kuis tentang polusi udara, dampaknya bagi kesehatan, hingga transportasi rendah emisi.",
            level = 7,
            type = "MULTIPLE",
            materiTitle = "Mengenal Polusi Udara",
            quizTitle = "Kuis Mengenal Polusi Udara"
        ),
        // Tantangan 18 (Level 8)
        TantanganSeedItem(
            judul = "Misi Besar Jaga Ekosistem",
            deskripsi = "Selesaikan seluruh materi dan kuis mengenai keseimbangan ekosistem, keanekaragaman hayati, serta pelestarian sungai dan laut.",
            level = 8,
            type = "MULTIPLE",
            materiTitle = "Ekosistem",
            quizTitle = "Kuis Ekosistem"
        ),
        // Tantangan 19 (Level 9)
        TantanganSeedItem(
            judul = "Misi Besar Aksi Iklim",
            deskripsi = "Tuntaskan seluruh materi dan kuis seputar perubahan iklim, jejak karbon, serta langkah mitigasi dan adaptasi iklim.",
            level = 9,
            type = "MULTIPLE",
            materiTitle = "Perubahan Iklim",
            quizTitle = "Kuis Perubahan Iklim"
        ),
        // Tantangan 20 (Level 10)
        TantanganSeedItem(
            judul = "Misi Puncak Hidup Hijau",
            deskripsi = "Selesaikan tantangan akhir ini dengan menuntaskan seluruh materi dan kuis gaya hidup berkelanjutan untuk menjadi agen perubahan.",
            level = 10,
            type = "MULTIPLE",
            materiTitle = "Gaya Hidup Ramah Lingkungan",
            quizTitle = "Kuis Gaya Hidup Hijau"
        )
    )

    fun seedAllTantangan(onComplete: (Boolean, String) -> Unit) {
        val db = FirebaseDatabase.getInstance().reference

        db.child("edukasi").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(edukasiSnapshot: DataSnapshot) {
                val edukasiMap = mutableMapOf<String, String>()
                for (child in edukasiSnapshot.children) {
                    val title = child.child("title").value?.toString()?.trim()?.lowercase() ?: ""
                    if (title.isNotEmpty()) {
                        edukasiMap[title] = child.key ?: ""
                    }
                }

                db.child("kuis").addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(kuisSnapshot: DataSnapshot) {
                        val kuisMap = mutableMapOf<String, String>()
                        for (child in kuisSnapshot.children) {
                            val judul = child.child("judul").value?.toString()?.trim()?.lowercase() ?: ""
                            if (judul.isNotEmpty()) {
                                kuisMap[judul] = child.key ?: ""
                            }
                        }

                        db.child("tantangan").addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(tantanganSnapshot: DataSnapshot) {
                                val existingMap = mutableMapOf<String, String>()
                                for (child in tantanganSnapshot.children) {
                                    val judul = child.child("judul").value?.toString()?.trim()?.lowercase() ?: ""
                                    if (judul.isNotEmpty()) {
                                        existingMap[judul] = child.key ?: ""
                                    }
                                }

                                var successCount = 0
                                val total = SEED_TANTANGAN.size

                                SEED_TANTANGAN.forEachIndexed { index, seedItem ->
                                    val cleanJudul = seedItem.judul.trim().lowercase()
                                    val existingId = existingMap[cleanJudul]
                                    val tId = if (!existingId.isNullOrEmpty()) existingId else db.child("tantangan").push().key ?: "tantangan_${seedItem.level}_${index + 1}"

                                    val cleanMatTitle = seedItem.materiTitle.trim().lowercase()
                                    val cleanQuizTitle = seedItem.quizTitle.trim().lowercase()

                                    val materiId = edukasiMap[cleanMatTitle] ?: ""
                                    val quizId = kuisMap[cleanQuizTitle] ?: ""

                                    val tantangan = Tantangan(
                                        id = tId,
                                        judul = seedItem.judul,
                                        deskripsi = seedItem.deskripsi,
                                        imageUrl = "img_lingkungan",
                                        materiId = materiId,
                                        quizId = quizId,
                                        type = seedItem.type,
                                        targetCount = seedItem.targetCount,
                                        badgeId = "",
                                        level = seedItem.level,
                                        aktif = true,
                                        createdAt = System.currentTimeMillis()
                                    )

                                    db.child("tantangan").child(tId).setValue(tantangan).addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            successCount++
                                        }
                                        if (index == total - 1) {
                                            onComplete(true, "Berhasil mengunggah $total tantangan ke sistem!")
                                        }
                                    }
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {
                                onComplete(false, "Gagal membaca tantangan: ${error.message}")
                            }
                        })
                    }

                    override fun onCancelled(error: DatabaseError) {
                        onComplete(false, "Gagal membaca kuis: ${error.message}")
                    }
                })
            }

            override fun onCancelled(error: DatabaseError) {
                onComplete(false, "Gagal membaca edukasi: ${error.message}")
            }
        })
    }
}
