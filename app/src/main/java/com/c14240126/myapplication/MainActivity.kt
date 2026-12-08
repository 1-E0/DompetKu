package com.c14240126.myapplication

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvSaldo: TextView
    private lateinit var tvPemasukan: TextView
    private lateinit var tvPengeluaran: TextView
    private lateinit var btnKategori: Button
    private lateinit var btnIncome: Button
    private lateinit var btnExpense: Button
    private lateinit var btnTransaksi: Button
    private lateinit var btnLaporan: Button
    private lateinit var btnLogout: Button
    private lateinit var sp: SharedPreferences

    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sp = getSharedPreferences("pref_keuangan", MODE_PRIVATE)

        tvSaldo = findViewById(R.id.tvSaldoDashboard)
        tvPemasukan = findViewById(R.id.tvPemasukanDashboard)
        tvPengeluaran = findViewById(R.id.tvPengeluaranDashboard)
        btnKategori = findViewById(R.id.btnMenuKategori)
        btnIncome = findViewById(R.id.btnMenuIncome)
        btnExpense = findViewById(R.id.btnMenuExpense)
        btnTransaksi = findViewById(R.id.btnMenuTransaksi)
        btnLaporan = findViewById(R.id.btnMenuLaporan)
        btnLogout = findViewById(R.id.btnMenuLogout)

        btnKategori.setOnClickListener {
            startActivity(Intent(this, KategoriActivity::class.java))
        }

        btnIncome.setOnClickListener {
            startActivity(Intent(this, IncomeActivity::class.java))
        }

        btnExpense.setOnClickListener {
            startActivity(Intent(this, ExpenseActivity::class.java))
        }

        btnTransaksi.setOnClickListener {
            startActivity(Intent(this, TransaksiActivity::class.java))
        }

        btnLaporan.setOnClickListener {
            startActivity(Intent(this, LaporanActivity::class.java))
        }

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        hitungRingkasanKeuangan()
    }

    private fun hitungRingkasanKeuangan() {
        var totalPemasukan = 0.0
        var totalPengeluaran = 0.0

        // Hitung total pemasukan
        val jsonIncome = sp.getString("spPemasukan", null)
        if (jsonIncome != null) {
            val type = object : TypeToken<ArrayList<DcTransaksi>>() {}.type
            val listIncome: ArrayList<DcTransaksi> = gson.fromJson(jsonIncome, type)
            for (item in listIncome) {
                totalPemasukan += item.jumlah
            }
        }


        val jsonExpense = sp.getString("spPengeluaran", null)
        if (jsonExpense != null) {
            val type = object : TypeToken<ArrayList<DcTransaksi>>() {}.type
            val listExpense: ArrayList<DcTransaksi> = gson.fromJson(jsonExpense, type)
            for (item in listExpense) {
                totalPengeluaran += item.jumlah
            }
        }

        val saldo = totalPemasukan - totalPengeluaran

        val localeID = Locale.forLanguageTag("id-ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)

        tvSaldo.text = formatRupiah.format(saldo)
        tvPemasukan.text = formatRupiah.format(totalPemasukan)
        tvPengeluaran.text = formatRupiah.format(totalPengeluaran)
    }
}
