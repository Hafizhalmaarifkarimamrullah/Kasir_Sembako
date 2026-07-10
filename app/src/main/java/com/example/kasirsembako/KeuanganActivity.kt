package com.example.kasirsembako

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.kasirsembako.databinding.ActivityKeuanganBinding
import java.text.NumberFormat
import java.util.Locale

class KeuanganActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKeuanganBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKeuanganBinding.inflate(layoutInflater)
        setContentView(binding.root)

        displayDummyData()
    }

    private fun displayDummyData() {
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))

        // Simulasi data laporan sesuai poin 12.2 di rencana projek
        binding.tvTotalPenjualan.text = formatter.format(15000000.0)
        binding.tvTotalModal.text = formatter.format(11500000.0)
        binding.tvTotalKeuntungan.text = formatter.format(3500000.0)
        binding.tvTotalTransaksi.text = "120"
        binding.tvBarangTerjual.text = "450"
        binding.tvTotalPiutang.text = formatter.format(850000.0)
        binding.tvTotalPembelianStok.text = formatter.format(5000000.0)
    }
}
