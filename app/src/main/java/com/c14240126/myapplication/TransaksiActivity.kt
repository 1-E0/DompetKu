package com.c14240126.myapplication

import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class TransaksiActivity : AppCompatActivity(), AdapterTransaksi.OnAdapterListener {

    private val arAllTransaksi = ArrayList<DcTransaksi>()
    private val arDisplayTransaksi = ArrayList<DcTransaksi>()

    private lateinit var rvTransaksi: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var etSearch: EditText
    private lateinit var spinnerFilter: Spinner
    private lateinit var spinnerSort: Spinner
    private lateinit var adapter: AdapterTransaksi
    private lateinit var sp: SharedPreferences

    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transaksi)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tvTitleTransaksi)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sp = getSharedPreferences("pref_keuangan", MODE_PRIVATE)

        rvTransaksi = findViewById(R.id.rvTransaksi)
        tvEmpty = findViewById(R.id.tvEmptyTransaksi)
        etSearch = findViewById(R.id.etSearchTransaksi)
        spinnerFilter = findViewById(R.id.spinnerFilter)
        spinnerSort = findViewById(R.id.spinnerSort)

        adapter = AdapterTransaksi(arDisplayTransaksi, this)
        rvTransaksi.layoutManager = LinearLayoutManager(this)
        rvTransaksi.adapter = adapter

        setupSpinners()
        muatDataTransaksi()

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterDanSort()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupSpinners() {
        val filterOptions = arrayOf("Semua", "Pemasukan", "Pengeluaran")
        val filterAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, filterOptions)
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFilter.adapter = filterAdapter
        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterDanSort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val sortOptions = arrayOf("Terbaru", "Terlama", "Jumlah Terbesar", "Jumlah Terkecil")
        val sortAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, sortOptions)
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSort.adapter = sortAdapter
        spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterDanSort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun muatDataTransaksi() {
        arAllTransaksi.clear()

        // Muat Pemasukan
        val jsonIncome = sp.getString("spPemasukan", null)
        if (jsonIncome != null) {
            val type = object : TypeToken<ArrayList<DcTransaksi>>() {}.type
            val listIncome: ArrayList<DcTransaksi> = gson.fromJson(jsonIncome, type)
            arAllTransaksi.addAll(listIncome)
        }

        // Muat Pengeluaran
        val jsonExpense = sp.getString("spPengeluaran", null)
        if (jsonExpense != null) {
            val type = object : TypeToken<ArrayList<DcTransaksi>>() {}.type
            val listExpense: ArrayList<DcTransaksi> = gson.fromJson(jsonExpense, type)
            arAllTransaksi.addAll(listExpense)
        }

        filterDanSort()
    }

    private fun filterDanSort() {
        arDisplayTransaksi.clear()
        val keyword = etSearch.text.toString().trim().lowercase()
        val filterType = spinnerFilter.selectedItem?.toString() ?: "Semua"
        val sortType = spinnerSort.selectedItem?.toString() ?: "Terbaru"

        // Filter
        for (item in arAllTransaksi) {
            val matchFilter = when (filterType) {
                "Pemasukan" -> item.jenis == "Pemasukan"
                "Pengeluaran" -> item.jenis == "Pengeluaran"
                else -> true
            }

            val matchSearch = keyword.isEmpty() ||
                    item.kategori.lowercase().contains(keyword) ||
                    item.keterangan.lowercase().contains(keyword) ||
                    item.jumlah.toString().contains(keyword)

            if (matchFilter && matchSearch) {
                arDisplayTransaksi.add(item)
            }
        }

        // Sorting
        when (sortType) {
            "Terbesar" -> arDisplayTransaksi.sortByDescending { it.jumlah }
            "Jumlah Terkecil" -> arDisplayTransaksi.sortBy { it.jumlah }
            "Terlama" -> {
                // Sederhana berdasarkan urutan masuk atau tanggal string
            }
            else -> {
                // Default / Terbaru (bisa dibalik atau sesuai urutan)
            }
        }

        adapter.notifyDataSetChanged()
        tvEmpty.isVisible = arDisplayTransaksi.isEmpty()
    }

    override fun onEdit(position: Int) {
        val item = arDisplayTransaksi[position]
        // Cari posisi asli di list utama
        tampilkanDialogUbah(item)
    }

    private fun tampilkanDialogUbah(itemToEdit: DcTransaksi) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_transaksi, null)
        val etJumlah = dialogView.findViewById<EditText>(R.id.etJumlahTransaksi)
        val spinnerKategori = dialogView.findViewById<Spinner>(R.id.spinnerKategori)
        val etTanggal = dialogView.findViewById<EditText>(R.id.etTanggalTransaksi)
        val etKeterangan = dialogView.findViewById<EditText>(R.id.etKeteranganTransaksi)

        // Sembunyikan spinner kategori di dialog edit sederhana atau isi dengan kategori sesuai jenis
        val kategoriList = ArrayList<String>()
        kategoriList.add(itemToEdit.kategori)
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, kategoriList)
        spinnerKategori.adapter = spinnerAdapter

        etJumlah.setText(itemToEdit.jumlah.toString())
        etTanggal.setText(itemToEdit.tanggal)
        etKeterangan.setText(itemToEdit.keterangan)

        AlertDialog.Builder(this)
            .setTitle("Ubah Transaksi (${itemToEdit.jenis})")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val strJumlah = etJumlah.text.toString().trim()
                val tanggal = etTanggal.text.toString().trim()
                val keterangan = etKeterangan.text.toString().trim()

                if (strJumlah.isNotEmpty() && tanggal.isNotEmpty()) {
                    val jumlahBaru = strJumlah.toDoubleOrNull() ?: 0.0
                    itemToEdit.jumlah = jumlahBaru
                    itemToEdit.tanggal = tanggal
                    itemToEdit.keterangan = keterangan

                    simpanPerubahanKeSP(itemToEdit.jenis)
                    muatDataTransaksi()
                } else {
                    Toast.makeText(this, "Mohon lengkapi data!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun simpanPerubahanKeSP(jenis: String) {
        if (jenis == "Pemasukan") {
            val listIncome = arAllTransaksi.filter { it.jenis == "Pemasukan" }
            val json = gson.toJson(listIncome)
            sp.edit().putString("spPemasukan", json).apply()
        } else {
            val listExpense = arAllTransaksi.filter { it.jenis == "Pengeluaran" }
            val json = gson.toJson(listExpense)
            sp.edit().putString("spPengeluaran", json).apply()
        }
    }

    override fun onDelete(position: Int) {
        val item = arDisplayTransaksi[position]
        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage("Apakah Anda yakin ingin menghapus transaksi ini?")
            .setPositiveButton("Ya") { _, _ ->
                arAllTransaksi.remove(item)
                simpanPerubahanKeSP(item.jenis)
                muatDataTransaksi()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}
