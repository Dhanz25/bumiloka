package com.faiz.bumiloka.admin

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.faiz.bumiloka.R
import com.faiz.bumiloka.adapters.SoalInputAdapter
import com.faiz.bumiloka.databinding.FragmentTambahKuisBinding
import com.faiz.bumiloka.model.Edukasi
import com.faiz.bumiloka.model.Kuis
import com.faiz.bumiloka.model.SoalKuis
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.io.ByteArrayOutputStream
import java.io.InputStream

class TambahKuisFragment : Fragment() {

    private var _binding: FragmentTambahKuisBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminViewModel by viewModels()
    private var editId: String? = null
    private lateinit var soalAdapter: SoalInputAdapter
    private var pendingPickImagePosition: Int = -1
    private var quizImageUrl: String = ""
    
    private var selectedEdukasiId: String = ""
    private val edukasiList = mutableListOf<Edukasi>()

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = result.data?.data
            imageUri?.let { uri ->
                val base64Image = uriToBase64(uri)
                if (base64Image != null) {
                    if (pendingPickImagePosition == -100) {
                        quizImageUrl = base64Image
                        displayQuizImage(quizImageUrl)
                    } else if (pendingPickImagePosition != -1) {
                        soalAdapter.updateImage(pendingPickImagePosition, base64Image)
                    }
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTambahKuisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        setupLevelSpinner()
        setupRecyclerView()
        observeSoal()
        fetchEdukasiList()

        arguments?.let { args ->
            editId = args.getString("id")
            if (editId != null) {
                binding.toolbar.title = "Edit Kuis"
                binding.etJudul.setText(args.getString("judul"))
                binding.etDeskripsi.setText(args.getString("deskripsi"))
                binding.etPoinReward.setText(args.getInt("poinReward").toString())
                binding.spinnerLevel.setText(args.getInt("level", 1).toString(), false)
                binding.switchAktif.isChecked = args.getBoolean("aktif", true)
                selectedEdukasiId = args.getString("edukasiId") ?: ""
                
                quizImageUrl = args.getString("imageUrl") ?: ""
                displayQuizImage(quizImageUrl)
                
                binding.btnSave.text = "UPDATE KUIS & SOAL"
                viewModel.fetchSoal(editId!!)
            }
        }

        binding.btnPilihGambarKuis.setOnClickListener {
            pendingPickImagePosition = -100 
            openGallery()
        }

        binding.btnGenerateSoal.setOnClickListener {
            val countStr = binding.etJumlahSoal.text.toString()
            if (countStr.isNotEmpty()) {
                val count = countStr.toInt()
                if (count in 1..50) {
                    soalAdapter.generateEmptySoal(count)
                    binding.layoutSoalContainer.visibility = View.VISIBLE
                    binding.tvDaftarSoalTitle.text = "Daftar Soal ($count Soal)"
                } else {
                    Toast.makeText(requireContext(), "Jumlah soal antara 1 - 50", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Masukkan jumlah soal", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnTemplateSampah.setOnClickListener {
            applyTemplateSampah()
        }

        binding.btnSave.setOnClickListener { saveKuisLengkap() }
    }

    private fun fetchEdukasiList() {
        FirebaseDatabase.getInstance().reference.child("edukasi")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!isAdded) return
                    edukasiList.clear()
                    val titles = mutableListOf<String>()
                    
                    for (child in snapshot.children) {
                        child.getValue(Edukasi::class.java)?.let {
                            it.id = child.key ?: ""
                            edukasiList.add(it)
                            titles.add(it.title)
                        }
                    }

                    val ctx = context ?: return
                    val adapter = ArrayAdapter(ctx, android.R.layout.simple_dropdown_item_1line, titles)
                    binding.spinnerEdukasi.setAdapter(adapter)
                    
                    if (selectedEdukasiId.isNotEmpty()) {
                        val currentEdu = edukasiList.find { it.id == selectedEdukasiId }
                        currentEdu?.let { binding.spinnerEdukasi.setText(it.title, false) }
                    }

                    binding.spinnerEdukasi.setOnItemClickListener { _, _, position, _ ->
                        selectedEdukasiId = edukasiList[position].id
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }

    private fun displayQuizImage(data: String) {
        if (!isAdded) return
        if (data.isEmpty()) {
            binding.ivQuizPreview.setImageResource(R.drawable.img_lingkungan)
            return
        }
        if (data.length > 100) {
            try {
                val imageBytes = Base64.decode(data, Base64.DEFAULT)
                Glide.with(this).asBitmap().load(imageBytes).into(binding.ivQuizPreview)
            } catch (e: Exception) {
                binding.ivQuizPreview.setImageResource(R.drawable.img_lingkungan)
            }
        } else {
            val resId = resources.getIdentifier(data, "drawable", requireContext().packageName)
            binding.ivQuizPreview.setImageResource(if (resId != 0) resId else R.drawable.img_lingkungan)
        }
    }

    private fun observeSoal() {
        viewModel.soalList.observe(viewLifecycleOwner) { list ->
            if (editId != null && list.isNotEmpty() && soalAdapter.itemCount == 0) {
                binding.etJumlahSoal.setText(list.size.toString())
                binding.layoutSoalContainer.visibility = View.VISIBLE
                binding.tvDaftarSoalTitle.text = "Daftar Soal (${list.size} Soal)"
                soalAdapter.setSoalList(list)
            }
        }
    }

    private fun setupLevelSpinner() {
        val ctx = context ?: return
        com.faiz.bumiloka.LevelHelper.getAllLevels(ctx) { levelList ->
            if (!isAdded) return@getAllLevels
            val titles = levelList.map { "Level ${it.level}${if (it.title.isNotEmpty()) " - ${it.title}" else ""}" }
            val adapter = ArrayAdapter(ctx, android.R.layout.simple_dropdown_item_1line, titles)
            binding.spinnerLevel.setAdapter(adapter)

            val currentLevel = if (editId != null) arguments?.getInt("level", 1) ?: 1 else 1
            val match = levelList.find { it.level == currentLevel }
            if (match != null) {
                binding.spinnerLevel.setText("Level ${match.level}${if (match.title.isNotEmpty()) " - ${match.title}" else ""}", false)
            } else if (levelList.isNotEmpty()) {
                val first = levelList.first()
                binding.spinnerLevel.setText("Level ${first.level}${if (first.title.isNotEmpty()) " - ${first.title}" else ""}", false)
            }
        }
    }

    private fun setupRecyclerView() {
        soalAdapter = SoalInputAdapter { position ->
            pendingPickImagePosition = position
            openGallery()
        }
        binding.rvSoalInput.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = soalAdapter
        }
    }

    private fun uriToBase64(uri: Uri): String? {
        return try {
            val inputStream: InputStream? = requireContext().contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
            val byteArray = outputStream.toByteArray()
            Base64.encodeToString(byteArray, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun applyTemplateSampah() {
        binding.etJudul.setText("Quiz Sampah")
        binding.etDeskripsi.setText("Uji pengetahuanmu tentang pengelolaan sampah.")
        binding.etPoinReward.setText("20") // PERBAIKAN: Default 20 poin saja agar tidak langsung naik level
        binding.spinnerLevel.setText("1", false)
        binding.etJumlahSoal.setText("10")
        
        quizImageUrl = "img_sampah"
        displayQuizImage(quizImageUrl)

        val templateSoal = listOf(
            SoalKuis(pertanyaan = "Apa yang dimaksud dengan sampah?", opsiA = "Barang yang sudah tidak terpakai", opsiB = "Barang yang selalu berguna", opsiC = "Makanan sehat", opsiD = "Air bersih", jawabanBenar = "A"),
            SoalKuis(pertanyaan = "Manakah yang termasuk sampah organik?", opsiA = "Botol plastik", opsiB = "Sisa sayuran", opsiC = "Kaleng bekas", opsiD = "Kaca pecah", jawabanBenar = "B"),
            SoalKuis(pertanyaan = "Sampah plastik sebaiknya dikelola dengan cara?", opsiA = "Dibakar", opsiB = "Didaur ulang", opsiC = "Dibuang ke sungai", opsiD = "Ditimbun", jawabanBenar = "B"),
            SoalKuis(pertanyaan = "Apa warna tempat sampah untuk sampah organik?", opsiA = "Merah", opsiB = "Kuning", opsiC = "Hijau", opsiD = "Biru", jawabanBenar = "C"),
            SoalKuis(pertanyaan = "Contoh sampah anorganik adalah?", opsiA = "Daun kering", opsiB = "Kulit buah", opsiC = "Botol kaca", opsiD = "Sisa nasi", jawabanBenar = "C"),
            SoalKuis(pertanyaan = "Berapa lama plastik bisa terurai di tanah?", opsiA = "1 hari", opsiB = "1 minggu", opsiC = "Ratusan tahun", opsiD = "1 tahun", jawabanBenar = "C"),
            SoalKuis(pertanyaan = "Prinsip Reduce dalam 3R berarti?", opsiA = "Mengurangi sampah", opsiB = "Memakai kembali", opsiC = "Mendaur ulang", opsiD = "Membakar sampah", jawabanBenar = "A"),
            SoalKuis(pertanyaan = "Apa dampak membuang sampah ke sungai?", opsiA = "Air jadi jernih", opsiB = "Ikan bertambah", opsiC = "Banjir", opsiD = "Tanah subur", jawabanBenar = "C"),
            SoalKuis(pertanyaan = "Sampah B3 (Berbahaya) contohnya adalah?", opsiA = "Kertas", opsiB = "Baterai bekas", opsiC = "Plastik", opsiD = "Sisa sayuran", jawabanBenar = "B"),
            SoalKuis(pertanyaan = "Mengolah sampah menjadi kompos adalah contoh dari?", opsiA = "Reuse", opsiB = "Reduce", opsiC = "Recycle", opsiD = "Replace", jawabanBenar = "C")
        )
        
        binding.layoutSoalContainer.visibility = View.VISIBLE
        binding.tvDaftarSoalTitle.text = "Daftar Soal (10 Soal)"
        soalAdapter.setSoalList(templateSoal)
        Toast.makeText(requireContext(), "Template Kuis Sampah berhasil diterapkan", Toast.LENGTH_SHORT).show()
    }

    private fun saveKuisLengkap() {
        val judul = binding.etJudul.text.toString().trim()
        val deskripsi = binding.etDeskripsi.text.toString().trim()
        val poinReward = binding.etPoinReward.text.toString().trim().toIntOrNull() ?: 0
        val rawLevelStr = binding.spinnerLevel.text.toString().trim()
        val level = Regex("""\d+""").find(rawLevelStr)?.value?.toIntOrNull() ?: 1
        val aktif = binding.switchAktif.isChecked

        if (judul.isEmpty() || deskripsi.isEmpty()) {
            Toast.makeText(requireContext(), "Judul dan deskripsi wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (selectedEdukasiId.isEmpty()) {
            Toast.makeText(requireContext(), "Harap hubungkan dengan Materi Edukasi", Toast.LENGTH_SHORT).show()
            return
        }

        val soalList = soalAdapter.getSoalList()
        if (soalList.isEmpty()) {
            Toast.makeText(requireContext(), "Harap generate soal terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnSave.isEnabled = false

        val kuis = Kuis(
            id = editId ?: "",
            edukasiId = selectedEdukasiId,
            judul = judul,
            deskripsi = deskripsi,
            level = level,
            imageUrl = quizImageUrl,
            poinReward = poinReward,
            aktif = aktif,
            createdAt = if (editId == null) System.currentTimeMillis() else arguments?.getLong("createdAt") ?: System.currentTimeMillis()
        )

        viewModel.saveKuisLengkap(kuis, soalList) { success ->
            if (!isAdded) return@saveKuisLengkap
            binding.progressBar.visibility = View.GONE
            binding.btnSave.isEnabled = true
            if (success) {
                Toast.makeText(requireContext(), "Kuis berhasil disimpan", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            } else {
                Toast.makeText(requireContext(), "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
