package com.faiz.bumiloka

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class TipsFragment : Fragment(R.layout.fragment_tips) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        requireActivity().findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE

        updateTipsState(view)
        fetchTipsFromFirebase(view)
    }

    private fun updateTipsState(view: View) {
        if (!isAdded) return
        val ctx = context ?: return

        val tips1 = TantanganStatusHelper.isLevelTipsUnlocked(ctx, 1)
        val tips2 = TantanganStatusHelper.isLevelTipsUnlocked(ctx, 2)
        val tips3 = TantanganStatusHelper.isLevelTipsUnlocked(ctx, 3)

        val layoutEmpty = view.findViewById<View>(R.id.layoutEmpty)
        val layoutContent = view.findViewById<View>(R.id.layoutContent)

        val card1 = view.findViewById<View>(R.id.cardTips1)
        val card2 = view.findViewById<View>(R.id.cardTips2)
        val card3 = view.findViewById<View>(R.id.cardTips3)

        if (!tips1 && !tips2 && !tips3) {
            layoutEmpty?.visibility = View.VISIBLE
            layoutContent?.visibility = View.GONE
        } else {
            layoutEmpty?.visibility = View.GONE
            layoutContent?.visibility = View.VISIBLE
        }

        card1?.visibility = if (tips1) View.VISIBLE else View.GONE
        card2?.visibility = if (tips2) View.VISIBLE else View.GONE
        card3?.visibility = if (tips3) View.VISIBLE else View.GONE

        card1?.setOnClickListener {
            if (!isAdded) return@setOnClickListener
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TipsDetailFragment.newInstance("Peduli Lingkungan", "1"))
                .addToBackStack(null)
                .commit()
        }

        card2?.setOnClickListener {
            if (!isAdded) return@setOnClickListener
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TipsDetailFragment.newInstance("Pengelolaan Sampah", "2"))
                .addToBackStack(null)
                .commit()
        }

        card3?.setOnClickListener {
            if (!isAdded) return@setOnClickListener
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TipsDetailFragment.newInstance("Menghemat Air", "3"))
                .addToBackStack(null)
                .commit()
        }
    }

    private fun fetchTipsFromFirebase(view: View) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val ctx = context ?: return

        FirebaseDatabase.getInstance().reference.child("users").child(userId).child("TIPS")
            .get().addOnSuccessListener { snapshot ->
                if (!isAdded) return@addOnSuccessListener
                val globalPref = ctx.getSharedPreferences("KUIS_$userId", Context.MODE_PRIVATE).edit()
                var updated = false

                snapshot.children.forEach { child ->
                    val key = child.key ?: return@forEach
                    val value = child.value as? Boolean ?: false
                    if (value) {
                        globalPref.putBoolean(key, true)
                        updated = true
                    }
                }
                if (updated) {
                    globalPref.apply()
                    updateTipsState(view)
                }
            }
    }

    override fun onResume() {
        super.onResume()
        requireActivity().findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE
        view?.let { updateTipsState(it) }
    }
}
