package com.example.kasirsembako

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.kasirsembako.databinding.ActivityKeuanganBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import java.io.File
import java.io.FileOutputStream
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

        viewModel.loadReport(FinancialViewModel.Period.TODAY)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupObservers() {
        viewModel.reportData.observe(this) { report -> updateUI(report) }
        viewModel.chartData.observe(this) { data -> setupTrendChart(data) }
        viewModel.topProductsData.observe(this) { products -> updateTopProductsUI(products) }
        viewModel.peakHoursData.observe(this) { data -> setupPeakHoursChart(data) }
        viewModel.currentLabel.observe(this) { label -> binding.tvCurrentPeriodLabel.text = label }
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
        binding.btnPrev.setOnClickListener { viewModel.navigate(-1) }
        binding.btnNext.setOnClickListener { viewModel.navigate(1) }
        binding.btnExportPdf.setOnClickListener { generateFinancialPdf() }
    }

    private fun setupPeakHoursChart(dbData: List<PeakHour>) {
        val entries = ArrayList<BarEntry>()
        val hoursLabels = Array(24) { i -> String.format(Locale.getDefault(), "%02d:00", i) }
        
        var maxCount = 0
        var peakHourStr = "--:--"
        
        for (i in 0..23) {
            val hourStr = String.format(Locale.getDefault(), "%02d", i)
            val count = dbData.find { it.hour == hourStr }?.count ?: 0
            entries.add(BarEntry(i.toFloat(), count.toFloat()))
            
            if (count > maxCount) {
                maxCount = count
                peakHourStr = "$hourStr:00"
            }
        }

        if (maxCount > 0) {
            binding.tvPeakHourInsight.text = "Teramai jam $peakHourStr ($maxCount Trx)"
            binding.tvPeakHourInsight.setTextColor(Color.parseColor("#6366F1"))
        } else {
            binding.tvPeakHourInsight.text = "Belum ada transaksi"
            binding.tvPeakHourInsight.setTextColor(Color.parseColor("#94A3B8"))
        }

        val dataSet = BarDataSet(entries, "Traffic").apply {
            color = Color.parseColor("#6366F1")
            setDrawValues(true)
            valueTextColor = Color.parseColor("#64748B")
            valueTextSize = 8f
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float) = if (value > 0) value.toInt().toString() else ""
            }
        }

        binding.barChartPeakHours.apply {
            data = BarData(dataSet).apply { barWidth = 0.6f }
            description.isEnabled = false
            legend.isEnabled = false
            setFitBars(true)
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                labelCount = 6
                textColor = Color.parseColor("#94A3B8")
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(v: Float) = if (v.toInt() in 0..23) hoursLabels[v.toInt()] else ""
                }
            }
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#F1F5F9")
                axisMinimum = 0f
                granularity = 1f
                textColor = Color.parseColor("#94A3B8")
            }
            axisRight.isEnabled = false
            setScaleEnabled(false)
            animateY(1000)
            invalidate()
        }
    }

    private fun setupTrendChart(dataList: List<DailyStats>) {
        if (dataList.isEmpty()) {
            binding.lineChart.clear()
            return
        }
        val revEntries = dataList.mapIndexed { i, s -> Entry(i.toFloat(), s.revenue.toFloat()) }
        val profEntries = dataList.mapIndexed { i, s -> Entry(i.toFloat(), s.profit.toFloat()) }

        val revSet = LineDataSet(revEntries, "Omzet").apply {
            color = Color.parseColor("#3B82F6")
            lineWidth = 3f
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor = Color.parseColor("#DBEAFE")
            fillAlpha = 50
            setDrawValues(false)
        }

        val profSet = LineDataSet(profEntries, "Profit").apply {
            color = Color.parseColor("#10B981")
            lineWidth = 2.5f
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawValues(false)
        }

        binding.lineChart.apply {
            data = LineData(revSet as ILineDataSet, profSet as ILineDataSet)
            description.isEnabled = false
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                valueFormatter = object : ValueFormatter() {
                    val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
                    override fun getFormattedValue(v: Float) = if (v.toInt() in dataList.indices) sdf.format(Date(dataList[v.toInt()].date)) else ""
                }
            }
            axisRight.isEnabled = false
            animateX(800)
            invalidate()
        }
    }

    private fun updateUI(report: FinancialViewModel.FinancialReport) {
        val f = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        binding.tvTotalKeuntungan.text = f.format(report.profit)
        binding.tvTotalPenjualan.text = f.format(report.revenue)
        binding.tvTotalModal.text = f.format(report.costOfGoodsSold)
        binding.tvTotalTransaksi.text = report.transactionCount.toString()
        binding.tvBarangTerjual.text = report.itemsSold.toString()
        binding.tvTotalPiutang.text = f.format(report.totalPiutang)
    }

    private fun updateTopProductsUI(products: List<TopProduct>) {
        binding.containerTopProducts.removeAllViews()
        if (products.isEmpty()) {
            binding.containerTopProducts.addView(TextView(this).apply {
                text = "Belum ada data barang terjual"
                gravity = Gravity.CENTER
                setPadding(0, 50, 0, 50)
                setTextColor(Color.parseColor("#94A3B8"))
            })
            return
        }
        val f = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        products.forEach { p ->
            val v = LayoutInflater.from(this).inflate(R.layout.item_top_product, binding.containerTopProducts, false)
            v.findViewById<TextView>(R.id.tvProductName).text = p.productName
            v.findViewById<TextView>(R.id.tvProductStats).text = "Terjual: ${p.totalQty} item"
            v.findViewById<TextView>(R.id.tvProductRevenue).text = f.format(p.totalAmount)
            
            val ivProduct = v.findViewById<ImageView>(R.id.ivProduct)
            Glide.with(this)
                .load(p.imagePath)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(ivProduct)
                
            binding.containerTopProducts.addView(v)
        }
    }

    private fun generateFinancialPdf() {
        val report = viewModel.reportData.value ?: return
        val products = viewModel.topProductsData.value ?: emptyList()
        val periodLabel = viewModel.currentLabel.value ?: "Laporan"
        val peakInsight = binding.tvPeakHourInsight.text.toString()
        val storeName = getSharedPreferences("StorePrefs", Context.MODE_PRIVATE).getString("name", "TOKO SEMBAKO KITA") ?: "TOKO SEMBAKO KITA"

        val pdf = PdfDocument()
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val canvas = page.canvas
        val paint = Paint()
        val hPaint = Paint().apply { textSize = 20f; isFakeBoldText = true; textAlign = Paint.Align.CENTER }

        var y = 60f
        canvas.drawText(storeName.uppercase(), 297f, y, hPaint); y += 30f
        hPaint.textSize = 14f; canvas.drawText("LAPORAN ANALISIS BISNIS", 297f, y, hPaint); y += 20f
        paint.apply { textSize = 12f; textAlign = Paint.Align.CENTER; color = Color.GRAY }; canvas.drawText("Periode: $periodLabel", 297f, y, paint); y += 35f
        paint.color = Color.LTGRAY; canvas.drawLine(50f, y, 545f, y, paint); y += 35f

        val f = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        paint.apply { textAlign = Paint.Align.LEFT; color = Color.BLACK; isFakeBoldText = true; textSize = 13f }
        canvas.drawText("RINGKASAN PERFORMA", 50f, y, paint); y += 30f
        
        paint.isFakeBoldText = false; paint.textSize = 12f
        val stats = listOf(
            "Total Omzet (Penjualan)" to report.revenue, 
            "Total Modal Terjual" to report.costOfGoodsSold, 
            "Keuntungan Bersih" to report.profit, 
            "Total Piutang Berjalan" to report.totalPiutang
        )
        stats.forEach { (l, v) -> 
            canvas.drawText(l, 70f, y, paint)
            paint.textAlign = Paint.Align.RIGHT; canvas.drawText(f.format(v), 525f, y, paint)
            paint.textAlign = Paint.Align.LEFT; y += 22f 
        }
        
        y += 20f; paint.isFakeBoldText = true; canvas.drawText("ANALISIS TRAFFIC", 50f, y, paint); y += 25f
        paint.isFakeBoldText = false; canvas.drawText("Waktu Teramai: $peakInsight", 70f, y, paint); y += 40f
        
        paint.isFakeBoldText = true; canvas.drawText("10 BARANG PALING LARIS", 50f, y, paint); y += 30f
        paint.isFakeBoldText = false
        if (products.isEmpty()) canvas.drawText("- Tidak ada data transaksi -", 70f, y, paint)
        else products.forEachIndexed { i, p ->
            canvas.drawText("${i + 1}. ${p.productName}", 70f, y, paint)
            paint.textAlign = Paint.Align.RIGHT; canvas.drawText("${p.totalQty} item", 525f, y, paint)
            paint.textAlign = Paint.Align.LEFT; y += 18f
            paint.textSize = 10f; paint.color = Color.GRAY; canvas.drawText("   Subtotal Omzet: ${f.format(p.totalAmount)}", 70f, y, paint)
            paint.textSize = 12f; paint.color = Color.BLACK; y += 25f
        }

        pdf.finishPage(page)
        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "Laporan_${periodLabel.replace(" ", "_")}.pdf")
        try {
            pdf.writeTo(FileOutputStream(file))
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
        } catch (e: Exception) { 
            e.printStackTrace()
            Toast.makeText(this, "Gagal simpan PDF", Toast.LENGTH_SHORT).show()
        } finally { 
            pdf.close() 
        }
    }
}
