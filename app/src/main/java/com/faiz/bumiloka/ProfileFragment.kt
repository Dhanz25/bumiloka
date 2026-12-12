package com.faiz.bumiloka

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.faiz.bumiloka.model.Badge
import com.faiz.bumiloka.ui.login.LoginActivity
import com.faiz.bumiloka.ui.notification.NotificationViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale

class ProfileFragment : Fragment() {
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private val notificationViewModel: NotificationViewModel by viewModels()

    // Class properties to avoid unresolved references
    private lateinit var rlProfileBackground: RelativeLayout
    private lateinit var ivOrnamenProfile1: ImageView
    private lateinit var ivOrnamenProfile2: ImageView
    private lateinit var ivOrnamenProfile3: ImageView
    private lateinit var containerEarnedBadges: LinearLayout
    private lateinit var tvEmptyBadges: TextView
    private lateinit var scrollBadges: View
    
    private lateinit var tvProfileName: TextView
    private lateinit var tvGelarUser: TextView
    private lateinit var tvTotalPoinBanner: TextView
    private lateinit var tvTotalPoinGrid: TextView
    private lateinit var tvTotalMisi: TextView
    private lateinit var tvTotalLencana: TextView
    
    private lateinit var btnPengaturan: LinearLayout
    private lateinit var btnBantuan: LinearLayout
    private lateinit var btnNotifikasi: LinearLayout
    private lateinit var btnLogout: LinearLayout
    private lateinit var tvNotificationBadge: TextView

    private var userRef: DatabaseReference? = null
    private var userListener: ValueEventListener? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onResume() {
        super.onResume()
        requireActivity().findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail().build()
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)

        // Bind all views carefully
        tvProfileName = view.findViewById(R.id.tvProfileName)
        tvGelarUser = view.findViewById(R.id.tvGelarUser)
        tvTotalPoinBanner = view.findViewById(R.id.tvTotalPoinBanner)
        tvTotalPoinGrid = view.findViewById(R.id.tvTotalPoinGrid)
        tvTotalMisi = view.findViewById(R.id.tvTotalMisi)
        tvTotalLencana = view.findViewById(R.id.tvTotalLencana)
        
        btnPengaturan = view.findViewById(R.id.btnPengaturan)
        btnBantuan = view.findViewById(R.id.btnBantuan)
        btnNotifikasi = view.findViewById(R.id.btnNotifikasi)
        btnLogout = view.findViewById(R.id.btnLogout)
        tvNotificationBadge = view.findViewById(R.id.tvNotificationBadge)
        
        containerEarnedBadges = view.findViewById(R.id.containerEarnedBadges)
        tvEmptyBadges = view.findViewById(R.id.tvEmptyBadges)
        scrollBadges = view.findViewById(R.id.scrollBadges)
        rlProfileBackground = view.findViewById(R.id.rlProfileBackground)
        ivOrnamenProfile1 = view.findViewById(R.id.ivOrnamenProfile1)
        ivOrnamenProfile2 = view.findViewById(R.id.ivOrnamenProfile2)
        ivOrnamenProfile3 = view.findViewById(R.id.ivOrnamenProfile3)

        // Navigation
        view.findViewById<View>(R.id.btnStatLencana).setOnClickListener { 
            parentFragmentManager.beginTransaction().replace(R.id.fragment_container, LencanaFragment()).addToBackStack(null).commit() 
        }
        view.findViewById<View>(R.id.btnStatMisi).setOnClickListener { 
            parentFragmentManager.beginTransaction().replace(R.id.fragment_container, MisiFragment()).addToBackStack(null).commit() 
        }
        
        btnPengaturan.setOnClickListener { parentFragmentManager.beginTransaction().replace(R.id.fragment_container, PengaturanFragment()).addToBackStack(null).commit() }
        btnBantuan.setOnClickListener { parentFragmentManager.beginTransaction().replace(R.id.fragment_container, bantuan_dukungan()).addToBackStack(null).commit() }
        btnNotifikasi.setOnClickListener { parentFragmentManager.beginTransaction().replace(R.id.fragment_container, NotificationFragment()).addToBackStack(null).commit() }

