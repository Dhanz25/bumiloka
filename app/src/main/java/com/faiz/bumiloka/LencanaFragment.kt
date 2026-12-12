package com.faiz.bumiloka

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.faiz.bumiloka.adapters.UserBadgeAdapter
import com.faiz.bumiloka.model.Badge
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class LencanaFragment : Fragment(R.layout.fragment_lencana) {

    private lateinit var rvLencana: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmptyLencana: TextView
    private lateinit var adapter: UserBadgeAdapter
    private val badgeList = mutableListOf<Badge>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Menangani status bar agar tidak menutupi toolbar
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        rvLencana = view.findViewById(R.id.rvLencana)
        progressBar = view.findViewById(R.id.progressBar)
        tvEmptyLencana = view.findViewById(R.id.tvEmptyLencana)

        toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        rvLencana.layoutManager = GridLayoutManager(requireContext(), 3)
        adapter = UserBadgeAdapter(badgeList)
        rvLencana.adapter = adapter

        fetchBadges()
    }

    private fun fetchBadges() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId.isNullOrEmpty()) {
            progressBar.visibility = View.GONE
            tvEmptyLencana.visibility = View.VISIBLE
            return
        }

        progressBar.visibility = View.VISIBLE
        tvEmptyLencana.visibility = View.GONE

        val ctx = context ?: return

        // Sync badges to ensure local preferences match Firebase and clean any spurious auto-grant data
        BadgeHelper.syncBadges(ctx) {
            if (!isAdded) return@syncBadges

            val db = FirebaseDatabase.getInstance().reference

            db.child("badges")
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(badgeSnapshot: DataSnapshot) {
                        if (!isAdded) return
                        progressBar.visibility = View.GONE
                        badgeList.clear()

                        if (badgeSnapshot.exists()) {
                            for (child in badgeSnapshot.children) {
                                val key = child.key ?: ""
                                val nama = child.child("nama").value?.toString() ?: ""
                                val isOwned = BadgeHelper.punyaBadge(ctx, key, nama)

                                if (isOwned) {
                                    child.getValue(Badge::class.java)?.let { badge ->
                                        badge.id = key
                                        badgeList.add(badge)
                                    }
                                }
                            }
                        }

                        badgeList.sortBy { it.level }
                        adapter.notifyDataSetChanged()

                        tvEmptyLencana.visibility = if (badgeList.isEmpty()) View.VISIBLE else View.GONE
                    }

                    override fun onCancelled(error: DatabaseError) {
                        if (isAdded) progressBar.visibility = View.GONE
                    }
                })
        }
    }
}
