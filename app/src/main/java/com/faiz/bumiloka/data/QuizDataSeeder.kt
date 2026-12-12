package com.faiz.bumiloka.data

import com.faiz.bumiloka.model.Edukasi
import com.faiz.bumiloka.model.Kuis
import com.faiz.bumiloka.model.SoalKuis
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object QuizDataSeeder {

    data class QuizSeedItem(
        val materiTitle: String,
        val level: Int,
        val poinReward: Int,
        val judul: String,
        val deskripsi: String,
        val soalList: List<SoalKuis>
    )

    val SEED_QUIZZES = listOf(
        // LEVEL 1
        QuizSeedItem(
            materiTitle = "Peduli Lingkungan",
            level = 1,
            poinReward = 35,
            judul = "Kuis Peduli Lingkungan",
            deskripsi = "Uji pemahaman dasar mengenai pentingnya kepedulian terhadap lingkungan sekitar.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Mengapa kita harus peduli terhadap kebersihan lingkungan sekitar?", opsiA = "Agar dipuji tetangga", opsiB = "Menjaga kelestarian alam dan kesehatan bersama", opsiC = "Supaya tidak perlu membayar iuran", opsiD = "Agar rumah terlihat mewah", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Tindakan paling sederhana dalam menunjukkan kepedulian lingkungan adalah...", opsiA = "Membakar sampah di halaman", opsiB = "Membuang sampah pada tempatnya", opsiC = "Membiarkan keran air terus mengalir", opsiD = "Menebang pohon sembarangan", jawabanBenar = "B"),
                SoalKuis(id = "soal_3", pertanyaan = "Apa akibat dari kurangnya rasa peduli terhadap lingkungan?", opsiA = "Lingkungan menjadi asri", opsiB = "Terjadi pencemaran dan timbul penyakit", opsiC = "Udara menjadi lebih bersih", opsiD = "Air tanah melimpah", jawabanBenar = "B"),
                SoalKuis(id = "soal_4", pertanyaan = "Siapa yang bertanggung jawab menjaga kelestarian lingkungan tempat tinggal?", opsiA = "Pemerintah saja", opsiB = "Petugas kebersihan saja", opsiC = "Seluruh lapisan masyarakat", opsiD = "Anak sekolah saja", jawabanBenar = "C"),
                SoalKuis(id = "soal_5", pertanyaan = "Manfaat utama memiliki pekarangan rumah yang bersih dan bertepi hijau adalah...", opsiA = "Membuat suhu udara lebih sejuk dan segar", opsiB = "Menambah biaya perawatan", opsiC = "Menyempitkan jalan raya", opsiD = "Menghalangi sinar matahari", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Kebersihan Lingkungan Sekitar",
            level = 1,
            poinReward = 35,
            judul = "Kuis Kebersihan Lingkungan",
            deskripsi = "Uji pemahamanmu tentang pentingnya menjaga kebersihan rumah, selokan, dan ruang publik di sekitar kita.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Apa tujuan utama menjaga kebersihan lingkungan tempat tinggal sehari-hari?", opsiA = "Agar terlihat mewah oleh tamu", opsiB = "Menjaga kesehatan dan mencegah munculnya sumber penyakit", opsiC = "Supaya tidak perlu menanam pohon", opsiD = "Agar sampah bisa dibakar setiap hari", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Hewan pembawa penyakit yang sering berkembang biak di tumpukan sampah dan genangan air kotor adalah...", opsiA = "Kupu-kupu dan lebah", opsiB = "Nyamuk, lalat, dan tikus", opsiC = "Burung merpati dan capung", opsiD = "Ikan kecil dan katak", jawabanBenar = "B"),
                SoalKuis(id = "soal_3", pertanyaan = "Apa dampak paling sering terjadi ketika sampah dibuang ke selokan di sekitar permukiman?", opsiA = "Air selokan menjadi lebih jernih", opsiB = "Tanaman di pinggir jalan tumbuh subur", opsiC = "Saluran tersumbat dan memicu genangan atau banjir saat hujan", opsiD = "Bau tidak sedap langsung hilang", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Jika kamu memegang bungkus camilan di tempat umum namun belum menemukan tempat sampah, tindakan paling tepat adalah...", opsiA = "Menyimpannya sementara di tas atau saku sampai menemukan tempat sampah", opsiB = "Menyelipkannya di balik pot tanaman", opsiC = "Menjatuhkannya diam-diam di pinggir jalan", opsiD = "Membuangnya ke saluran air", jawabanBenar = "A"),
                SoalKuis(id = "soal_5", pertanyaan = "Kegiatan gotong royong membersihkan lingkungan permukiman bersama warga dikenal dengan istilah...", opsiA = "Reboisasi", opsiB = "Daur ulang", opsiC = "Urbanisasi", opsiD = "Kerja bakti", jawabanBenar = "D")
            )
        ),
        QuizSeedItem(
            materiTitle = "Kebiasaan Kecil Berdampak Besar",
            level = 1,
            poinReward = 35,
            judul = "Kuis Kebiasaan Hijau",
            deskripsi = "Uji pemahamanmu tentang bagaimana aksi sederhana sehari-hari menciptakan dampak besar bagi kelestarian bumi.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Mengapa pola pikir \"tidak apa-apa, cuma saya sendiri yang melakukannya\" berbahaya bagi lingkungan?", opsiA = "Karena membuat seseorang cepat lelah", opsiB = "Karena jika jutaan orang berpikir sama, dampak kerusakannya menjadi sangat besar", opsiC = "Karena sampah akan hilang dengan sendirinya", opsiD = "Karena hanya berlaku di kota kecil", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Apa kunci utama agar kebiasaan ramah lingkungan yang sederhana benar-benar berdampak bagi bumi?", opsiA = "Dilakukan hanya saat ada peringatan hari bumi", opsiB = "Harus memakai alat mahal", opsiC = "Dilakukan secara konsisten setiap hari", opsiD = "Menunggu semua orang lain melakukannya dulu", jawabanBenar = "C"),
                SoalKuis(id = "soal_3", pertanyaan = "Contoh kebiasaan kecil di meja makan yang ikut membantu menjaga lingkungan adalah...", opsiA = "Mengambil makanan secukupnya dan menghabiskannya", opsiB = "Selalu memakai piring sekali pakai", opsiC = "Membuang sisa lauk ke selokan", opsiD = "Membeli makanan berlebihan setiap hari", jawabanBenar = "A"),
                SoalKuis(id = "soal_4", pertanyaan = "Cara paling efektif mengajak teman atau keluarga agar ikut peduli lingkungan adalah...", opsiA = "Memarahi mereka setiap kali melakukan kesalahan", opsiB = "Memaksa mereka membeli barang baru", opsiC = "Memberi contoh nyata lewat kebiasaan sehari-hari", opsiD = "Mendiamkan mereka di rumah", jawabanBenar = "C"),
                SoalKuis(id = "soal_5", pertanyaan = "Pernyataan manakah yang paling tepat mengenai aksi menjaga lingkungan?", opsiA = "Hanya bisa dilakukan oleh ilmuwan dan pemerintah", opsiB = "Tidak berguna jika skalanya kecil", opsiC = "Baru perlu dilakukan setelah terjadi bencana", opsiD = "Bisa dimulai siapa saja dari rutinitas sederhana di rumah", jawabanBenar = "D")
            )
        ),

        // LEVEL 2
        QuizSeedItem(
            materiTitle = "Sampah",
            level = 2,
            poinReward = 35,
            judul = "Kuis Tentang Sampah",
            deskripsi = "Uji pemahaman mengenai pengenalan jenis sampah dan pengelolaan dasar.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Apa yang dimaksud dengan sampah organik?", opsiA = "Sampah yang berasal dari sisa makhluk hidup dan dapat membusuk secara alami", opsiB = "Sampah bahan kimia berbahaya", opsiC = "Sampah plastik dan kaleng", opsiD = "Kaca dan besi tua", jawabanBenar = "A"),
                SoalKuis(id = "soal_2", pertanyaan = "Benda manakah yang termasuk kategori sampah anorganik?", opsiA = "Daun kering dan kulit pisang", opsiB = "Botol plastik dan kaleng minuman", opsiC = "Sisa nasi dan potongan sayur", opsiD = "Ranting pohon", jawabanBenar = "B"),
                SoalKuis(id = "soal_3", pertanyaan = "Prinsip Reduce dalam pengelolaan sampah berarti...", opsiA = "Membakar sampah di halaman", opsiB = "Mengurangi penggunaan barang sekali pakai", opsiC = "Menimbun sampah di dalam tanah", opsiD = "Membeli produk dikemas berlebihan", jawabanBenar = "B"),
                SoalKuis(id = "soal_4", pertanyaan = "Baterai bekas dan lampu neon bekas termasuk kategori sampah...", opsiA = "Organik basah", opsiB = "B3 (Bahan Berbahaya dan Beracun)", opsiC = "Anorganik daur ulang", opsiD = "Kompos", jawabanBenar = "B"),
                SoalKuis(id = "soal_5", pertanyaan = "Tempat sampah berwarna hijau pada umumnya disediakan untuk menampung sampah...", opsiA = "Organik", opsiB = "Plastik", opsiC = "Batu bara", opsiD = "Kaca", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Pilah Sampah & Kompos",
            level = 2,
            poinReward = 35,
            judul = "Kuis Pilah Sampah & Kompos",
            deskripsi = "Uji pemahamanmu tentang pemilahan sampah rumah tangga dan pengolahan sisa organik menjadi kompos.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Baterai bekas, lampu neon pecah, dan obat kedaluwarsa termasuk ke dalam kategori sampah...", opsiA = "Organik", opsiB = "Anorganik biasa", opsiC = "B3 (Bahan Berbahaya dan Beracun)", opsiD = "Kompos", jawabanBenar = "C"),
                SoalKuis(id = "soal_2", pertanyaan = "Mengapa sampah anorganik seperti botol dan kardus perlu dipisahkan dari sampah dapur?", opsiA = "Agar tetap bersih dan lebih mudah didaur ulang", opsiB = "Supaya cepat membusuk di tanah", opsiC = "Agar volumenya bertambah besar", opsiD = "Supaya bisa langsung dibakar", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Gas berbahaya yang dihasilkan dari timbunan sampah organik yang membusuk tanpa oksigen di TPA adalah...", opsiA = "Oksigen", opsiB = "Nitrogen murni", opsiC = "Gas metana", opsiD = "Uap air bersih", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Bahan rumah tangga manakah yang paling cocok diolah menjadi pupuk kompos?", opsiA = "Sedotan plastik dan bungkus mi instan", opsiB = "Potongan sayur, kulit buah, dan daun kering", opsiC = "Pecahan kaca dan kaleng cat", opsiD = "Baterai bekas dan kabel rusak", jawabanBenar = "B"),
                SoalKuis(id = "soal_5", pertanyaan = "Mengapa daun kering sering dicampurkan ke dalam wadah kompos bersama sisa dapur yang basah?", opsiA = "Agar wadah kompos menjadi lebih berat", opsiB = "Supaya proses pembusukan berhenti total", opsiC = "Agar menarik lebih banyak lalat", opsiD = "Untuk menyeimbangkan kelembapan sehingga kompos tidak berbau busuk", jawabanBenar = "D")
            )
        ),
        QuizSeedItem(
            materiTitle = "Daur Ulang",
            level = 2,
            poinReward = 35,
            judul = "Kuis Daur Ulang",
            deskripsi = "Uji pemahamanmu tentang teknik dan manfaat daur ulang sampah anorganik.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Apa yang dimaksud dengan daur ulang (recycle)?", opsiA = "Membuang barang ke sungai", opsiB = "Mengolah kembali bahan bekas menjadi barang baru berdaya guna", opsiC = "Membakar barang plastik di pekarangan", opsiD = "Menimbun sampah di dalam rumah", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Contoh produk kreatif hasil daur ulang koran bekas adalah...", opsiA = "Kerajinan vas bunga atau tempat pensil", opsiB = "Pakaian wol", opsiC = "Piring kaca", opsiD = "Kabel listrik", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Manfaat utama dari aktivitas daur ulang sampah kertas dan plastik adalah...", opsiA = "Menghemat bahan baku alami dan mengurangi beban TPA", opsiB = "Membuat sampah makin menumpuk", opsiC = "Menambah pemborosan energi", opsiD = "Merusak kualitas tanah", jawabanBenar = "A"),
                SoalKuis(id = "soal_4", pertanyaan = "Lambang segitiga dengan tiga panah berputar pada produk kemasan menandakan bahwa produk tersebut...", opsiA = "Berbahaya jika disentuh", opsiB = "Dapat didaur ulang", opsiC = "Tidak boleh dibeli", opsiD = "Terbuat dari bahan mentah", jawabanBenar = "B"),
                SoalKuis(id = "soal_5", pertanyaan = "Langkah pertama yang harus dilakukan sebelum mengirimkan botol plastik bekas ke bank sampah adalah...", opsiA = "Menhancurkannya dengan api", opsiB = "Membersihkan sisa isi dan mengeringkannya", opsiC = "Mengisinya dengan pasir basah", opsiD = "Mencampur dengan sampah dapur", jawabanBenar = "B")
            )
        ),

        // LEVEL 3
        QuizSeedItem(
            materiTitle = "Hemat Air",
            level = 3,
            poinReward = 35,
            judul = "Kuis Hemat Air",
            deskripsi = "Uji pemahaman tentang kebiasaan bijak menghemat penggunaan air bersih di rumah.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Mengapa menghemat air bersih sangat penting dilakukan meski air melimpah?", opsiA = "Karena pasokan air bersih alami terbatas dan butuh energi untuk mengolahnya", opsiB = "Agar keran air cepat rusak", opsiC = "Supaya tidak perlu mandi", opsiD = "Karena air laut bisa langsung diminum", jawabanBenar = "A"),
                SoalKuis(id = "soal_2", pertanyaan = "Kebiasaan sederhana saat menggosok gigi yang efektif menghemat air adalah...", opsiA = "Membiarkan keran mengalir terus-menerus", opsiB = "Mematikan keran atau menggunakan gelas saat menggosok gigi", opsiC = "Menggunakan air panas secara berlebihan", opsiD = "Menyiram meja kamar mandi", jawabanBenar = "B"),
                SoalKuis(id = "soal_3", pertanyaan = "Penggunaan air bekas cucian beras yang paling tepat adalah untuk...", opsiA = "Menyiram tanaman di halaman", opsiB = "Mencuci mobil", opsiC = "Memasak sup", opsiD = "Diminum langsung", jawabanBenar = "A"),
                SoalKuis(id = "soal_4", pertanyaan = "Tindakan yang harus dilakukan jika melihat keran air di fasilitas umum menetes bocor adalah...", opsiA = "Mendiamkannya saja", opsiB = "Melaporkan atau menutup keran dengan rapat", opsiC = "Membuka keran makin lebar", opsiD = "Merusak pipa keran", jawabanBenar = "B"),
                SoalKuis(id = "soal_5", pertanyaan = "Perangkat mandi yang umumnya lebih hemat konsumsi air dibanding gayung adalah...", opsiA = "Bathtub kolam rendam", opsiB = "Pancuran (shower) hemat air", opsiC = "Ember besar tanpa penutup", opsiD = "Selang tanpa nozzle", jawabanBenar = "B")
            )
        ),
        QuizSeedItem(
            materiTitle = "Konservasi Air",
            level = 3,
            poinReward = 35,
            judul = "Kuis Konservasi Air",
            deskripsi = "Uji pemahaman tentang perlindungan sumber daya air dan menjaga kualitas air tanah.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Apa yang dimaksud dengan konservasi air?", opsiA = "Upaya memelihara dan melindungi keberadaan serta kualitas air", opsiB = "Mengalirkan air sungai ke laut sebanyak-banyaknya", opsiC = "Mengeringkan sumber mata air", opsiD = "Menggunakan kimia berbahaya pada air", jawabanBenar = "A"),
                SoalKuis(id = "soal_2", pertanyaan = "Salah satu upaya konservasi air di daerah perkotaan adalah...", opsiA = "Menutup seluruh permukaan tanah dengan beton rapat", opsiB = "Membuat daerah resapan air dan area hijau", opsiC = "Menebang pohon di daerah aliran sungai", opsiD = "Membuang oli bekas ke selokan", jawabanBenar = "B"),
                SoalKuis(id = "soal_3", pertanyaan = "Mengapa pohon dan hutan sangat penting bagi keberlanjutan air tanah?", opsiA = "Akar pohon membantu menyerap dan menahan air hujan di dalam tanah", opsiB = "Daun pohon menyedot seluruh air tanah", opsiC = "Pohon mengubah air asin menjadi air tawar di udara", opsiD = "Pohon menghentikan turunnya hujan", jawabanBenar = "A"),
                SoalKuis(id = "soal_4", pertanyaan = "Pencemaran air sungai akibat limbah pabrik dan sampah dapat mengakibatkan...", opsiA = "Meningkatnya populasi ikan", opsiB = "Krisis air bersih dan rusaknya ekosistem perairan", opsiC = "Air sungai makin jernih dan manis", opsiD = "Tanah di tepi sungai bertambah subur", jawabanBenar = "B"),
                SoalKuis(id = "soal_5", pertanyaan = "Sikap paling bijak terhadap sungai di sekitar kita adalah...", opsiA = "Dijadikan tempat pembuangan sampah akhir", opsiB = "Menjaga kebersihan dan tidak membuang limbah ke dalamnya", opsiC = "Menutup aliran sungai dengan tembok", opsiD = "Menumpuk plastik di pinggir sungai", jawabanBenar = "B")
            )
        ),
        QuizSeedItem(
            materiTitle = "Biopori & Panen Air Hujan",
            level = 3,
            poinReward = 35,
            judul = "Kuis Biopori & Panen Air Hujan",
            deskripsi = "Uji pemahamanmu tentang fungsi lubang resapan biopori dan pemanfaatan air hujan di rumah.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Apa fungsi utama dari lubang resapan biopori yang dibuat di halaman rumah?", opsiA = "Menampung limbah deterjen", opsiB = "Mempercepat peresapan air hujan ke dalam tanah dan mengolah sampah organik", opsiC = "Mencegah cacing masuk ke halaman", opsiD = "Mengalirkan air langsung ke jalan raya", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Mengapa permukaan halaman yang seluruhnya ditutup beton dapat memperparah kekeringan saat kemarau?", opsiA = "Karena air hujan tidak bisa meresap untuk mengisi ulang cadangan air tanah", opsiB = "Karena beton menyerap seluruh air sungai", opsiC = "Karena beton membuat hujan tidak pernah turun", opsiD = "Karena air tanah menguap menembus aspal", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Makhluk tanah yang aktivitasnya membantu membentuk rongga-rongga resapan alami di sekitar lubang biopori adalah...", opsiA = "Ikan lele", opsiB = "Nyamuk", opsiC = "Cacing tanah", opsiD = "Katak", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Air hujan yang ditampung dari atap rumah melalui tandon paling cocok langsung dimanfaatkan untuk...", opsiA = "Minum langsung tanpa dimasak atau disaring", opsiB = "Menyiram tanaman, mencuci kendaraan, dan membersihkan halaman", opsiC = "Mengisi aki kendaraan", opsiD = "Dicampur dengan minyak bekas", jawabanBenar = "B"),
                SoalKuis(id = "soal_5", pertanyaan = "Selain membantu mencegah genangan air, manfaat tambahan dari mengisi lubang biopori dengan daun kering dan sisa dapur adalah...", opsiA = "Menghasilkan plastik baru", opsiB = "Membuat tanah menjadi keras seperti semen", opsiC = "Menghentikan pertumbuhan rumput", opsiD = "Menghasilkan kompos alami yang menyuburkan tanah sekitar", jawabanBenar = "D")
            )
        ),

        // LEVEL 4
        QuizSeedItem(
            materiTitle = "Sumber Energi & Listrik",
            level = 4,
            poinReward = 15,
            judul = "Kuis Sumber Energi & Listrik",
            deskripsi = "Uji pemahaman mengenai asal-usul energi listrik dan penggunaan energi secara efisien.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Sebagian besar listrik di Indonesia saat ini masih dihasilkan dari pembangkit berbahan bakar...", opsiA = "Batu bara dan fosil", opsiB = "Angin laut", opsiC = "Panas bumi murni", opsiD = "Sinar matahari", jawabanBenar = "A"),
                SoalKuis(id = "soal_2", pertanyaan = "Dampak utama pembakaran batu bara pada pembangkit listrik terhadap lingkungan adalah...", opsiA = "Menghasilkan emisi karbon tinggi pencetus pemanasan global", opsiB = "Membuat udara makin sejuk", opsiC = "Menyuburkan tanaman hutan", opsiD = "Menambah lapisan ozon", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Perangkat elektronik harian yang mengkonsumsi daya listrik paling besar jika dinyalakan lama adalah...", opsiA = "Lampu LED kecil", opsiB = "AC dan pemanas air listrik", opsiC = "Jam dinding baterai", opsiD = "Radio saku", jawabanBenar = "B"),
                SoalKuis(id = "soal_4", pertanyaan = "Mengapa penting menghemat pemakaian listrik di rumah?", opsiA = "Menurunkan emisi karbon dan mengurangi beban tagihan listrik", opsiB = "Agar alat elektronik cepat rusak", opsiC = "Supaya rumah menjadi gelap gulita", opsiD = "Tidak ada pengaruhnya", jawabanBenar = "A"),
                SoalKuis(id = "soal_5", pertanyaan = "Tindakan efisiensi energi yang tepat saat meninggalkan rumah untuk bepergian adalah...", opsiA = "Mematikan lampu dan mencabut steker perangkat yang tidak dipakai", opsiB = "Menyalakan semua televisi dan radio", opsiC = "Membiarkan AC menyala terus", opsiD = "Membuka keran air", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Hemat Listrik di Rumah",
            level = 4,
            poinReward = 15,
            judul = "Kuis Hemat Listrik di Rumah",
            deskripsi = "Uji pemahamanmu tentang trik sederhana menekan pemborosan listrik dalam aktivitas harian di rumah.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Jenis lampu yang paling dianjurkan untuk menghemat listrik di rumah adalah...", opsiA = "Lampu pijar filamen", opsiB = "Lampu halogen", opsiC = "Lampu LED", opsiD = "Lampu neon tua", jawabanBenar = "C"),
                SoalKuis(id = "soal_2", pertanyaan = "Kebiasaan membiarkan charger ponsel tetap menancap di stopkontak meski tidak dipakai dapat mengakibatkan...", opsiA = "Listrik tetap tersedot secara diam-diam dan terbuang percuma", opsiB = "Pengisian daya berikutnya jadi dua kali lebih cepat", opsiC = "Tagihan listrik otomatis berkurang", opsiD = "Stopkontak menjadi lebih awet", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Cara paling ramah lingkungan untuk menerangi kamar di siang hari adalah...", opsiA = "Menyalakan dua lampu sekaligus", opsiB = "Membuka tirai dan jendela agar cahaya matahari masuk", opsiC = "Menyalakan layar komputer", opsiD = "Menggunakan lampu sorot", jawabanBenar = "B"),
                SoalKuis(id = "soal_4", pertanyaan = "Kisaran suhu AC yang ideal agar ruangan tetap sejuk sekaligus tidak boros listrik adalah...", opsiA = "16–18°C", opsiB = "18–20°C", opsiC = "24–26°C", opsiD = "30–32°C", jawabanBenar = "C"),
                SoalKuis(id = "soal_5", pertanyaan = "Manfaat utama menggunakan stopkontak dengan tombol saklar di meja belajar adalah...", opsiA = "Membuat kabel jadi lebih panjang", opsiB = "Menambah kecepatan internet", opsiC = "Mendinginkan ruangan", opsiD = "Memudahkan memutus aliran listrik beberapa perangkat sekaligus saat tidak dipakai", jawabanBenar = "D")
            )
        ),
        QuizSeedItem(
            materiTitle = "Energi Terbarukan",
            level = 4,
            poinReward = 15,
            judul = "Kuis Energi Terbarukan",
            deskripsi = "Uji pemahamanmu tentang jenis energi bersih dan perannya menggantikan energi fosil.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Manakah yang termasuk kelompok sumber energi terbarukan?", opsiA = "Batu bara, minyak bumi, dan solar", opsiB = "Matahari, angin, air, dan panas bumi", opsiC = "Bensin, avtur, dan gas alam", opsiD = "Plastik, minyak tanah, dan batu bara", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Alat yang digunakan untuk mengubah cahaya matahari langsung menjadi listrik disebut...", opsiA = "Panel surya", opsiB = "Generator diesel", opsiC = "Aki kering", opsiD = "Transformator oli", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Keunggulan utama energi terbarukan dibandingkan energi fosil adalah...", opsiA = "Hanya bisa dipakai di malam hari", opsiB = "Menghasilkan asap hitam pekat", opsiC = "Tidak cepat habis dan menghasilkan emisi jauh lebih rendah", opsiD = "Membuat cadangan minyak bertambah", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Energi panas yang berasal dari dalam perut bumi dan dimanfaatkan untuk pembangkit listrik disebut...", opsiA = "Bioenergi", opsiB = "Tenaga pasang surut", opsiC = "Tenaga surya", opsiD = "Geotermal (panas bumi)", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Contoh penerapan energi surya sederhana yang mudah ditemukan di rumah atau taman adalah...", opsiA = "Kompor gas elpiji", opsiB = "Lampu taman tenaga surya", opsiC = "Kipas angin berkabel", opsiD = "Mesin cuci otomatis", jawabanBenar = "B")
            )
        ),

        // LEVEL 5
        QuizSeedItem(
            materiTitle = "Bahaya Plastik Sekali Pakai",
            level = 5,
            poinReward = 20,
            judul = "Kuis Bahaya Plastik Sekali Pakai",
            deskripsi = "Uji pemahamanmu tentang sifat sampah plastik sekali pakai dan dampaknya terhadap alam.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Contoh barang yang termasuk plastik sekali pakai adalah...", opsiA = "Botol minum stainless steel", opsiB = "Kantong kresek, sedotan plastik, dan gelas kemasan", opsiC = "Tas belanja berbahan kain kanvas", opsiD = "Piring keramik", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Mengapa sampah plastik sangat lama hilang dari lingkungan?", opsiA = "Karena terbuat dari bahan sintetis yang sangat sulit diuraikan mikroorganisme", opsiB = "Karena plastik selalu disimpan di lemari es", opsiC = "Karena plastik tidak terkena air hujan", opsiD = "Karena plastik berubah menjadi batu", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Hewan laut seperti penyu sering terancam oleh sampah kantong plastik di laut karena...", opsiA = "Plastik membuat air laut membeku", opsiB = "Plastik mengubah warna pasir pantai", opsiC = "Penyu sering mengira kantong plastik sebagai ubur-ubur makanannya", opsiD = "Plastik menarik ikan hiu", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Prinsip Refuse dalam upaya mengurangi sampah plastik berarti...", opsiA = "Membakar semua plastik di halaman", opsiB = "Mengumpulkan plastik lalu dibuang ke sungai", opsiC = "Membeli plastik lebih tebal", opsiD = "Menolak pemberian plastik sekali pakai yang tidak benar-benar dibutuhkan", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Saat membeli satu botol air atau roti di minimarket, langkah paling bijak adalah...", opsiA = "Memasukkannya langsung ke tas sendiri tanpa meminta kantong kresek", opsiB = "Meminta dua lapis kantong plastik", opsiC = "Membuang struk dan plastiknya di parkiran", opsiD = "Meminta tambahan sedotan plastik", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Ancaman Mikroplastik",
            level = 5,
            poinReward = 20,
            judul = "Kuis Ancaman Mikroplastik",
            deskripsi = "Uji pemahamanmu tentang asal-usul mikroplastik dan cara mencegah pencemarannya.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Mikroplastik adalah serpihan plastik yang ukurannya...", opsiA = "Lebih besar dari botol air mineral", opsiB = "Sangat kecil, kurang dari 5 milimeter", opsiC = "Sebesar kantong belanja", opsiD = "Hanya ada di gunung berapi", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Bagaimana sampah plastik besar di sungai atau laut bisa berubah menjadi mikroplastik?", opsiA = "Terpecah sedikit demi sedikit akibat paparan sinar matahari, ombak, dan gesekan", opsiB = "Larut sempurna menjadi air tawar", opsiC = "Dimakan cacing hingga berubah menjadi tanah", opsiD = "Menguap menjadi awan hujan", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Mengapa mikroplastik di lautan bisa berakhir di dalam tubuh manusia?", opsiA = "Karena manusia sengaja memakan pasir pantai", opsiB = "Karena mikroplastik menempel di payung hujan", opsiC = "Karena tertelan ikan atau kerang yang kemudian masuk rantai makanan manusia", opsiD = "Karena mikroplastik berubah menjadi vitamin", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Kebiasaan di rumah yang dapat meningkatkan paparan partikel plastik ke makanan adalah...", opsiA = "Menyimpan buah di keranjang bambu", opsiB = "Memanaskan makanan panas atau berminyak di wadah plastik tipis/styrofoam", opsiC = "Menggunakan sendok logam", opsiD = "Memasak memakai panci kaca", jawabanBenar = "B"),
                SoalKuis(id = "soal_5", pertanyaan = "Cara paling efektif menghentikan penyebaran mikroplastik di alam adalah...", opsiA = "Menyaring seluruh air laut dengan jaring ikan", opsiB = "Membakar sampah plastik di pinggir sungai", opsiC = "Mengubur plastik di halaman rumah", opsiD = "Mengurangi penggunaan plastik sejak awal dan mencegahnya masuk ke perairan", jawabanBenar = "D")
            )
        ),
        QuizSeedItem(
            materiTitle = "Pengganti Plastik Harian",
            level = 5,
            poinReward = 20,
            judul = "Kuis Pengganti Plastik Harian",
            deskripsi = "Uji pemahamanmu tentang pilihan barang pakai ulang pengganti plastik sekali pakai.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Benda pakai ulang yang paling tepat untuk menggantikan botol minuman kemasan saat bepergian adalah...", opsiA = "Gelas styrofoam", opsiB = "Tumbler atau botol minum isi ulang", opsiC = "Kantong plastik bening", opsiD = "Sedotan sekali pakai", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Jika seseorang mengurangi konsumsi 2 botol plastik per hari dengan membawa tumbler, kira-kira berapa sampah botol yang tercegah dalam setahun?", opsiA = "Lebih dari 700 botol plastik", opsiB = "Sekitar 10 botol plastik", opsiC = "Hanya 30 botol plastik", opsiD = "Tidak sampai 50 botol", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Prinsip paling bijak saat mulai menyiapkan perlengkapan ramah lingkungan (starter kit hijau) adalah...", opsiA = "Membuang semua barang lama lalu membeli barang baru bermerek mahal", opsiB = "Mengoleksi sepuluh tumbler berbeda setiap bulan", opsiC = "Memanfaatkan wadah dan tas kain yang sudah ada di rumah lalu dipakai rutin", opsiD = "Hanya dipakai saat berfoto saja", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Alternatif terbaik pengganti kantong kresek saat berbelanja ke pasar atau minimarket adalah...", opsiA = "Kertas tisu", opsiB = "Plastik tipis transparan", opsiC = "Bungkus kardus sekali pakai", opsiD = "Tas belanja kain lipat yang selalu disimpan di tas atau jok kendaraan", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Saat membeli makanan untuk dibawa pulang, langkah paling efektif mengurangi sampah wadah styrofoam adalah...", opsiA = "Membawa kotak makan sendiri dari rumah", opsiB = "Meminta plastik tambahan agar tidak tumpah", opsiC = "Meminta wadah dibungkus dua kali", opsiD = "Membuang kotaknya di depan warung", jawabanBenar = "A")
            )
        ),

        // LEVEL 6
        QuizSeedItem(
            materiTitle = "Penghijauan",
            level = 6,
            poinReward = 20,
            judul = "Kuis Penghijauan",
            deskripsi = "Uji pemahaman dasar mengenai pentingnya penghijauan lingkungan dan penanaman pohon.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Apa tujuan utama kegiatan penghijauan di area perkotaan?", opsiA = "Menyerap polusi udara dan menghasilkan oksigen segar", opsiB = "Menyempitkan jalan raya", opsiC = "Menyerap cahaya matahari agar malam lebih cepat", opsiD = "Menambah tumpukan sampah", jawabanBenar = "A"),
                SoalKuis(id = "soal_2", pertanyaan = "Gas rumah kaca utama yang diserap oleh pohon saat proses fotosintesis adalah...", opsiA = "Oksigen", opsiB = "Karbon dioksida (CO2)", opsiC = "Helium", opsiD = "Nitrogen murni", jawabanBenar = "B"),
                SoalKuis(id = "soal_3", pertanyaan = "Istilah penanaman kembali hutan yang gundul dikenal dengan nama...", opsiA = "Erosi", opsiB = "Reboisasi", opsiC = "Urbanisasi", opsiD = "Revolusi", jawabanBenar = "B"),
                SoalKuis(id = "soal_4", pertanyaan = "Manfaat keberadaan ruang terbuka hijau (RTH) bagi warga kota adalah...", opsiA = "Sebagai area resapan air hujan dan tempat rekreasi alam", opsiB = "Menambah kebisingan kota", opsiC = "Tempat penimbunan plastik", opsiD = "Menaikkan suhu udara", jawabanBenar = "A"),
                SoalKuis(id = "soal_5", pertanyaan = "Tanaman peneduh di tepi jalan berfungsi untuk...", opsiA = "Menyerap emisi gas kendaraan dan meredam panas", opsiB = "Menghalangi penglihatan pengendara", opsiC = "Menghentikan angin malam", opsiD = "Menjadikan jalan licin", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Menanam di Lahan Sempit",
            level = 6,
            poinReward = 20,
            judul = "Kuis Menanam di Lahan Sempit",
            deskripsi = "Uji pemahamanmu tentang cara berkebun di area terbatas seperti teras dan balkon rumah.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Teknik menanam dengan memanfaatkan bidang dinding secara bertingkat pada lahan sempit disebut...", opsiA = "Deforestasi", opsiB = "Kebun vertikal (vertical garden)", opsiC = "Pembukaan lahan", opsiD = "Reklamasi", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Mengapa bagian bawah pot atau galon bekas harus dilubangi sebelum diisi tanah dan tanaman?", opsiA = "Agar kelebihan air siraman bisa mengalir keluar sehingga akar tidak membusuk", opsiB = "Agar tanah cepat tumpah keluar", opsiC = "Supaya tanaman tidak butuh cahaya matahari", opsiD = "Agar pot menjadi lebih berat", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Tanaman hias yang dikenal mudah dirawat di lahan sempit sekaligus baik membantu menyaring polutan udara adalah...", opsiA = "Pohon beringin raksasa", opsiB = "Pohon jati", opsiC = "Lidah mertua (sansevieria)", opsiD = "Kelapa sawit", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Selain menyejukkan rumah, manfaat menanam sayuran seperti cabai dan kangkung di teras adalah...", opsiA = "Membuat rumah makin panas", opsiB = "Menambah sampah plastik dapur", opsiC = "Mengurangi cahaya matahari", opsiD = "Menyediakan bahan pangan segar dan hemat belanja dapur", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Istilah untuk kegiatan bercocok tanam di wilayah perkotaan dengan memanfaatkan lahan terbatas adalah...", opsiA = "Urban farming", opsiB = "Industrialisasi", opsiC = "Urbanisasi", opsiD = "Deforestasi", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Merawat Tanaman & Ruang Hijau",
            level = 6,
            poinReward = 20,
            judul = "Kuis Merawat Tanaman & Ruang Hijau",
            deskripsi = "Uji pemahamanmu tentang perawatan tanaman yang benar dan sikap menjaga ruang terbuka hijau.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Waktu terbaik menyiram tanaman agar air terserap maksimal dan tidak cepat menguap adalah...", opsiA = "Tepat jam 12 siang terik", opsiB = "Pagi hari atau sore hari", opsiC = "Setiap satu jam sekali", opsiD = "Hanya saat tanaman sudah kering mati", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Mengapa memaku poster atau spanduk pada batang pohon di pinggir jalan sangat merugikan?", opsiA = "Melukai jaringan pohon dan membuka jalan masuk bagi penyakit atau jamur", opsiB = "Membuat pohon tumbuh terlalu cepat", opsiC = "Membantu pohon menyerap air", opsiD = "Menambah jumlah daun pohon", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Nutrisi alami yang aman dan ramah lingkungan untuk membantu menyuburkan media tanam di pot adalah...", opsiA = "Air bekas sabun cuci", opsiB = "Oli bekas", opsiC = "Pupuk kompos organik", opsiD = "Cairan pemutih", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Apa faktor utama yang sering membuat program penanaman pohon gagal?", opsiA = "Terlalu banyak jenis pohon", opsiB = "Kurangnya perawatan lanjutan setelah bibit selesai ditanam", opsiC = "Adanya hujan di musim tanam", opsiD = "Penggunaan pupuk kompos", jawabanBenar = "B"),
                SoalKuis(id = "soal_5", pertanyaan = "Sikap yang tepat saat mengunjungi taman kota atau ruang terbuka hijau adalah...", opsiA = "Menginjak rumput hias dan memetik bunga sesuka hati", opsiB = "Meninggalkan bungkus makanan di bangku taman", opsiC = "Mencoret batang pohon sebagai kenang-kenangan", opsiD = "Berjalan di jalur setapak dan membawa pulang sampah sendiri", jawabanBenar = "D")
            )
        ),

        // LEVEL 7
        QuizSeedItem(
            materiTitle = "Mengenal Polusi Udara",
            level = 7,
            poinReward = 25,
            judul = "Kuis Mengenal Polusi Udara",
            deskripsi = "Uji pemahamanmu tentang definisi polusi udara dan sumber-sumber pencemar di sekitar kita.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Partikel debu sangat halus di udara yang mudah masuk jauh ke saluran pernapasan dikenal dengan istilah...", opsiA = "Oksigen murni", opsiB = "PM2.5", opsiC = "Uap embun", opsiD = "Kompos udara", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Kebiasaan di lingkungan permukiman yang paling sering memicu asap beracun bagi tetangga sekitar adalah...", opsiA = "Membakar sampah plastik dan daun di pekarangan", opsiB = "Menyapu teras rumah", opsiC = "Mengompos sisa sayuran", opsiD = "Menyiram halaman", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Selain pabrik, penyumbang polusi udara terbesar di wilayah perkotaan padat adalah...", opsiA = "Sepeda kayuh", opsiB = "Tanaman di pot", opsiC = "Emisi gas buang kendaraan bermotor", opsiD = "Panel surya", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Indikator angka yang biasa digunakan di aplikasi cuaca untuk mengetahui tingkat kebersihan udara saat ini adalah...", opsiA = "Suhu ruangan", opsiB = "Kecepatan internet", opsiC = "Tekanan ban", opsiD = "AQI (Air Quality Index / Indeks Kualitas Udara)", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Cara paling ramah lingkungan mengelola guguran daun kering di halaman tanpa mencemari udara adalah...", opsiA = "Membakarnya di malam hari", opsiB = "Memasukkannya ke lubang biopori atau wadah kompos", opsiC = "Membuangnya ke jalan raya", opsiD = "Membakarnya bersama sampah plastik", jawabanBenar = "B")
            )
        ),
        QuizSeedItem(
            materiTitle = "Dampak Udara Tercemar",
            level = 7,
            poinReward = 25,
            judul = "Kuis Dampak Udara Tercemar",
            deskripsi = "Uji pemahamanmu tentang risiko kesehatan dan dampak lingkungan dari polusi udara.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Gangguan kesehatan yang paling sering muncul akibat sering menghirup udara tercemar adalah...", opsiA = "Patah tulang", opsiB = "ISPA, batuk kronis, dan kambuhnya asma", opsiC = "Rambut berubah warna", opsiD = "Rabun dekat", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Fenomena turunnya air hujan yang tercampur gas polutan sehingga merusak tanaman dan tanah disebut...", opsiA = "Hujan asam", opsiB = "Embun pagi", opsiC = "Pelangi", opsiD = "Angin darat", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Saat indeks kualitas udara (AQI) di luar ruangan masuk kategori tidak sehat, langkah perlindungan diri yang paling tepat adalah...", opsiA = "Berolahraga lari di tengah kemacetan", opsiB = "Membuka jendela menghadap jalan raya padat seharian", opsiC = "Mengenakan masker pelindung dan membatasi aktivitas berat di luar", opsiD = "Membakar daun agar asapnya berubah", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Salah satu cara menjaga kualitas udara di dalam rumah tetap sehat adalah...", opsiA = "Merokok di dalam kamar tertutup", opsiB = "Membiarkan debu menumpuk di filter AC", opsiC = "Menyemprotkan pewangi kimia berlebihan", opsiD = "Menjaga ventilasi udara dan rutin membersihkan filter kipas/AC", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Mengapa anak-anak dan lansia lebih rentan terdampak polusi udara?", opsiA = "Karena sistem pernapasan dan daya tahan tubuh mereka lebih sensitif terhadap polutan", opsiB = "Karena mereka tidak pernah keluar rumah", opsiC = "Karena mereka jarang minum air", opsiD = "Karena polusi hanya ada di dekat sekolah", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Transportasi Ramah Lingkungan",
            level = 7,
            poinReward = 25,
            judul = "Kuis Transportasi Ramah Lingkungan",
            deskripsi = "Uji pemahamanmu tentang pilihan transportasi rendah emisi dan perawatan kendaraan ramah udara.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Pilihan transportasi yang sama sekali tidak menghasilkan emisi gas buang adalah...", opsiA = "Mobil pribadi berbahan bakar bensin", opsiB = "Berjalan kaki dan bersepeda", opsiC = "Sepeda motor tua", opsiD = "Truk barang", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Kebiasaan berbagi satu kendaraan bersama teman yang searah menuju kampus atau kantor disebut...", opsiA = "Carpooling (berbagi tumpangan)", opsiB = "Solo driving", opsiC = "Off-roading", opsiD = "Touring", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Mengapa naik transportasi umum seperti bus atau kereta lebih ramah lingkungan dibanding semua penumpang naik kendaraan pribadi?", opsiA = "Karena bus berjalan tanpa mesin", opsiB = "Karena kereta tidak butuh jalur", opsiC = "Karena mengangkut banyak orang sekaligus sehingga emisi per orang jauh lebih kecil", opsiD = "Karena transportasi umum selalu gratis", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Perawatan kendaraan bermotor yang ikut membantu menekan polusi udara dan menghemat BBM adalah...", opsiA = "Membiarkan knalpot berasap tebal", opsiB = "Mengemudi dengan ban kempes", opsiC = "Membiarkan mesin menyala saat parkir lama", opsiD = "Servis mesin secara rutin dan menjaga tekanan angin ban tetap sesuai", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Jika kamu hendak membeli barang di minimarket yang jaraknya hanya 300 meter dari rumah, pilihan terbaik adalah...", opsiA = "Berjalan kaki atau bersepeda", opsiB = "Memanaskan mobil selama 15 menit lalu berkendara", opsiC = "Memesan dua ojek sekaligus", opsiD = "Memutar jalan lebih jauh naik motor", jawabanBenar = "A")
            )
        ),

        // LEVEL 8
        QuizSeedItem(
            materiTitle = "Ekosistem",
            level = 8,
            poinReward = 25,
            judul = "Kuis Ekosistem",
            deskripsi = "Uji pemahaman dasar mengenai hubungan timbal balik antara makhluk hidup dan lingkungannya.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Interaksi antara komunitas makhluk hidup dengan lingkungan tak hidup (abiotik) disebut...", opsiA = "Populasi", opsiB = "Ekosistem", opsiC = "Habitat", opsiD = "Bioma", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Komponen abiotik dalam suatu ekosistem contohnya adalah...", opsiA = "Air, tanah, udara, dan cahaya matahari", opsiB = "Tumbuhan, hewan, dan jamur", opsiC = "Bakteri dan serangga", opsiD = "Ikan dan burung", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Peran tumbuhan hijau dalam rantai makanan adalah sebagai...", opsiA = "Konsumen tingkat 1", opsiB = "Produsen", opsiC = "Pengurai (dekomposer)", opsiD = "Predator puncak", jawabanBenar = "B"),
                SoalKuis(id = "soal_4", pertanyaan = "Dampak dari hilangnya salah satu spesies dalam jaring-jaring makanan adalah...", opsiA = "Keseimbangan ekosistem terganggu", opsiB = "Ekosistem makin stabil", opsiC = "Jumlah makanan berlipat ganda", opsiD = "Tidak ada pengaruh sama sekali", jawabanBenar = "A"),
                SoalKuis(id = "soal_5", pertanyaan = "Organisme pengurai seperti jamur dan cacing berperan penting dalam...", opsiA = "Mengembalikan nutrisi organik ke dalam tanah", opsiB = "Menghasilkan oksigen murni", opsiC = "Membuat air sungai keruh", opsiD = "Memangsa predator besar", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Keanekaragaman Hayati",
            level = 8,
            poinReward = 25,
            judul = "Kuis Keanekaragaman Hayati",
            deskripsi = "Uji pemahamanmu tentang peran keanekaragaman flora dan fauna serta cara melindunginya.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Keberagaman jenis tumbuhan, hewan, mikroorganisme, beserta ekosistem tempat hidupnya disebut...", opsiA = "Urbanisasi", opsiB = "Keanekaragaman hayati (biodiversitas)", opsiC = "Industrialisasi", opsiD = "Abrasi", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Peran penting serangga seperti lebah dan kupu-kupu bagi kehidupan manusia adalah...", opsiA = "Membantu proses penyerbukan tanaman pangan dan buah-buahan", opsiB = "Menghasilkan sampah plastik", opsiC = "Merusak akar pohon", opsiD = "Mengurangi kadar oksigen", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Penyebab utama makin terancamnya populasi satwa liar langka seperti orangutan dan harimau sumatra adalah...", opsiA = "Terlalu banyak taman nasional", opsiB = "Hujan yang turun merata", opsiC = "Hilangnya habitat hutan dan perburuan/perdagangan satwa liar", opsiD = "Banyaknya tanaman buah di hutan", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Sikap paling tepat jika menemukan seseorang menawarkan satwa liar dilindungi untuk dipelihara adalah...", opsiA = "Langsung membelinya karena terlihat lucu", opsiB = "Membantu mempromosikannya di media sosial", opsiC = "Memeliharanya diam-diam di kandang kecil", opsiD = "Menolak membeli karena mendukung perdagangan ilegal yang merusak ekosistem", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Cara sederhana mendukung kelangsungan serangga penyerbuk di sekitar rumah adalah...", opsiA = "Menanam tanaman berbunga dan menghindari pestisida kimia berlebihan", opsiB = "Menyemprot seluruh halaman dengan racun serangga setiap hari", opsiC = "Menutup semua tanah dengan aspal", opsiD = "Menebang semua tanaman berbunga", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Menjaga Sungai & Laut",
            level = 8,
            poinReward = 25,
            judul = "Kuis Menjaga Sungai & Laut",
            deskripsi = "Uji pemahamanmu tentang hubungan sungai dengan laut serta cara mencegah pencemaran perairan.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Mengapa sampah yang dibuang ke selokan kecil di lingkungan rumah tetap bisa mencemari lautan?", opsiA = "Karena sampah bisa terbang sendiri ke laut", opsiB = "Karena aliran selokan terhubung ke sungai yang akhirnya bermuara ke laut", opsiC = "Karena air laut masuk ke dalam rumah", opsiD = "Karena selokan langsung berada di dasar laut", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Cara paling benar menangani minyak goreng bekas (jelantah) di dapur agar tidak mencemari air adalah...", opsiA = "Menampungnya di botol tertutup untuk didaur ulang atau disetor ke bank sampah", opsiB = "Menuangkannya langsung ke saluran wastafel dengan air panas", opsiC = "Membuangnya ke selokan depan rumah", opsiD = "Menyiramkannya ke pot tanaman", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Limbah deterjen dan sabun cuci yang dibuang berlebihan ke perairan dapat menyebabkan...", opsiA = "Air sungai makin layak langsung diminum", opsiB = "Terumbu karang tumbuh lebih cerah", opsiC = "Pencemaran air dan menurunnya kadar oksigen bagi ikan serta biota air", opsiD = "Sampah plastik larut seketika", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Ekosistem laut yang menjadi rumah jutaan biota laut dan sangat rentan rusak akibat polusi serta sampah adalah...", opsiA = "Gurun pasir", opsiB = "Hutan pinus", opsiC = "Padang rumput", opsiD = "Terumbu karang", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Saat berwisata ke pantai atau sungai bersama teman, tindakan yang mencerminkan kepedulian ekosistem air adalah...", opsiA = "Membawa pulang semua sampah sendiri dan tidak merusak karang atau biota air", opsiB = "Mengubur bungkus makanan di dalam pasir pantai", opsiC = "Mengambil bintang laut untuk dibawa pulang", opsiD = "Membuang botol plastik ke ombak", jawabanBenar = "A")
            )
        ),

        // LEVEL 9
        QuizSeedItem(
            materiTitle = "Perubahan Iklim",
            level = 9,
            poinReward = 25,
            judul = "Kuis Perubahan Iklim",
            deskripsi = "Uji pemahaman dasar mengenai fenomena perubahan iklim global dan penyebab utamanya.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Fenomena meningkatnya suhu rata-rata permukaan bumi akibat terperangkapnya panas oleh gas rumah kaca disebut...", opsiA = "Pemanasan global (global warming)", opsiB = "Efek rumah kaca alami", opsiC = "Hujan es", opsiD = "Pasang surut air laut", jawabanBenar = "A"),
                SoalKuis(id = "soal_2", pertanyaan = "Manakah gas rumah kaca utama yang terkumpul di atmosfer dari aktivitas manusia?", opsiA = "Oksigen", opsiB = "Karbon dioksida (CO2) dan Metana (CH4)", opsiC = "Helium", opsiD = "Nitrogen murni", jawabanBenar = "B"),
                SoalKuis(id = "soal_3", pertanyaan = "Dampak nyata dari perubahan iklim yang mulai dirasakan di berbagai belahan dunia adalah...", opsiA = "Cuaca ekstrem, permukaan air laut naik, dan musim tidak menentu", opsiB = "Suhu udara makin stabil dingin", opsiC = "Es di kutub makin menebal", opsiD = "Terumbu karang bertambah sehat", jawabanBenar = "A"),
                SoalKuis(id = "soal_4", pertanyaan = "Penyebab utama kenaikan emisi gas rumah kaca secara masif sejak abad ke-19 adalah...", opsiA = "Pembakaran bahan bakar fosil dan penebangan hutan", opsiB = "Penanaman sejuta pohon", opsiC = "Penggunaan energi angin", opsiD = "Pengolahan sampah kompos", jawabanBenar = "A"),
                SoalKuis(id = "soal_5", pertanyaan = "Peningkatan suhu bumi yang tinggi dapat memicu mencairnya es kutub yang berakibat pada...", opsiA = "Naiknya permukaan air laut dan banjir pesisir", opsiB = "Penurunan volume air laut", opsiC = "Membekunya laut tropis", opsiD = "Makin banyaknya daratan baru", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Mengenal Jejak Karbon",
            level = 9,
            poinReward = 25,
            judul = "Kuis Mengenal Jejak Karbon",
            deskripsi = "Uji pemahamanmu tentang konsep jejak karbon dan langkah harian untuk menurunkannya.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Pengertian paling tepat dari jejak karbon (carbon footprint) adalah...", opsiA = "Bekas telapak kaki di tanah basah", opsiB = "Total emisi gas rumah kaca yang dihasilkan dari aktivitas manusia", opsiC = "Jumlah pohon yang tumbuh di hutan", opsiD = "Berat sampah kertas di kantor", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Aktivitas harian manakah yang menyumbang jejak karbon paling besar jika dilakukan terus-menerus?", opsiA = "Menggunakan kendaraan bermotor pribadi setiap hari dan boros listrik", opsiB = "Bersepeda ke sekolah", opsiC = "Mengompos sisa sayuran", opsiD = "Membawa botol minum sendiri", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Mengapa sering membeli pakaian baru mengikuti tren cepat (fast fashion) memperbesar jejak karbon?", opsiA = "Karena pakaian terbuat dari air hujan", opsiB = "Karena pakaian menyerap gas rumah kaca", opsiC = "Karena proses produksi, pengiriman, dan limbah tekstilnya menghasilkan emisi besar", opsiD = "Karena lemari menjadi lebih berat", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Cara memilih makanan yang membantu memperkecil jejak karbon adalah...", opsiA = "Membeli makanan impor kemasan berlapis lalu menyisakannya", opsiB = "Membuang nasi sisa setiap hari", opsiC = "Selalu memesan makanan dalam jumlah berlebihan", opsiD = "Memilih bahan pangan lokal, memperbanyak menu nabati, dan menghabiskan makanan", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Tujuan utama kita mengenal dan menghitung jejak karbon pribadi adalah...", opsiA = "Menyadari kebiasaan penyumbang emisi terbesar agar bisa mulai dikurangi", opsiB = "Berhenti beraktivitas sepenuhnya di rumah", opsiC = "Menghindari penggunaan semua barang", opsiD = "Menambah konsumsi bahan bakar", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Adaptasi & Mitigasi Iklim",
            level = 9,
            poinReward = 25,
            judul = "Kuis Adaptasi & Mitigasi Iklim",
            deskripsi = "Uji pemahamanmu tentang perbedaan mitigasi dan adaptasi iklim beserta contoh nyatanya.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Upaya menekan penyebab perubahan iklim dengan mengurangi emisi gas rumah kaca disebut...", opsiA = "Abrasi", opsiB = "Mitigasi iklim", opsiC = "Polusi", opsiD = "Evaporasi", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Upaya menyesuaikan diri dan meningkatkan kesiapsiagaan menghadapi dampak cuaca ekstrem yang sudah terjadi disebut...", opsiA = "Adaptasi iklim", opsiB = "Mitigasi iklim", opsiC = "Emisi karbon", opsiD = "Deforestasi", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Manakah yang merupakan contoh nyata aksi mitigasi perubahan iklim?", opsiA = "Memakai payung saat hujan deras", opsiB = "Meninggikan lantai rumah agar bebas banjir", opsiC = "Menghemat penggunaan listrik dan menanam pohon penyerap karbon", opsiD = "Menyimpan cadangan air saat kemarau", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Membuat lubang biopori dan membersihkan saluran air sebelum musim hujan agar lingkungan terhindar dari banjir termasuk contoh...", opsiA = "Pemborosan energi", opsiB = "Sumber polusi", opsiC = "Pencemaran air", opsiD = "Adaptasi iklim", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Mengapa mitigasi dan adaptasi iklim harus dilakukan secara bersamaan?", opsiA = "Agar kita siap menghadapi cuaca ekstrem saat ini sekaligus mencegah krisis iklim makin parah di masa depan", opsiB = "Karena keduanya memiliki arti yang persis sama", opsiC = "Karena adaptasi tidak berguna di musim hujan", opsiD = "Karena mitigasi hanya dilakukan saat terjadi banjir", jawabanBenar = "A")
            )
        ),

        // LEVEL 10
        QuizSeedItem(
            materiTitle = "Gaya Hidup Ramah Lingkungan",
            level = 10,
            poinReward = 30,
            judul = "Kuis Gaya Hidup Hijau",
            deskripsi = "Uji pemahaman mengenai prinsip penerapan gaya hidup ramah lingkungan secara menyeluruh.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Prinsip gaya hidup ramah lingkungan (eco-friendly lifestyle) mengutamakan...", opsiA = "Pola konsumsi bijak, hemat energi, dan keberlanjutan bumi", opsiB = "Membeli barang sebanyak-banyaknya", opsiC = "Membuang barang yang baru sekali dipakai", opsiD = "Bergantung pada bahan plastik sekali pakai", jawabanBenar = "A"),
                SoalKuis(id = "soal_2", pertanyaan = "Memilih tas belanja kain daripada kantong plastik sekali pakai adalah contoh penerapan...", opsiA = "Refuse dan Reuse", opsiB = "Pengrusakan lingkungan", opsiC = "Pemborosan", opsiD = "Deforestasi", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Mengapa mengurangi pemakaian produk sekali pakai sangat berpengaruh pada kelestarian alam?", opsiA = "Menekan volume sampah di TPA dan mengurangi eksploitasi sumber daya alam", opsiB = "Membuat pabrik tutup", opsiC = "Menambah tumpukan plastik di sungai", opsiD = "Menaikkan harga barang", jawabanBenar = "A"),
                SoalKuis(id = "soal_4", pertanyaan = "Istilah untuk pola hidup yang berusaha menghasilkan sampah minim adalah...", opsiA = "Zero waste lifestyle", opsiB = "Fast fashion", opsiC = "Urbanisasi", opsiD = "Consumerism", jawabanBenar = "A"),
                SoalKuis(id = "soal_5", pertanyaan = "Langkah awal memulai gaya hidup hijau bagi generasi muda di rumah adalah...", opsiA = "Memulai dari kebiasaan sederhana seperti hemat listrik, matikan keran, dan pilah sampah", opsiB = "Menunggu arahan dari pemerintah", opsiC = "Membeli barang mahal berlabel hijau", opsiD = "Berhenti makan dan minum", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Belanja Bijak & Anti Food Waste",
            level = 10,
            poinReward = 30,
            judul = "Kuis Belanja Bijak & Anti Food Waste",
            deskripsi = "Uji pemahamanmu tentang pola konsumsi bijak dan langkah mencegah sampah makanan.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Istilah food waste merujuk pada...", opsiA = "Bahan makanan organik segar", opsiB = "Makanan layak konsumsi yang terbuang menjadi sampah", opsiC = "Makanan khas daerah lokal", opsiD = "Proses memasak sayuran", jawabanBenar = "B"),
                SoalKuis(id = "soal_2", pertanyaan = "Sebelum membeli barang baru yang sedang populer, pertanyaan paling tepat untuk menerapkan belanja bijak adalah...", opsiA = "Apakah saya benar-benar membutuhkannya saat ini?", opsiB = "Apakah semua teman saya sudah punya?", opsiC = "Apakah diskonnya tertulis besar?", opsiD = "Apakah kemasannya paling mencolok?", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Mengapa membuang makanan yang tidak habis berdampak buruk bagi lingkungan?", opsiA = "Karena membuat tanah di kota langsung subur", opsiB = "Karena mengurangi penggunaan air", opsiC = "Karena memboroskan sumber daya produksi dan menghasilkan gas metana saat membusuk di TPA", opsiD = "Karena mempercepat pertumbuhan ikan", jawabanBenar = "C"),
                SoalKuis(id = "soal_4", pertanyaan = "Kebiasaan paling efektif di rumah untuk mencegah bahan makanan membusuk di kulkas adalah...", opsiA = "Membeli sayuran sebanyak mungkin tanpa catatan", opsiB = "Menyembunyikan bahan lama di bagian paling belakang", opsiC = "Langsung membuang buah yang kulitnya sedikit berbintik", opsiD = "Mengecek stok kulkas sebelum belanja dan mengolah bahan yang paling cepat kedaluwarsa lebih dulu", jawabanBenar = "D"),
                SoalKuis(id = "soal_5", pertanyaan = "Saat baju robek sedikit atau sepatu lepas lemnya, langkah konsumen bertanggung jawab adalah...", opsiA = "Memperbaikinya terlebih dahulu agar masa pakainya lebih panjang", opsiB = "Langsung membuangnya dan membeli yang baru", opsiC = "Membakarnya di halaman", opsiD = "Menumpuknya di sudut rumah tanpa dipakai", jawabanBenar = "A")
            )
        ),
        QuizSeedItem(
            materiTitle = "Menjadi Agen Perubahan",
            level = 10,
            poinReward = 30,
            judul = "Kuis Menjadi Agen Perubahan",
            deskripsi = "Uji pemahaman tentang peran aktif pemuda mengedukasi dan menginspirasi masyarakat untuk lingkungan.",
            soalList = listOf(
                SoalKuis(id = "soal_1", pertanyaan = "Apa peran utama seorang agen perubahan (agent of change) lingkungan di masyarakat?", opsiA = "Memberi contoh nyata dan menginspirasi orang lain untuk menjaga bumi", opsiB = "Memaksa orang lain dengan denda", opsiC = "Menebang pohon secara massal", opsiD = "Membakar sampah bersama-sama", jawabanBenar = "A"),
                SoalKuis(id = "soal_2", pertanyaan = "Media yang paling efektif digunakan pemuda saat ini untuk mengedukasi aksi hijau adalah...", opsiA = "Media sosial dan aksi komunal nyata", opsiB = "Surat kaleng", opsiC = "Papan reklame mahal", opsiD = "Pengeras suara malam hari", jawabanBenar = "A"),
                SoalKuis(id = "soal_3", pertanyaan = "Sikap kepemimpinan hijau yang harus dimiliki seorang agen perubahan adalah...", opsiA = "Konsisten, peduli, inklusif, dan solutif terhadap isu lingkungan", opsiB = "Sering marah jika temannya salah", opsiC = "Acuh tak acuh pada kebersihan", opsiD = "Menunggu perintah orang tua", jawabanBenar = "A"),
                SoalKuis(id = "soal_4", pertanyaan = "Contoh aksi nyata agen perubahan di sekolah atau kampus adalah...", opsiA = "Menginisiasi program pemilahan sampah dan kantin bebas plastik", opsiB = "Membuang kemasan di kolam ikan", opsiC = "Menolak pelajaran lingkungan", opsiD = "Membeli jajanan plastik berlebihan", jawabanBenar = "A"),
                SoalKuis(id = "soal_5", pertanyaan = "Harapan akhir dari gerakan agen perubahan hijau bagi bumi masa depan adalah...", opsiA = "Terciptanya ekosistem bumi yang bersih, hijau, sehat, dan berkelanjutan", opsiB = "Bumi dipenuhi tumpukan plastik", opsiC = "Hutan berubah menjadi padang pasir", opsiD = "Air bersih makin langka", jawabanBenar = "A")
            )
        )
    )

    fun seedAllQuizzes(onProgress: (Int, Int) -> Unit = { _, _ -> }, onComplete: (Boolean, String) -> Unit) {
        val db = FirebaseDatabase.getInstance().reference

        db.child("edukasi").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(edukasiSnapshot: DataSnapshot) {
                val edukasiMap = mutableMapOf<String, String>() // title (lowercase) -> edukasiId
                for (child in edukasiSnapshot.children) {
                    val title = child.child("title").value?.toString()?.trim()?.lowercase() ?: ""
                    if (title.isNotEmpty()) {
                        edukasiMap[title] = child.key ?: ""
                    }
                }

                db.child("kuis").addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(kuisSnapshot: DataSnapshot) {
                        val validTitles = SEED_QUIZZES.map { it.judul.trim().lowercase() }.toSet()
                        val seenTitles = mutableSetOf<String>()

                        // Hapus kuis lama / duplikat yang tidak ada di daftar 30 kuis standar atau duplikat
                        for (child in kuisSnapshot.children) {
                            val judul = child.child("judul").value?.toString()?.trim()?.lowercase() ?: ""
                            if (judul.isEmpty() || judul !in validTitles || judul in seenTitles) {
                                child.ref.removeValue()
                            } else {
                                seenTitles.add(judul)
                            }
                        }

                        val existingKuisMap = mutableMapOf<String, String>() // judul (lowercase) -> kuisId
                        for (child in kuisSnapshot.children) {
                            val judul = child.child("judul").value?.toString()?.trim()?.lowercase() ?: ""
                            if (judul.isNotEmpty() && judul in validTitles) {
                                existingKuisMap[judul] = child.key ?: ""
                            }
                        }

                        var successCount = 0
                        val totalQuizzes = SEED_QUIZZES.size

                        SEED_QUIZZES.forEachIndexed { index, seedItem ->
                            val cleanTitle = seedItem.materiTitle.trim().lowercase()
                            var edukasiId = edukasiMap[cleanTitle]

                            if (edukasiId.isNullOrEmpty()) {
                                val newEduRef = db.child("edukasi").push()
                                edukasiId = newEduRef.key ?: "edu_${seedItem.level}_${index + 1}"
                                val newEdu = Edukasi(
                                    id = edukasiId,
                                    title = seedItem.materiTitle,
                                    description = "Materi ${seedItem.materiTitle}",
                                    level = seedItem.level,
                                    aktif = true
                                )
                                newEduRef.setValue(newEdu)
                                edukasiMap[cleanTitle] = edukasiId
                            }

                            val cleanQuizTitle = seedItem.judul.trim().lowercase()
                            val existingKuisId = existingKuisMap[cleanQuizTitle]
                            val kuisId = if (!existingKuisId.isNullOrEmpty()) existingKuisId else db.child("kuis").push().key ?: "kuis_${seedItem.level}_${index + 1}"

                            val kuis = Kuis(
                                id = kuisId,
                                edukasiId = edukasiId,
                                judul = seedItem.judul,
                                deskripsi = seedItem.deskripsi,
                                level = seedItem.level,
                                imageUrl = "img_lingkungan",
                                poinReward = seedItem.poinReward,
                                aktif = true,
                                createdAt = System.currentTimeMillis()
                            )

                            val kuisRef = db.child("kuis").child(kuisId)
                            val updates = HashMap<String, Any>()
                            updates["id"] = kuis.id
                            updates["edukasiId"] = kuis.edukasiId
                            updates["judul"] = kuis.judul
                            updates["deskripsi"] = kuis.deskripsi
                            updates["level"] = kuis.level
                            updates["imageUrl"] = kuis.imageUrl
                            updates["poinReward"] = kuis.poinReward
                            updates["aktif"] = kuis.aktif
                            updates["createdAt"] = kuis.createdAt

                            val soalMap = HashMap<String, Any>()
                            seedItem.soalList.forEachIndexed { sIdx, soal ->
                                val sId = "soal_${sIdx + 1}"
                                soal.id = sId
                                soalMap[sId] = soal
                            }
                            updates["soal"] = soalMap

                            kuisRef.updateChildren(updates).addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    db.child("edukasi").child(edukasiId).child("kuisId").setValue(kuisId)
                                    successCount++
                                }
                                onProgress(index + 1, totalQuizzes)
                                if (index == totalQuizzes - 1) {
                                    val totalSoal = SEED_QUIZZES.sumOf { it.soalList.size }
                                    onComplete(true, "Berhasil memasukkan $totalQuizzes paket kuis ($totalSoal soal) ke sistem!")
                                }
                            }
                        }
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

    fun cleanupExtraQuizzes(onComplete: (Int) -> Unit = {}) {
        val db = FirebaseDatabase.getInstance().reference
        db.child("kuis").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(kuisSnapshot: DataSnapshot) {
                val validTitles = SEED_QUIZZES.map { it.judul.trim().lowercase() }.toSet()
                val seenTitles = mutableSetOf<String>()
                var removedCount = 0

                for (child in kuisSnapshot.children) {
                    val judul = child.child("judul").value?.toString()?.trim()?.lowercase() ?: ""
                    if (judul.isEmpty() || judul !in validTitles || judul in seenTitles) {
                        child.ref.removeValue()
                        removedCount++
                    } else {
                        seenTitles.add(judul)
                    }
                }
                onComplete(removedCount)
            }

            override fun onCancelled(error: DatabaseError) {
                onComplete(0)
            }
        })
    }
}
