package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class DashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupStats()
        setupNavigation()
    }

    private fun setupStats() {
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        findViewById<TextView>(R.id.tvStatTransaksi).text = "24"
        findViewById<TextView>(R.id.tvStatOmzet).text = formatter.format(2500000.0)
        findViewById<TextView>(R.id.tvStatKeuntungan).text = formatter.format(450000.0)
        findViewById<TextView>(R.id.tvStatStokMenipis).text = "3 Produk"
    }

    private fun setupNavigation() {
        findViewById<View>(R.id.btnKasirCard).setOnClickListener {
            startActivity(Intent(this, KasirActivity::class.java))
        }
        findViewById<View>(R.id.btnBarangCard).setOnClickListener {
            startActivity(Intent(this, BarangActivity::class.java))
        }
        findViewById<View>(R.id.btnSupplierCard).setOnClickListener {
            startActivity(Intent(this, SupplierActivity::class.java))
        }
        findViewById<View>(R.id.btnStokMasukCard).setOnClickListener {
            startActivity(Intent(this, StockPurchaseActivity::class.java))
        }
        findViewById<View>(R.id.btnHutangCard).setOnClickListener {
            startActivity(Intent(this, HutangActivity::class.java))
        }
        findViewById<View>(R.id.btnRiwayatCard).setOnClickListener {
            startActivity(Intent(this, RiwayatActivity::class.java))
        }
        findViewById<View>(R.id.btnKeuanganCard).setOnClickListener {
            startActivity(Intent(this, KeuanganActivity::class.java))
        }
        findViewById<View>(R.id.btnBackupCard).setOnClickListener {
            startActivity(Intent(this, BackupActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keluar Aplikasi")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya, Keluar") { _, _ ->
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}
