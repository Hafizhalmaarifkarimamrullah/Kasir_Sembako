package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        db = AppDatabase.getInstance(this)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupNavigation()
    }

    override fun onResume() {
        super.onResume()
        loadStats()
    }

    private fun loadStats() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis

        lifecycleScope.launch {
            val transactionCount = withContext(Dispatchers.IO) {
                db.transactionDao().getTransactionCount(startOfDay, endOfDay) ?: 0
            }
            val revenue = withContext(Dispatchers.IO) {
                db.transactionDao().getTotalRevenue(startOfDay, endOfDay) ?: 0.0
            }
            val profit = withContext(Dispatchers.IO) {
                db.transactionDao().getTotalProfit(startOfDay, endOfDay) ?: 0.0
            }
            val lowStockCount = withContext(Dispatchers.IO) {
                db.productDao().getLowStockCount(5)
            }

            updateUI(transactionCount, revenue, profit, lowStockCount)
        }
    }

    private fun updateUI(count: Int, revenue: Double, profit: Double, lowStock: Int) {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        
        findViewById<TextView>(R.id.tvStatTransaksi).text = count.toString()
        findViewById<TextView>(R.id.tvStatOmzet).text = formatter.format(revenue)
        findViewById<TextView>(R.id.tvStatKeuntungan).text = formatter.format(profit)
        findViewById<TextView>(R.id.tvStatStokMenipis).text = "$lowStock Produk"
        
        findViewById<View>(R.id.cardStockAlert).visibility = if (lowStock > 0) View.VISIBLE else View.GONE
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
