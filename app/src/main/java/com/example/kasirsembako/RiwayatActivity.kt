package com.example.kasirsembako

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class RiwayatActivity : AppCompatActivity() {

    private lateinit var rvRiwayat: RecyclerView
    private lateinit var edtSearchTrx: TextInputEditText
    private lateinit var btnFilterDate: MaterialButton
    private lateinit var btnExportPdf: MaterialButton
    private lateinit var adapter: TransactionAdapter
    private lateinit var viewModel: TransactionViewModel

    private var startDate: Long = 0L
    private var endDate: Long = Long.MAX_VALUE
    private var currentQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat)

        rvRiwayat = findViewById(R.id.rvRiwayat)
        edtSearchTrx = findViewById(R.id.edtSearchTrx)
        btnFilterDate = findViewById(R.id.btnFilterDate)
        btnExportPdf = findViewById(R.id.btnExportPdf)

        viewModel = ViewModelProvider(this).get(TransactionViewModel::class.java)

        // Set default range to this month
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        startDate = cal.timeInMillis
        endDate = System.currentTimeMillis()

        setupRecyclerView()
        setupListeners()

        viewModel.transactions.observe(this) { list ->
            adapter.update(list)
        }

        performFilter()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(mutableListOf()) { trxId ->
            val intent = Intent(this, DetailTransactionActivity::class.java)
            intent.putExtra("TRX_ID", trxId)
            startActivity(intent)
        }
        rvRiwayat.layoutManager = LinearLayoutManager(this)
        rvRiwayat.adapter = adapter
    }

    private fun setupListeners() {
        edtSearchTrx.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s.toString().trim()
                performFilter()
            }
        })

        btnFilterDate.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText("Pilih Rentang Tanggal")
                .build()
            
            datePicker.addOnPositiveButtonClickListener { selection ->
                startDate = selection.first ?: 0L
                val cal = Calendar.getInstance()
                cal.timeInMillis = selection.second ?: System.currentTimeMillis()
                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                endDate = cal.timeInMillis
                
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                btnFilterDate.text = "${sdf.format(Date(startDate))} - ${sdf.format(Date(endDate))}"
                performFilter()
            }
            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }

        btnExportPdf.setOnClickListener {
            generateRiwayatPdfWithItems()
        }
    }

    private fun performFilter() {
        viewModel.filterTransactions(currentQuery, startDate, endDate)
    }

    private fun generateRiwayatPdfWithItems() {
        lifecycleScope.launch {
            val list = viewModel.getFilteredTransactionsWithItems(currentQuery, startDate, endDate)
            if (list.isEmpty()) {
                Toast.makeText(this@RiwayatActivity, "Tidak ada data untuk di-export", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            val paint = Paint()
            val headerPaint = Paint().apply {
                textSize = 16f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }

            var yPos = 50f
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateOnlySdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

            // Header
            canvas.drawText("LAPORAN DETAIL RIWAYAT TRANSAKSI", pageWidth / 2f, yPos, headerPaint)
            yPos += 20f
            paint.textSize = 10f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("Periode: ${dateOnlySdf.format(Date(startDate))} - ${dateOnlySdf.format(Date(endDate))}", pageWidth / 2f, yPos, paint)
            yPos += 30f

            val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            var totalOmzet = 0.0

            list.forEach { trxWithItems ->
                val trx = trxWithItems.transaction
                
                // Cek sisa ruang halaman sebelum cetak header transaksi
                if (yPos > pageHeight - 100) {
                    pdfDocument.finishPage(page)
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPos = 50f
                }

                // Transaksi Header
                paint.textAlign = Paint.Align.LEFT
                paint.isFakeBoldText = true
                paint.textSize = 10f
                paint.color = if (trx.isVoided) Color.RED else Color.BLACK
                canvas.drawLine(40f, yPos, 555f, yPos, paint)
                yPos += 20f
                
                val status = if (trx.isVoided) " (DIBATALKAN)" else ""
                canvas.drawText("${sdf.format(Date(trx.date))} - ${trx.transactionCode}$status", 45f, yPos, paint)
                
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText("Total: ${formatter.format(trx.total)}", 550f, yPos, paint)
                yPos += 15f
                
                // Item List Header
                paint.isFakeBoldText = false
                paint.textSize = 8f
                paint.color = Color.DKGRAY
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText("   Nama Barang", 60f, yPos, paint)
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText("Qty", 350f, yPos, paint)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText("Harga", 450f, yPos, paint)
                canvas.drawText("Subtotal", 540f, yPos, paint)
                yPos += 5f
                canvas.drawLine(60f, yPos, 550f, yPos, paint)
                yPos += 15f

                // Items
                trxWithItems.items.forEach { item ->
                    if (yPos > pageHeight - 50) {
                        pdfDocument.finishPage(page)
                        page = pdfDocument.startPage(pageInfo)
                        canvas = page.canvas
                        yPos = 50f
                    }
                    
                    paint.textAlign = Paint.Align.LEFT
                    canvas.drawText("   ${item.productName}", 60f, yPos, paint)
                    paint.textAlign = Paint.Align.CENTER
                    canvas.drawText("${item.qty}", 350f, yPos, paint)
                    paint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(formatter.format(item.price), 450f, yPos, paint)
                    canvas.drawText(formatter.format(item.subtotal), 540f, yPos, paint)
                    yPos += 15f
                }
                
                if (!trx.isVoided) totalOmzet += trx.total
                yPos += 15f // Space between transactions
            }

            // Footer Total
            if (yPos > pageHeight - 80) {
                pdfDocument.finishPage(page)
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                yPos = 50f
            }
            
            paint.color = Color.BLACK
            paint.isFakeBoldText = true
            paint.textSize = 12f
            canvas.drawLine(40f, yPos, 555f, yPos, paint)
            yPos += 30f
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("TOTAL OMZET BERSIH (Non-Batal):", 45f, yPos, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatter.format(totalOmzet), 550f, yPos, paint)

            pdfDocument.finishPage(page)

            val fileName = "Riwayat_Detail_${System.currentTimeMillis()}.pdf"
            val file = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)

            try {
                pdfDocument.writeTo(FileOutputStream(file))
                Toast.makeText(this@RiwayatActivity, "PDF berhasil disimpan", Toast.LENGTH_SHORT).show()
                
                val uri = FileProvider.getUriForFile(this@RiwayatActivity, "$packageName.fileprovider", file)
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@RiwayatActivity, "Gagal export PDF", Toast.LENGTH_SHORT).show()
            } finally {
                pdfDocument.close()
            }
        }
    }
}
