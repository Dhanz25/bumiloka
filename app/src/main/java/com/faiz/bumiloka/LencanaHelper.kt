package com.faiz.bumiloka

import android.content.Context

object LencanaHelper {

    fun tambahLencana(context: Context, namaLencana: String) {
        BadgeHelper.tambahBadge(context, namaLencana, showPopup = true)
    }

    fun tambahLencana(namaLencana: String) {
        val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = com.google.firebase.database.FirebaseDatabase.getInstance().reference
            .child("users").child(userId)

        db.child("lencana").child(namaLencana).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) return@addOnSuccessListener
            db.child("lencana").child(namaLencana).setValue(true)
            db.child("badges_earned").child(namaLencana).setValue(true)
        }
    }
}
