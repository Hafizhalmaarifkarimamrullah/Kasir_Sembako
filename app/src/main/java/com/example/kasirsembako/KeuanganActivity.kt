package com.example.kasirsembako

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.kasirsembako.databinding.ActivityKeuanganBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KeuanganActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKeuanganBinding
    private lateinit var viewModel: FinancialViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKeuanganBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        viewModel = ViewModelProvider(this).get(FinancialViewModel::class.java)

        setupObservers()
        setupListeners()

        // Load data default (Hari Ini)
        viewModel.loadReport(FinancialViewModel.Period.TODAY)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        if (toolbar != null) {
            setSupportActionBar(toolbar)
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            toolbar.setNavigationOnClickListener { finish() }
        }
    }

    private fun setupObservers() {
        // Pantau data ringkasan angka
        viewModel.reportData.observe(this) { report ->
            updateUI(report)
        }

        // Pantau data untuk grafik profesional
        viewModel.chartData.observe(this) { data ->
            setupDoubleChart(data)
        }

        // Efek loading transparan saat menghitung data
        viewModel.isLoading.observe(this) { loading ->
            binding.root.alpha = if (loading) 0.6f else 1.0f
        }
    }

    private fun setupListeners() {
        binding.toggleGroupFilter.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnHariIni -> viewModel.loadReport(FinancialViewModel.Period.TODAY)
                    R.id.btnMingguIni -> viewModel.loadReport(FinancialViewModel.Period.WEEK)
                    R.id.btnBulanIni -> viewModel.loadReport(FinancialViewModel.Period.MONTH)
                }
            }
        }
    }

    private fun setupDoubleChart(dataList: List<DailyStats>) {
        if (dataList.isEmpty()) {
            binding.lineChart.clear()
            binding.lineChart.setNoDataText("Belum ada data penjualan 7 hari terakhir")
            return
        }

        // 1. Dataset Omzet (Garis Hijau)
        val revenueEntries = dataList.mapIndexed { index, stats ->
            Entry(index.toFloat(), stats.revenue.toFloat())
        }
        val revenueSet = LineDataSet(revenueEntries, "Omzet").apply {
            color = Color.parseColor("#16A34A")
            setCircleColor(Color.parseColor("#16A34A"))
            lineWidth = 3f
            circleRadius = 4f
            setDrawCircleHole(true)
            circleHoleColor = Color.WHITE
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor = Color.parseColor("#DCFCE7")
            fillAlpha = 50
            setDrawValues(false)
        }

        // 2. Dataset Untung Bersih (Garis Biru)
        val profitEntries = dataList.mapIndexed { index, stats ->
            Entry(index.toFloat(), stats.profit.toFloat())
        }
        val profitSet = LineDataSet(profitEntries, "Profit").apply {
            color = Color.parseColor("#2563EB")
            setCircleColor(Color.parseColor("#2563EB"))
            lineWidth = 2.5f
            circleRadius = 3f
            setDrawCircleHole(true)
            circleHoleColor = Color.WHITE
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawValues(false)
        }

        val lineData = LineData(revenueSet as ILineDataSet, profitSet as ILineDataSet)

        binding.lineChart.apply {
            data = lineData
            description.isEnabled = false
            
            // Konfigurasi Legend (Keterangan warna)
            legend.apply {
                isEnabled = true
                verticalAlignment = com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.TOP
                horizontalAlignment = com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.RIGHT
                orientation = com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL
                setDrawInside(false)
                textColor = Color.parseColor("#64748B")
            }

            setTouchEnabled(true)
            setScaleEnabled(false)
            setPinchZoom(false)
            
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.parseColor("#94A3B8")
                valueFormatter = object : ValueFormatter() {
                    val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
                    override fun getFormattedValue(value: Float): String {
                        val i = value.toInt()
                        return if (i >= 0 && i < dataList.size) {
                            sdf.format(Date(dataList[i].date))
                        } else ""
                    }
                }
            }
            
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#F1F5F9")
                textColor = Color.parseColor("#94A3B8")
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return when {
                            value >= 1_000_000 -> String.format(Locale("id", "ID"), "%.1fjt", value / 1_000_000)
                            value >= 1_000 -> String.format(Locale("id", "ID"), "%.0frb", value / 1_000)
                            else -> value.toInt().toString()
                        }
                    }
                }
            }
            
            axisRight.isEnabled = false
            animateX(1000)
            invalidate()
        }
    }

    private fun updateUI(report: FinancialViewModel.FinancialReport) {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        binding.tvTotalKeuntungan.text = formatter.format(report.profit)
        binding.tvTotalPenjualan.text = formatter.format(report.revenue)
        binding.tvTotalModal.text = formatter.format(report.costOfGoodsSold)
        binding.tvTotalTransaksi.text = report.transactionCount.toString()
        binding.tvBarangTerjual.text = report.itemsSold.toString()
        binding.tvTotalPiutang.text = formatter.format(report.totalPiutang)
        binding.tvTotalPembelianStok.text = formatter.format(report.stockPurchaseValue)
    }
}
