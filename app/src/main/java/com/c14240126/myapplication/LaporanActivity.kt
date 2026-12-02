package com.c14240126.myapplication

import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.NumberFormat
import java.util.Locale

class LaporanActivity : AppCompatActivity() {

    private lateinit var spinnerBulan: Spinner
    private lateinit var spinnerTahun: Spinner
    private lateinit var tvPemasukan: TextView
    private lateinit var tvPengeluaran: TextView
    private lateinit var tvSaldo: TextView
    private lateinit var rvTransaksi: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var sp: SharedPreferences

    private val arAllTransaksi = ArrayList<DcTransaksi>()
    private val arFilteredTransaksi = ArrayList<DcTransaksi>()
    private lateinit var adapter: AdapterTransaksi
    private val gson = Gson()

    private val listBulan = arrayOf(
        "01 - Januari", "02 - Februari", "03 - Maret", "04 - April",
        "05 - Mei", "06 - Juni", "07 - Juli", "08 - Agustus",
        "09 - September", "10 - Oktober", "11 - November", "12 - Desember"
    )

    private val listTahun = arrayOf("2024", "2025", "2026", "2027", "2028")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_laporan)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tvTitleLaporan)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sp = getSharedPreferences("pref_keuangan", MODE_PRIVATE)

        spinnerBulan = findViewById(R.id.spinnerBulan)
        spinnerTahun = findViewById(R.id.spinnerTahun)
        tvPemasukan = findViewById(R.id.tvLaporanPemasukan)
        tvPengeluaran = findViewById(R.id.tvLaporanPengeluaran)
        tvSaldo = findViewById(R.id.tvLaporanSaldo)
        rvTransaksi = findViewById(R.id.rvLaporanTransaksi)
        tvEmpty = findViewById(R.id.tvEmptyLaporan)

        adapter = AdapterTransaksi(arFilteredTransaksi, object : AdapterTransaksi.OnAdapterListener {
            override fun onEdit(position: Int) {}
            override fun onDelete(position: Int) {}
        })
        rvTransaksi.layoutManager = LinearLayoutManager(this)
        rvTransaksi.adapter = adapter

        setupSpinners()
        muatSemuaTransaksi()
    }

    private fun setupSpinners() {
        val adapterBulan = ArrayAdapter(this, android.R.layout.simple_spinner_item, listBulan)
        adapterBulan.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerBulan.adapter = adapterBulan

        val adapterTahun = ArrayAdapter(this, android.R.layout.simple_spinner_item, listTahun)
        adapterTahun.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTahun.adapter = adapterTahun

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                hitungDanTampilkanLaporan()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerBulan.onItemSelectedListener = listener
        spinnerTahun.onItemSelectedListener = listener
    }

    private fun muatSemuaTransaksi() {
        arAllTransaksi.clear()

        val jsonIncome = sp.getString("spPemasukan", null)
        if (jsonIncome != null) {
            val type = object : TypeToken<ArrayList<DcTransaksi>>() {}.type
            val listIncome: ArrayList<DcTransaksi> = gson.fromJson(jsonIncome, type)
            arAllTransaksi.addAll(listIncome)
        }

        val jsonExpense = sp.getString("spPengeluaran", null)
        if (jsonExpense != null) {
            val type = object : TypeToken<ArrayList<DcTransaksi>>() {}.type
            val listExpense: ArrayList<DcTransaksi> = gson.fromJson(jsonExpense, type)
            arAllTransaksi.addAll(listExpense)
        }

        hitungDanTampilkanLaporan()
    }

    private fun hitungDanTampilkanLaporan() {
        arFilteredTransaksi.clear()

        val selectedBulanIndex = spinnerBulan.selectedItemPosition + 1
        val selectedBulanStr = if (selectedBulanIndex < 10) "0$selectedBulanIndex" else "$selectedBulanIndex"
        val selectedTahunStr = spinnerTahun.selectedItem?.toString() ?: "2026"

        var totalPemasukan = 0.0
        var totalPengeluaran = 0.0

        for (item in arAllTransaksi) {
            val parts = item.tanggal.split("/")
            if (parts.size == 3) {
                val bulanTransaksi = parts[1]
                val tahunTransaksi = parts[2]

                if (bulanTransaksi == selectedBulanStr && tahunTransaksi == selectedTahunStr) {
                    arFilteredTransaksi.add(item)
                    if (item.jenis == "Pemasukan") {
                        totalPemasukan += item.jumlah
                    } else if (item.jenis == "Pengeluaran") {
                        totalPengeluaran += item.jumlah
                    }
                }
            }
        }

        val saldoBulan = totalPemasukan - totalPengeluaran

        val localeID = Locale.forLanguageTag("id-ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)

        tvPemasukan.text = formatRupiah.format(totalPemasukan)
        tvPengeluaran.text = formatRupiah.format(totalPengeluaran)
        tvSaldo.text = formatRupiah.format(saldoBulan)

        adapter.notifyDataSetChanged()
        tvEmpty.isVisible = arFilteredTransaksi.isEmpty()
    }
}
