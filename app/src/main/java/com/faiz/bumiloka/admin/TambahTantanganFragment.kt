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
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.faiz.bumiloka.R
import com.faiz.bumiloka.model.Edukasi
import com.faiz.bumiloka.model.Kuis
import com.faiz.bumiloka.model.Tantangan
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.database.*
import java.io.ByteArrayOutputStream
import java.io.InputStream

class TambahTantanganFragment : Fragment() {

    private val db = FirebaseDatabase.getInstance().reference
    private var editId: String? = null
    private var encodedImageBase64: String? = null

    private lateinit var etJudul: EditText
    private lateinit var etDeskripsi: EditText
    private lateinit var spinnerTipe: AutoCompleteTextView
    private lateinit var layoutTargetCount: View
    private lateinit var etTargetCount: EditText
    private lateinit var spinnerLevel: AutoCompleteTextView
    private lateinit var layoutMateri: View
    private lateinit var spinnerMateri: AutoCompleteTextView
    private lateinit var layoutKuis: View
    private lateinit var spinnerKuis: AutoCompleteTextView
    private lateinit var etImageUrl: EditText
    private lateinit var ivPreview: ImageView
    private lateinit var btnSimpan: Button
    private lateinit var swAktif: com.google.android.material.materialswitch.MaterialSwitch
    private lateinit var progressBar: ProgressBar
    private lateinit var toolbar: MaterialToolbar

    private var selectedLevel: Int = 1
    private var selectedMateriId: String = ""
    private var selectedKuisId: String = ""
    private var selectedTipe: String = "SINGLE"
    
    private val allMateri = mutableListOf<Edukasi>()
    private val allKuis = mutableListOf<Kuis>()

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                handleImageSelection(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tambah_tantangan, container, false)

        toolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        etJudul = view.findViewById(R.id.et_judul_tantangan)
        etDeskripsi = view.findViewById(R.id.et_deskripsi_tantangan)
        spinnerTipe = view.findViewById(R.id.spinner_tipe_tantangan)
        layoutTargetCount = view.findViewById(R.id.layout_target_count)
        etTargetCount = view.findViewById(R.id.et_target_count)
        spinnerLevel = view.findViewById(R.id.spinner_level_tantangan)
        layoutMateri = view.findViewById(R.id.layout_spinner_materi)
        spinnerMateri = view.findViewById(R.id.spinner_materi_tantangan)
        layoutKuis = view.findViewById(R.id.layout_spinner_kuis)
        spinnerKuis = view.findViewById(R.id.spinner_kuis_tantangan)
        etImageUrl = view.findViewById(R.id.et_image_url_tantangan)
        ivPreview = view.findViewById(R.id.iv_preview_tantangan)
        btnSimpan = view.findViewById(R.id.btn_simpan_tantangan)
        swAktif = view.findViewById(R.id.switch_aktif_tantangan)
        progressBar = view.findViewById(R.id.progress_tambah_tantangan)

