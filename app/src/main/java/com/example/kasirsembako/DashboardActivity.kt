package com.example.kasirsembako

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.kasirsembako.databinding.ActivityDashboardBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getInstance(this)
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupNavigation()
    }

    override fun onResume() {
        super.onResume()
        loadStats()
        updateWelcomeMessage()
    }

    private fun updateWelcomeMessage() {
        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val username = prefs.getString("username", "Owner Toko")
        binding.tvOwnerName.text = "$username 👋"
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
        
        binding.tvStatTransaksi.text = count.toString()
        binding.tvStatOmzet.text = formatter.format(revenue)
        binding.tvStatKeuntungan.text = formatter.format(profit)
        binding.tvStatStokMenipis.text = "$lowStock Produk"
        
        binding.cardStockAlert.visibility = if (lowStock > 0) View.VISIBLE else View.GONE
    }

    private fun setupNavigation() {
        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.btnSettingsCard.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnKasirCard.setOnClickListener {
            startActivity(Intent(this, KasirActivity::class.java))
        }
        binding.btnBarangCard.setOnClickListener {
            startActivity(Intent(this, BarangActivity::class.java))
        }
        binding.btnCategoryCard.setOnClickListener {
            startActivity(Intent(this, CategoryActivity::class.java))
        }
        binding.btnSupplierCard.setOnClickListener {
            startActivity(Intent(this, SupplierActivity::class.java))
        }
        binding.btnStokMasukCard.setOnClickListener {
            startActivity(Intent(this, StockPurchaseActivity::class.java))
        }
        binding.btnHutangCard.setOnClickListener {
            startActivity(Intent(this, HutangActivity::class.java))
        }
        binding.btnRiwayatCard.setOnClickListener {
            startActivity(Intent(this, RiwayatActivity::class.java))
        }
        binding.btnKeuanganCard.setOnClickListener {
            startActivity(Intent(this, KeuanganActivity::class.java))
        }
        binding.btnBackupCard.setOnClickListener {
            startActivity(Intent(this, BackupActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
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
