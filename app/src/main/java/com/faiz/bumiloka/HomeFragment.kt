package com.faiz.bumiloka

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.faiz.bumiloka.model.BonusChallengeModel
import com.faiz.bumiloka.ui.login.LoginActivity
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Suppress("DEPRECATION")
class HomeFragment : Fragment() {
    private lateinit var auth: FirebaseAuth
    private var mAdView: AdView? = null
    private lateinit var pbProgress: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var tvLevel: TextView
    private lateinit var rlLevelBackground: RelativeLayout
    private lateinit var ivOrnamen1: ImageView
    private lateinit var ivOrnamen2: ImageView
    private lateinit var googleSignInClient: GoogleSignInClient

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)
        mAdView = view.findViewById(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        mAdView?.adListener = object : AdListener() {
            override fun onAdLoaded() { Log.d("ADMOB", "Banner Loaded") }
            override fun onAdFailedToLoad(error: LoadAdError) { Log.e("ADMOB", "Error : ${error.message}") }
        }
        mAdView?.loadAd(adRequest)
        return view
    }

    override fun onResume() {
        super.onResume()
        activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE
        loadProgressFirebase()
        view?.let { tampilkanRekomendasiHarian(it) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE

        // Menangani status bar agar konten tidak terpotong (Mencegah mepet ke atas)
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        pbProgress = view.findViewById(R.id.pbTargetProgress)
        tvProgress = view.findViewById(R.id.tvProgressPercentage)
        tvLevel = view.findViewById(R.id.tvLevelTitle)
        rlLevelBackground = view.findViewById(R.id.rlLevelBackground)
        ivOrnamen1 = view.findViewById(R.id.ivOrnamen1)
        ivOrnamen2 = view.findViewById(R.id.ivOrnamen2)

        auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        if (currentUser == null) {
            val context = context ?: return
            startActivity(Intent(context, LoginActivity::class.java))
            activity?.finish()
            return
        }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail().build()
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)

        view.findViewById<View>(R.id.btnEdukasi).setOnClickListener {
            requireProfile { parentFragmentManager.beginTransaction().replace(R.id.fragment_container, EdukasiFragment()).addToBackStack(null).commit() }
        }
        view.findViewById<View>(R.id.btnMisi).setOnClickListener {
            requireProfile { parentFragmentManager.beginTransaction().replace(R.id.fragment_container, MisiFragment()).addToBackStack(null).commit() }
        }
        view.findViewById<View>(R.id.btnTantangan).setOnClickListener {
            requireProfile { parentFragmentManager.beginTransaction().replace(R.id.fragment_container, TantanganFragment()).addToBackStack(null).commit() }
        }
        view.findViewById<View>(R.id.btnKuis).setOnClickListener {
            requireProfile { parentFragmentManager.beginTransaction().replace(R.id.fragment_container, QuizUtamaFragment()).addToBackStack(null).commit() }
        }
        view.findViewById<View>(R.id.btnLevelDashboard).setOnClickListener {
            parentFragmentManager.beginTransaction().replace(R.id.fragment_container, LevelFragment()).addToBackStack(null).commit()
        }
        
        view.findViewById<Button>(R.id.btnMulaiKuisJawa).setOnClickListener {
            parentFragmentManager.beginTransaction().replace(R.id.fragment_container, BahasaJawaFragment()).addToBackStack(null).commit()
        }

        val tvGreeting = view.findViewById<TextView>(R.id.tvGreeting)
        val ivProfile = view.findViewById<ImageView>(R.id.ivProfile)
        
        updateUserName(currentUser, tvGreeting, ivProfile)
        tampilkanRekomendasiHarian(view)

        val ctx = context ?: return
        val prefs = ctx.getSharedPreferences("APP", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("sudah_welcome", false)) {
            showWelcomeThenProfil()
            prefs.edit().putBoolean("sudah_welcome", true).apply()
        }
    }

    private fun updateUserName(user: FirebaseUser?, tvGreeting: TextView, ivProfile: ImageView) {
        val rawName = user?.displayName ?: user?.email?.substringBefore("@") ?: "Bumi Lover"
        val nameToShow = rawName.split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.titlecase() } }
        tvGreeting.text = "Halo, $nameToShow! 👋"

        ivProfile.setOnClickListener { profileView ->
            if (!isAdded) return@setOnClickListener
            val inflater = LayoutInflater.from(requireContext())
            val menuView = inflater.inflate(R.layout.layout_profile_menu, null)
            val popupWindow = PopupWindow(menuView, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true)

            menuView.findViewById<TextView>(R.id.menuUserName).text = nameToShow
            menuView.findViewById<View>(R.id.menuPengaturan).setOnClickListener {
                popupWindow.dismiss()
                parentFragmentManager.beginTransaction().replace(R.id.fragment_container, PengaturanFragment()).addToBackStack(null).commit()
            }

            menuView.findViewById<View>(R.id.menuKeluar).setOnClickListener {
                popupWindow.dismiss()
                AlertDialog.Builder(requireContext()).setTitle("Konfirmasi Keluar").setMessage("Apakah Anda yakin ingin keluar?")
                    .setPositiveButton("Ya") { _, _ ->
                        auth.signOut()
                        googleSignInClient.signOut().addOnCompleteListener { 
                            val context = context ?: return@addOnCompleteListener
                            startActivity(Intent(context, LoginActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK })
                            activity?.finish()
                        }
                    }.setNegativeButton("Tidak", null).show()
            }

            popupWindow.elevation = 0f
            popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            popupWindow.showAsDropDown(profileView, -320, 10, Gravity.END)
        }
    }

    private fun loadProgressFirebase() {
        val ctx = context ?: return
        val userId = auth.currentUser?.uid ?: return
        LevelHelper.getCurrentLevel(ctx) { level ->
            if (!isAdded) return@getCurrentLevel
            val theme = LevelVisualHelper.getTheme(level)
            rlLevelBackground.setBackgroundResource(theme.bgDrawableRes)
            ivOrnamen1.setImageResource(theme.iconRes)
            ivOrnamen2.setImageResource(theme.ornamentRes)
            pbProgress.progressTintList = ColorStateList.valueOf(Color.parseColor(theme.progressColorHex))

            val db = FirebaseDatabase.getInstance().reference.child("users").child(userId)
            db.get().addOnSuccessListener { snapshot ->
                if (!isAdded) return@addOnSuccessListener
                val highestInDb = (snapshot.child("highestUnlockedLevel").value as? Long)?.toInt() ?: 1
                val totalPoint = (snapshot.child("totalPoint").value as? Long)?.toInt() ?: 0
                val xp = (snapshot.child("xp").value as? Long)?.toInt() ?: 0

                val levelFromPoint = LevelHelper.calculateUnlockedLevelFromTotalPoint(totalPoint)
                val effectiveHighest = Math.max(highestInDb, levelFromPoint)

                val isNextLevelUnlocked = UnlockLevelHelper.isLevelUnlocked(level + 1, effectiveHighest, totalPoint)
                val isCompleted = level < effectiveHighest || isNextLevelUnlocked

                val targetXP = LevelHelper.getRequiredXpForLevel(level)
                var progressPercent = if (isCompleted) 100 else ((xp.toDouble() / targetXP) * 100).toInt()

                pbProgress.progress = progressPercent.coerceIn(0, 100)
                tvProgress.text = if (isCompleted) "Selesai ✓" else "$xp / $targetXP XP ($progressPercent%)"
                tvLevel.text = "🏅 Level $level ${if (isCompleted) "(Riwayat)" else ""}"
            }
        }
    }

    private fun tampilkanRekomendasiHarian(view: View) {
        val ctx = context ?: return
        val card = view.findViewById<View>(R.id.cardRekomendasi) ?: return
        val tvRekomendasi = view.findViewById<TextView>(R.id.tvRekomendasiHariIni) ?: return
        val userId = auth.currentUser?.uid ?: "guest"
        val sharedPref = ctx.getSharedPreferences("RekomendasiHarian_$userId", Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val userBonusPref = ctx.getSharedPreferences("BONUS_PROGRESS_$userId", Context.MODE_PRIVATE)
        
        val dbBonus = FirebaseDatabase.getInstance().reference.child("bonus_tantangan")
        dbBonus.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return

                if (!snapshot.exists() || snapshot.childrenCount == 0L) {
                    com.faiz.bumiloka.data.BonusChallengeDataSeeder.seedAllBonusChallenges { _, _ ->
                        if (isAdded) tampilkanRekomendasiHarian(view)
                    }
                    return
                }

                val listBonus = mutableListOf<BonusChallengeModel>()
                for (child in snapshot.children) {
                    try {
                        val map = child.value as? Map<*, *> ?: continue
                        val b = BonusChallengeModel(
                            id = child.key ?: "",
                            judul = map["judul"]?.toString() ?: "",
                            deskripsi = map["deskripsi"]?.toString() ?: "",
                            type = map["type"]?.toString() ?: "COMMITMENT",
                            targetDays = (map["targetDays"] as? Long)?.toInt() ?: 1,
                            quizId = map["quizId"]?.toString() ?: "",
                            badgeId = map["badgeId"]?.toString() ?: "",
                            aktif = map["aktif"] as? Boolean ?: true
                        )
                        if (b.aktif) listBonus.add(b)
                    } catch (e: Exception) { Log.e("Home", "Error parse bonus: ${e.message}") }
                }

                // 1. Prioritaskan tantangan yang sedang berjalan (progres > 0 tapi < targetDays) 
                //    DAN belum divalidasi hari ini.
                var terpilih = listBonus.find { b ->
                    b.aktif && userBonusPref.getInt("done_${b.id}", 0) > 0 && 
                    userBonusPref.getInt("done_${b.id}", 0) < b.targetDays &&
                    userBonusPref.getString("last_date_${b.id}", "") != today
                }

                // 2. Jika tidak ada yang sedang berjalan ATAU sudah dikerjakan hari ini,
                //    cek apakah ada tantangan baru yang diset HARI INI dan belum dikerjakan
                if (terpilih == null) {
                    val savedDate = sharedPref.getString("tanggal", "")
                    val savedId = sharedPref.getString("bonus_id", "")
                    if (savedDate == today && !savedId.isNullOrEmpty()) {
                        val previouslySelected = listBonus.find { it.id == savedId }
                        if (previouslySelected != null && previouslySelected.aktif) {
                            val lastDateDone = userBonusPref.getString("last_date_${previouslySelected.id}", "")
                            val doneCount = userBonusPref.getInt("done_${previouslySelected.id}", 0)
                            if (lastDateDone != today && doneCount < previouslySelected.targetDays) {
                                terpilih = previouslySelected
                            }
                        }
                    }
                }

                // 3. Jika masih null (artinya memang belum ada set untuk hari ini, atau pilihan hari ini sudah dikerjakan)
                //    dan KITA BELUM MEMILIH tantangan lain untuk HARI INI:
                val savedDateForChecking = sharedPref.getString("tanggal", "")
                if (terpilih == null && savedDateForChecking != today) {
                    // Cari tantangan baru secara acak dari availableList
                    val availableList = listBonus.filter { b ->
                        if (!b.aktif) return@filter false
                        if (b.type == "QUIZ" && b.badgeId.isNotEmpty() && BadgeHelper.punyaBadge(ctx, b.badgeId)) return@filter false
                        val doneCount = userBonusPref.getInt("done_${b.id}", 0)
                        val lastDate = userBonusPref.getString("last_date_${b.id}", "")
                        if (doneCount >= b.targetDays || lastDate == today) return@filter false
                        true
                    }
                    terpilih = if (availableList.isNotEmpty()) availableList.random() else null
                }

                if (terpilih != null) {
                    card.visibility = View.VISIBLE
                    sharedPref.edit()
                        .putString("tanggal", today)
                        .putString("bonus_id", terpilih.id)
                        .putString("rekomendasi", terpilih.judul)
                        .apply()

                    tvRekomendasi.text = terpilih.judul
                    card.setOnClickListener {
                        if (!isAdded) return@setOnClickListener
                        val fragment = DetailTantanganBonusFragment()
                        val bundle = Bundle().apply {
                            putString("id", terpilih.id)
                            putString("judul", terpilih.judul)
                            putString("deskripsi", terpilih.deskripsi)
                            putString("type", terpilih.type)
                            putInt("targetDays", terpilih.targetDays)
                            putString("quizId", terpilih.quizId)
                            putString("badgeId", terpilih.badgeId)
                        }
                        fragment.arguments = bundle
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragment_container, fragment)
                            .addToBackStack(null)
                            .commit()
                    }
                } else {
                    // Sembunyikan kartu rekomendasi jika tidak ada tantangan yang tersedia/belum dikerjakan hari ini
                    card.visibility = View.GONE
                }
            }
            override fun onCancelled(error: DatabaseError) {
                if (isAdded) card.visibility = View.GONE
            }
        })
    }

    private fun requireProfile(action: () -> Unit) {
        val userId = auth.currentUser?.uid ?: return
        FirebaseDatabase.getInstance().reference.child("users").child(userId).get().addOnSuccessListener { snapshot ->
            if (!isAdded) return@addOnSuccessListener
            if (snapshot.child("isProfileComplete").getValue(Boolean::class.java) == true) action() else showLengkapiProfilDialog()
        }
    }

    private fun showWelcomeThenProfil() {
        if (!isAdded) return
        val inflater = LayoutInflater.from(requireContext())
        val toastView = inflater.inflate(R.layout.toast_welcome, null)
        toastView.findViewById<TextView>(R.id.tvToastMessage).text = "Selamat Datang! 👋"
        Toast(requireContext()).apply { duration = Toast.LENGTH_SHORT; view = toastView; setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 200); show() }
        Handler(Looper.getMainLooper()).postDelayed({ if(isAdded) requireProfile {} }, 1500)
    }

    private fun showLengkapiProfilDialog() {
        if (!isAdded) return
        val inflater = LayoutInflater.from(requireContext())
        val view = inflater.inflate(R.layout.pop_up_profile, null)
        val dialog = AlertDialog.Builder(requireContext()).setView(view).create()
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        view.setOnClickListener { 
            dialog.dismiss()
            parentFragmentManager.beginTransaction().replace(R.id.fragment_container, PengaturanFragment()).addToBackStack(null).commit() 
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mAdView?.destroy()
        activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
    }
}