        view.findViewById<View>(R.id.btn_select_image).setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        }

        setupTipeSpinner()
        setupLevelSpinner()

        etImageUrl.addTextChangedListener { text ->
            val input = text.toString().trim()
            if (input.isNotEmpty()) {
                if (input.startsWith("[")) {
                    displayImageToPreview(input)
                } else if (input.length < 100) {
                    encodedImageBase64 = null
                    displayImageToPreview(input)
                }
            } else {
                ivPreview.setImageResource(R.drawable.img_lingkungan)
            }
        }

        arguments?.let { args ->
            editId = args.getString("id")
            if (editId != null) {
                toolbar.title = "Edit Tantangan"
                btnSimpan.text = "Update Tantangan"
                etJudul.setText(args.getString("judul"))
                etDeskripsi.setText(args.getString("deskripsi"))
                
                selectedTipe = args.getString("type", "SINGLE")
                updateUIBasedOnTipe(selectedTipe)
                etTargetCount.setText(args.getInt("targetCount", 1).toString())

                selectedLevel = args.getInt("level", 1)
                spinnerLevel.setText(selectedLevel.toString(), false)

                selectedMateriId = args.getString("materiId", "")
                selectedKuisId = args.getString("quizId", "")

                val imgUrl = args.getString("imageUrl") ?: ""
                if (imgUrl.length > 100) {
                    encodedImageBase64 = imgUrl
                    etImageUrl.setText("[GAMBAR DARI GALERI]")
                } else {
                    etImageUrl.setText(imgUrl)
                }
                displayImageToPreview(imgUrl)

                swAktif.isChecked = args.getBoolean("aktif", true)
            }
        }

        fetchDataDropdown()

        btnSimpan.setOnClickListener {
            simpanTantangan()
        }

        return view
    }

    private fun handleImageSelection(uri: Uri) {
        val ctx = context ?: return
        try {
            val inputStream: InputStream? = ctx.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            if (bitmap != null) {
                encodedImageBase64 = encodeImageToBase64(bitmap)
                etImageUrl.setText("[GAMBAR DARI GALERI]")
                displayImageToPreview(encodedImageBase64!!)
            } else {
                Toast.makeText(ctx, "Gagal membaca gambar dari galeri", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(ctx, "Gagal memproses gambar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun encodeImageToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        val maxSide = 600
        val scale = Math.min(maxSide.toFloat() / bitmap.width, maxSide.toFloat() / bitmap.height)
        val resized = if (scale < 1f) {
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
        } else bitmap

        resized.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    private fun displayImageToPreview(source: String) {
        if (source.isEmpty()) {
            ivPreview.setImageResource(R.drawable.img_lingkungan)
            return
        }

        try {
            if (source.length > 100) {
                val imageBytes = Base64.decode(source, Base64.DEFAULT)
                val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                if (decodedImage != null) {
                    ivPreview.setImageBitmap(decodedImage)
                } else {
                    ivPreview.setImageResource(R.drawable.img_lingkungan)
                }
            } else if (source.startsWith("[")) {
                if (!encodedImageBase64.isNullOrEmpty() && encodedImageBase64!!.length > 100) {
                    val imageBytes = Base64.decode(encodedImageBase64, Base64.DEFAULT)
                    val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    if (decodedImage != null) {
                        ivPreview.setImageBitmap(decodedImage)
                    } else {
                        ivPreview.setImageResource(R.drawable.img_lingkungan)
                    }
                } else {
                    ivPreview.setImageResource(R.drawable.img_lingkungan)
                }
            } else if (source.startsWith("http") || source.startsWith("/")) {
                Glide.with(this).load(source).into(ivPreview)
            } else {
                val ctx = context ?: return
                val resId = resources.getIdentifier(source, "drawable", ctx.packageName)
                if (resId != 0) {
                    ivPreview.setImageResource(resId)
                } else {
                    ivPreview.setImageResource(R.drawable.img_lingkungan)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ivPreview.setImageResource(R.drawable.img_lingkungan)
        }
    }

    private fun setupTipeSpinner() {
        val ctx = context ?: return
        val tipeOptions = arrayOf(
            "SINGLE (1 Materi & 1 Kuis)",
            "MULTIPLE (Banyak Materi/Kuis)",
            "COUNT (Aksi Berulang)"
        )
        val adapter = ArrayAdapter(ctx, android.R.layout.simple_dropdown_item_1line, tipeOptions)
        spinnerTipe.setAdapter(adapter)
        spinnerTipe.setOnItemClickListener { _, _, position, _ ->
            selectedTipe = when(position) {
                1 -> "MULTIPLE"
                2 -> "COUNT"
                else -> "SINGLE"
            }
            updateUIBasedOnTipe(selectedTipe)
        }
    }

    private fun updateUIBasedOnTipe(tipe: String) {
        when(tipe) {
            "COUNT" -> {
                layoutTargetCount.visibility = View.VISIBLE
                layoutMateri.visibility = View.GONE
                layoutKuis.visibility = View.GONE
            }
            "MULTIPLE" -> {
                layoutTargetCount.visibility = View.GONE
                layoutMateri.visibility = View.GONE
                layoutKuis.visibility = View.GONE
            }
            else -> { // SINGLE
                layoutTargetCount.visibility = View.GONE
                layoutMateri.visibility = View.VISIBLE
                layoutKuis.visibility = View.VISIBLE
            }
        }
    }

    private fun setupLevelSpinner() {
        val ctx = context ?: return
        com.faiz.bumiloka.LevelHelper.getAllLevels(ctx) { levelList ->
            if (!isAdded) return@getAllLevels
            val titles = levelList.map { "Level ${it.level}${if (it.title.isNotEmpty()) " - ${it.title}" else ""}" }
            val adapter = ArrayAdapter(ctx, android.R.layout.simple_dropdown_item_1line, titles)
            spinnerLevel.setAdapter(adapter)

            val match = levelList.find { it.level == selectedLevel }
            if (match != null) {
                spinnerLevel.setText("Level ${match.level}${if (match.title.isNotEmpty()) " - ${match.title}" else ""}", false)
            } else if (levelList.isNotEmpty()) {
                val first = levelList.first()
                spinnerLevel.setText("Level ${first.level}${if (first.title.isNotEmpty()) " - ${first.title}" else ""}", false)
                selectedLevel = first.level
            }

            spinnerLevel.setOnItemClickListener { _, _, position, _ ->
                if (position in levelList.indices) {
                    selectedLevel = levelList[position].level
                }
            }
        }
    }

    private fun fetchDataDropdown() {
        // Fetch Materi
        db.child("edukasi").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded || context == null) return
                allMateri.clear()
                for (child in snapshot.children) {
                    try {
                        val m = child.getValue(Edukasi::class.java)?.copy(id = child.key ?: "")
                        m?.let { allMateri.add(it) }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                updateMateriDropdown()
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Fetch Kuis
        db.child("kuis").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded || context == null) return
                allKuis.clear()
                for (child in snapshot.children) {
                    try {
                        val k = child.getValue(Kuis::class.java)?.copy(id = child.key ?: "")
                        k?.let { allKuis.add(it) }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                updateKuisDropdown()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun updateMateriDropdown() {
        val ctx = context ?: return
        if (!isAdded) return
        val titles = allMateri.map { it.title }
        val adapter = ArrayAdapter(ctx, android.R.layout.simple_dropdown_item_1line, titles)
        spinnerMateri.setAdapter(adapter)
        spinnerMateri.setOnItemClickListener { _, _, position, _ ->
            selectedMateriId = allMateri[position].id
        }
        // preselect if editing
        if (selectedMateriId.isNotEmpty()) {
            val match = allMateri.find { it.id == selectedMateriId }
            match?.let { spinnerMateri.setText(it.title, false) }
        }
    }

    private fun updateKuisDropdown() {
        val ctx = context ?: return
        if (!isAdded) return
        val titles = allKuis.map { it.judul }
        val adapter = ArrayAdapter(ctx, android.R.layout.simple_dropdown_item_1line, titles)
        spinnerKuis.setAdapter(adapter)
        spinnerKuis.setOnItemClickListener { _, _, position, _ ->
            selectedKuisId = allKuis[position].id
        }
        if (selectedKuisId.isNotEmpty()) {
            val match = allKuis.find { it.id == selectedKuisId }
            match?.let { spinnerKuis.setText(it.judul, false) }
        }
    }

    private fun simpanTantangan() {
        val judul = etJudul.text.toString().trim()
        val deskripsi = etDeskripsi.text.toString().trim()
        val targetCountStr = etTargetCount.text.toString().trim()
        val targetCount = if (targetCountStr.isNotEmpty()) targetCountStr.toInt() else 1

        if (judul.isEmpty()) {
            etJudul.error = "Judul wajib diisi"
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSimpan.isEnabled = false

        val rawLevel = spinnerLevel.text.toString().trim()
        selectedLevel = Regex("""\d+""").find(rawLevel)?.value?.toIntOrNull() ?: selectedLevel

        val id = editId ?: db.child("tantangan").push().key ?: System.currentTimeMillis().toString()

        val imageInputText = etImageUrl.text.toString().trim()
        val imageUrlToSave = if (imageInputText.startsWith("[")) {
            encodedImageBase64 ?: "img_lingkungan"
        } else {
            imageInputText.ifEmpty { encodedImageBase64 ?: "img_lingkungan" }
        }

        val tantangan = Tantangan(
            id = id,
            judul = judul,
            deskripsi = deskripsi,
            type = selectedTipe,
            targetCount = targetCount,
            level = selectedLevel,
            materiId = selectedMateriId,
            quizId = selectedKuisId,
            imageUrl = imageUrlToSave,
            aktif = swAktif.isChecked,
            createdAt = System.currentTimeMillis()
        )

        db.child("tantangan").child(id).setValue(tantangan).addOnCompleteListener { task ->
            val ctx = context ?: return@addOnCompleteListener
            if (!isAdded) return@addOnCompleteListener
            progressBar.visibility = View.GONE
            btnSimpan.isEnabled = true
            if (task.isSuccessful) {
                Toast.makeText(ctx, "Berhasil menyimpan tantangan", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            } else {
                Toast.makeText(ctx, "Gagal: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