        currentUser?.let { user ->
            val rawName = user.displayName ?: user.email?.substringBefore("@") ?: "Bumi Lover"
            tvProfileName.text = rawName.split(" ").joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            }
            startRealtimeUpdates(user.uid)
        }

        // Notification Observer
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                notificationViewModel.unreadCount.collectLatest { count ->
                    tvNotificationBadge.visibility = if (count > 0) View.VISIBLE else View.GONE
                    tvNotificationBadge.text = count.toString()
                }
            }
        }

        btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle("Keluar").setMessage("Yakin ingin keluar?").setPositiveButton("Ya") { _, _ ->
                auth.signOut()
                googleSignInClient.signOut().addOnCompleteListener {
                    startActivity(Intent(requireContext(), LoginActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK })
                    activity?.finish()
                }
            }.setNegativeButton("Tidak", null).show()
        }
    }

    private fun startRealtimeUpdates(userId: String) {
        userRef = FirebaseDatabase.getInstance().reference.child("users").child(userId)
        userListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return
                
                val currentLevel = (snapshot.child("level").value as? Long)?.toInt() ?: 1
                val totalPoint = (snapshot.child("totalPoint").value as? Long)?.toInt() ?: 0
                
                // 1. Kalkulasi akumulasi Misi Selesai lintas level (dari progress_sync, riwayat, dan SharedPreferences)
                var calculatedMisi = 0
                val syncNode = snapshot.child("progress_sync")
                
                // Cek semua misi di semua level yang tersimpan di progress_sync Firebase
                syncNode.children.forEach { child ->
                    val key = child.key ?: ""
                    if (key.startsWith("MISI_") && key.endsWith("_selesai")) {
                        val valObj = child.value
                        if (valObj == true || valObj == 1L || valObj == 1) {
                            calculatedMisi++
                        }
                    }
                }
                
                // Cek juga dari SharedPreferences lokal (sebagai jaminan terbaru jika Firebase belum sinkron penuh)
                var localMisiCount = 0
                for (lvl in 1..3) {
                    val misiPref = requireContext().getSharedPreferences("MISI_${auth.currentUser?.uid}_LEVEL_$lvl", android.content.Context.MODE_PRIVATE)
                    if (misiPref.getBoolean("misi1_selesai", false)) localMisiCount++
                    if (misiPref.getBoolean("misi2_selesai", false)) localMisiCount++
                    if (misiPref.getBoolean("misi3_selesai", false)) localMisiCount++
                }

                // Hindari perhitungan ganda, ambil yang terbesar antara Firebase Progress Sync dan SharedPreferences lokal
                calculatedMisi = maxOf(calculatedMisi, localMisiCount)
                
                val historyCount = (snapshot.child("misiTercapai").value as? Long)?.toInt() ?: 0
                // Sinkronisasikan secara paksa ke nilai paling masuk akal:
                // Jika history (hasil dari tambahMisiSelesai) entah kenapa lebih rendah dari 
                // akumulasi real SharedPreferences, paksa tampilkan angka aslinya.
                val totalMisi = maxOf(calculatedMisi, historyCount)
                
                // Jika data lokal lebih baru atau lebih akurat daripada history, perbaiki data di Firebase secara diam-diam.
                if (calculatedMisi > historyCount) {
                    auth.currentUser?.uid?.let { uid ->
                        FirebaseDatabase.getInstance().reference.child("users").child(uid).child("misiTercapai").setValue(calculatedMisi)
                    }
                }

                // 2. Collect Unique Badge IDs
                val ownedIds = mutableSetOf<String>()
                snapshot.child("badges_earned").children.forEach { it.key?.let { key -> ownedIds.add(key) } }
                snapshot.child("lencana").children.forEach { it.key?.let { key -> ownedIds.add(key) } }

                // 3. Update UI Stats
                tvGelarUser.text = "📍 ${getLevelTitle(currentLevel)}"
                tvTotalPoinBanner.text = totalPoint.toString()
                tvTotalPoinGrid.text = totalPoint.toString()
                tvTotalMisi.text = totalMisi.toString()

                // Hitung jumlah lencana yang valid (benar-benar didapatkan & ada di database /badges)
                FirebaseDatabase.getInstance().reference.child("badges")
                    .addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(badgeSnapshot: DataSnapshot) {
                            if (!isAdded) return
                            val validOwnedCount = ownedIds.count { id -> badgeSnapshot.hasChild(id) }
                            tvTotalLencana.text = validOwnedCount.toString()
                        }
                        override fun onCancelled(error: DatabaseError) {
                            if (isAdded) tvTotalLencana.text = ownedIds.size.toString()
                        }
                    })

                updateProfileTheme(currentLevel)
                renderEarnedBadgesHorizontal(ownedIds.toList())
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        BadgeHelper.syncBadges(requireContext())
        userRef?.addValueEventListener(userListener!!)
    }

    private fun renderEarnedBadgesHorizontal(ownedIds: List<String>) {
        if (!isAdded) return
        containerEarnedBadges.removeAllViews()
        
        if (ownedIds.isEmpty()) {
            scrollBadges.visibility = View.GONE
            tvEmptyBadges.visibility = View.VISIBLE
            return
        }

        // Fetch real metadata strictly from /badges database
        FirebaseDatabase.getInstance().reference.child("badges")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!isAdded) return
                    val badgeMap = mutableMapOf<String, Badge>()
                    snapshot.children.forEach { child ->
                        val b = child.getValue(Badge::class.java) ?: return@forEach
                        b.id = child.key ?: ""
                        badgeMap[b.id] = b
                    }

                    containerEarnedBadges.removeAllViews()
                    val validOwnedBadges = ownedIds.mapNotNull { badgeMap[it] }

                    if (validOwnedBadges.isEmpty()) {
                        scrollBadges.visibility = View.GONE
                        tvEmptyBadges.visibility = View.VISIBLE
                    } else {
                        scrollBadges.visibility = View.VISIBLE
                        tvEmptyBadges.visibility = View.GONE
                        validOwnedBadges.forEach { badge ->
                            addBadgeToContainer(badge)
                        }
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun addBadgeToContainer(badge: Badge) {
        val badgeView = layoutInflater.inflate(R.layout.item_badge_profile_compact, containerEarnedBadges, false)
        val ivBadge = badgeView.findViewById<ImageView>(R.id.ivBadgeIcon)
        val tvName = badgeView.findViewById<TextView>(R.id.tvBadgeName)

        tvName.text = badge.nama
        BadgeVisualHelper.renderBadge(ivBadge, badge.nama, badge.level)

        badgeView.setOnClickListener {
            val d = if (badge.deskripsi.isEmpty()) "Lencana spesial BumiLoka" else badge.deskripsi
            Toast.makeText(requireContext(), "${badge.nama}: $d", Toast.LENGTH_SHORT).show()
        }
        containerEarnedBadges.addView(badgeView)
    }

    private fun updateProfileTheme(level: Int) {
        if (!isAdded) return
        val theme = LevelVisualHelper.getTheme(level)
        rlProfileBackground.setBackgroundResource(theme.bgDrawableRes)
        ivOrnamenProfile1.setImageResource(theme.iconRes)
        ivOrnamenProfile2.setImageResource(theme.ornamentRes)
        ivOrnamenProfile3.setImageResource(theme.iconRes)
    }

    private fun getLevelTitle(level: Int): String {
        return LevelHelper.getLevelTitle(level)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        userListener?.let { userRef?.removeEventListener(it) }
        requireActivity().findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
    }
}
