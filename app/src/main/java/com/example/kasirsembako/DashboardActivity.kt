package com.example.kasirsembako

import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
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
        applyEntranceAnimations()
    }

    override fun onResume() {
        super.onResume()
        loadStats()
        updateWelcomeMessage()
    }

    private fun applyEntranceAnimations() {
        // Efek halus saat pertama kali masuk
        binding.btnKasirCard.alpha = 0f
        binding.btnBarangCard.alpha = 0f
        binding.btnKeuanganCard.alpha = 0f
        
        binding.btnKasirCard.animate().alpha(1f).setDuration(400).setStartDelay(100).start()
        binding.btnBarangCard.animate().alpha(1f).setDuration(400).setStartDelay(200).start()
        binding.btnKeuanganCard.animate().alpha(1f).setDuration(400).setStartDelay(300).start()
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
        val startOfDay = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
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

            animateValue(0, transactionCount, { binding.tvStatTransaksi.text = "$it Transaksi Hari Ini" })
            animateCurrencyValue(0.0, revenue, { binding.tvStatOmzet.text = it })
            animateCurrencyValue(0.0, profit, { binding.tvStatKeuntungan.text = it })
            
            binding.tvStatStokMenipis.text = "$lowStockCount Barang Stok Tipis"
            binding.cardStockAlert.visibility = if (lowStockCount > 0) View.VISIBLE else View.GONE
        }
    }

    private fun animateValue(from: Int, to: Int, onUpdate: (Int) -> Unit) {
        val animator = ValueAnimator.ofInt(from, to)
        animator.duration = 800
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener { onUpdate(it.animatedValue as Int) }
        animator.start()
    }

    private fun animateCurrencyValue(from: Double, to: Double, onUpdate: (String) -> Unit) {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val animator = ValueAnimator.ofFloat(from.toFloat(), to.toFloat())
        animator.duration = 1000
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener { 
            val current = (it.animatedValue as Float).toDouble()
            onUpdate(formatter.format(current))
        }
        animator.start()
    }

    private fun setupNavigation() {
        binding.btnProfile.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
        binding.btnSettingsCard.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        binding.btnKasirCard.setOnClickListener { startActivity(Intent(this, KasirActivity::class.java)) }
        binding.btnBarangCard.setOnClickListener { startActivity(Intent(this, BarangActivity::class.java)) }
        binding.btnCategoryCard.setOnClickListener { startActivity(Intent(this, CategoryActivity::class.java)) }
        binding.btnSupplierCard.setOnClickListener { startActivity(Intent(this, SupplierActivity::class.java)) }
        binding.btnStokMasukCard.setOnClickListener { startActivity(Intent(this, StockPurchaseActivity::class.java)) }
        binding.btnHutangCard.setOnClickListener { startActivity(Intent(this, HutangActivity::class.java)) }
        binding.btnRiwayatCard.setOnClickListener { startActivity(Intent(this, RiwayatActivity::class.java)) }
        binding.btnKeuanganCard.setOnClickListener { startActivity(Intent(this, KeuanganActivity::class.java)) }
        binding.btnBackupCard.setOnClickListener { startActivity(Intent(this, BackupActivity::class.java)) }

        binding.cardStockAlert.setOnClickListener {
            val intent = Intent(this, BarangActivity::class.java)
            intent.putExtra("FILTER_LOW_STOCK", true)
            startActivity(intent)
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
