package com.faiz.bumiloka

import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AktivitasFragment : Fragment(R.layout.fragment_aktivitas) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmpty: View
    private lateinit var adapter: AktivitasAdapter

    private val displayList = mutableListOf<AktivitasItem>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ Terapkan insets pada root view agar konsisten dengan menu lainnya
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        // ✅ Tampilkan Bottom Navigation
        requireActivity().findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE

        recyclerView = view.findViewById(R.id.recyclerAktivitas)
        layoutEmpty = view.findViewById(R.id.layoutEmpty)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = AktivitasAdapter(displayList)
        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        // ✅ Tampilkan Bottom Navigation saat kembali ke fragment ini
        requireActivity().findViewById<View>(R.id.bottom_navigation)?.visibility = View.VISIBLE
        loadData()
        AktivitasManager.syncFromFirebase(requireContext()) {
            if (isAdded) {
                loadData()
            }
        }
    }

    private fun loadData() {
        if (!isAdded) return
        val data = AktivitasManager.getAktivitas(requireContext())
            .sortedByDescending { it.timestamp }

        displayList.clear()

        var lastHeader = ""

        for (item in data) {
            val label = getHariLabel(item.timestamp)

            if (label != lastHeader) {
                displayList.add(AktivitasItem.Header(label))
                lastHeader = label
            }

            displayList.add(AktivitasItem.Item(item))
        }

        if (displayList.isEmpty()) {
            layoutEmpty.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            layoutEmpty.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }

        adapter.notifyDataSetChanged()
    }

    private fun getHariLabel(timestamp: Long): String {
        val nowCal = Calendar.getInstance()
        val itemCal = Calendar.getInstance().apply { timeInMillis = timestamp }

        val isToday = nowCal.get(Calendar.YEAR) == itemCal.get(Calendar.YEAR) &&
            nowCal.get(Calendar.DAY_OF_YEAR) == itemCal.get(Calendar.DAY_OF_YEAR)

        if (isToday) return "Hari Ini"

        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val isYesterday = yesterdayCal.get(Calendar.YEAR) == itemCal.get(Calendar.YEAR) &&
            yesterdayCal.get(Calendar.DAY_OF_YEAR) == itemCal.get(Calendar.DAY_OF_YEAR)

        if (isYesterday) return "Kemarin"

        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        return sdf.format(Date(timestamp))
    }
}
