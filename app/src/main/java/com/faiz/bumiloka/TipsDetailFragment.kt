package com.faiz.bumiloka

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class TipsDetailFragment : Fragment(R.layout.fragment_tips_detail) {

    companion object {
        fun newInstance(judulKuis: String = "", cleanId: String = ""): TipsDetailFragment {
            return TipsDetailFragment().apply {
                arguments = Bundle().apply {
                    putString("KUIS_JUDUL", judulKuis)
                    putString("CLEAN_ID", cleanId)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val tvTipsTitle = view.findViewById<TextView>(R.id.tvTipsTitle)
        val ivTipsImage = view.findViewById<ImageView>(R.id.ivTipsImage)
        val tvSection1Title = view.findViewById<TextView>(R.id.tvSection1Title)
        val tvSection1Desc = view.findViewById<TextView>(R.id.tvSection1Desc)
        val tvSection2Desc = view.findViewById<TextView>(R.id.tvSection2Desc)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val kuisJudul = arguments?.getString("KUIS_JUDUL") ?: ""
        val cleanId = arguments?.getString("CLEAN_ID") ?: ""
        val titleLower = kuisJudul.lowercase()

        when {
            titleLower.contains("kebersihan") -> {
                tvTipsTitle.text = "Tips: Kebersihan Lingkungan"
                ivTipsImage.setImageResource(R.drawable.img_lingkungan)
                tvSection1Title.text = "Pentingnya Kebersihan Lingkungan"
                tvSection1Desc.text = "Kebersihan lingkungan adalah kegiatan menjaga tempat tinggal, selokan, dan fasilitas umum agar tetap bersih, bebas dari kuman, serta mencegah terjadinya banjir dan sarang penyakit."
                tvSection2Desc.text = "• Rutin membersihkan selokan di sekitar permukiman\n• Tidak membuang sisa sampah ke saluran air\n• Mengikuti kegiatan kerja bakti permukiman\n• Menyimpan sampah sementara saat di jalan sampai ada tempat sampah\n• Menjaga kebersihan area sanitasi rumah"
            }
            titleLower.contains("hijau") || titleLower.contains("kebiasaan") -> {
                tvTipsTitle.text = "Tips: Kebiasaan Hijau"
                ivTipsImage.setImageResource(R.drawable.img_lingkungan)
                tvSection1Title.text = "Aksi Sederhana Dampak Besar"
                tvSection1Desc.text = "Kebiasaan hijau merujuk pada pola hidup ramah lingkungan sehari-hari yang jika dilakukan secara konsisten oleh banyak orang akan memberikan dampak positif luar biasa bagi kelestarian bumi."
                tvSection2Desc.text = "• Mengambil makanan secukupnya dan selalu menghabiskannya\n• Membawa botol minum (tumbler) dan alat makan sendiri\n• Mematikan alat elektronik yang sedang tidak dipakai\n• Menanam tanaman atau pohon kecil di halaman rumah\n• Mengutamakan jalan kaki atau bersepeda untuk jarak dekat"
            }
            titleLower.contains("pilah") || titleLower.contains("kompos") -> {
                tvTipsTitle.text = "Tips: Pilah Sampah & Kompos"
                ivTipsImage.setImageResource(R.drawable.img_sampah)
                tvSection1Title.text = "Memilah & Mengolah Sampah Dapur"
                tvSection1Desc.text = "Memilah sampah berdasarkan jenisnya (organik, anorganik, B3) membantu mempermudah daur ulang dan memanfaatkan sisa makanan organik menjadi pupuk kompos yang subur."
                tvSection2Desc.text = "• Memisahkan sisa sayur dan buah untuk bahan kompos\n• Memisahkan baterai bekas dan obat kedaluwarsa (sampah B3)\n• Menggunakan wadah komposter yang berventilasi\n• Mencampur daun kering untuk menyeimbangkan kelembapan kompos\n• Menjaga wadah kompos agar tidak dihinggapi lalat"
            }
            titleLower.contains("daur ulang") -> {
                tvTipsTitle.text = "Tips: Daur Ulang Kreatif"
                ivTipsImage.setImageResource(R.drawable.img_sampah)
                tvSection1Title.text = "Prinsip & Manfaat Daur Ulang"
                tvSection1Desc.text = "Daur ulang adalah proses mengolah kembali barang-barang bekas atau sampah anorganik seperti plastik, kertas, dan kaleng menjadi barang baru yang bernilai guna dan estetika."
                tvSection2Desc.text = "• Membersihkan dan mengeringkan botol plastik sebelum didaur ulang\n• Menyetor sampah anorganik ke Bank Sampah terdekat\n• Mengubah kardus dan koran bekas menjadi tempat pensil atau kerajinan\n• Menggunakan kembali botol/toples kaca untuk tempat bumbu dapur\n• Membeli produk kemasan yang memiliki simbol dapat didaur ulang"
            }
            titleLower.contains("sampah") || titleLower.contains("limbah") || cleanId == "2" -> {
                tvTipsTitle.text = "Tips: Pengelolaan Sampah"
                ivTipsImage.setImageResource(R.drawable.img_sampah)
                tvSection1Title.text = "Apa itu Pengelolaan Sampah"
                tvSection1Desc.text = "Pengelolaan sampah adalah kegiatan pengurangan dan penanganan sampah secara sistematis mulai dari pemilahan, pengumpulkan, pengangkutan, pengolahan, hingga pemrosesan akhir."
                tvSection2Desc.text = "• Memilah sampah organik dan anorganik di rumah\n• Membawa tas belanja kain ramah lingkungan\n• Mengurangi sedotan dan botol plastik sekali pakai\n• Mendaur ulang barang bekas menjadi kerajinan berguna\n• Mengolah sisa makanan menjadi komposter organik"
            }
            titleLower.contains("air") || cleanId == "3" -> {
                tvTipsTitle.text = "Tips: Menghemat Air"
                ivTipsImage.setImageResource(R.drawable.hematair)
                tvSection1Title.text = "Pentingnya Menghemat Air"
                tvSection1Desc.text = "Air bersih adalah sumber kehidupan yang terbatas. Menghemat penggunaan air sehari-hari menjaga pasokan air bersih alami dan keberlanjutan ekosistem."
                tvSection2Desc.text = "• Mematikan keran air saat menggosok gigi atau bersabun\n• Menggunakan gayung/shower secukupnya saat mandi\n• Segera membenahi keran atau saluran air yang bocor\n• Menampung air hujan untuk menyiram tanaman rumah\n• Mencuci kendaraan menggunakan ember dan lap"
            }
            titleLower.contains("peduli") || cleanId == "1" -> {
                tvTipsTitle.text = "Tips: Peduli Lingkungan"
                ivTipsImage.setImageResource(R.drawable.gambar_peduli_lingkungan)
                tvSection1Title.text = "Apa itu Peduli Lingkungan"
                tvSection1Desc.text = "Peduli lingkungan adalah sikap dan tindakan yang selalu berupaya mencegah kerusakan pada lingkungan alam di sekitarnya, serta mengembangkan upaya-upaya untuk memperbaikinya."
                tvSection2Desc.text = "• Membuang sampah sesuai jenisnya\n• Menghemat penggunaan air bersih\n• Mematikan listrik saat tidak dipakai\n• Mengurangi plastik sekali pakai\n• Menggunakan tas belanja ramah lingkungan"
            }
            else -> {
                val displayTitle = if (kuisJudul.isNotEmpty()) kuisJudul else "Tips Lingkungan"
                tvTipsTitle.text = "Tips: $displayTitle"
                ivTipsImage.setImageResource(R.drawable.gambar_peduli_lingkungan)
                tvSection1Title.text = "Menjaga Kelestarian Alam"
                tvSection1Desc.text = "Setiap langkah kecil yang kita lakukan untuk lingkungan sangat berarti bagi bumi kita. Mulailah dari kebiasaan sehari-hari di rumah dan lingkungan sekitar."
                tvSection2Desc.text = "• Membuang sampah pada tempatnya\n• Menghemat penggunaan energi dan air\n• Mengurangi penggunaan barang sekali pakai\n• Menjaga tanaman dan kebersihan lingkungan sekitar"
            }
        }
    }
}
