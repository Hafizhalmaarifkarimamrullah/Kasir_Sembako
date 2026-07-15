package com.example.kasirsembako

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class DetailTransactionActivity : AppCompatActivity() {

    private lateinit var rvItems: RecyclerView
    private lateinit var adapter: CartAdapter
    private lateinit var viewModel: TransactionViewModel
    private var trxId: Long = -1L
    private var currentTransaction: TransactionWithItems? = null
    private var itemsWithImages: List<TransactionItemWithImage> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_transaction)

        viewModel = ViewModelProvider(this).get(TransactionViewModel::class.java)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        trxId = intent.getLongExtra("TRX_ID", -1L)
        if (trxId == -1L) {
            Toast.makeText(this, "Transaksi tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupRecyclerView()
        setupActions()
        loadTransaction()
    }

    private fun setupRecyclerView() {
        rvItems = findViewById(R.id.rvTransactionItems)
        // Gunakan Named Arguments agar tidak salah urutan parameter
        adapter = CartAdapter(
            items = mutableListOf(),
            isEditable = false,
            onQtyChanged = { _, _ -> },
            onRemoveClick = { _ -> }
        )
        rvItems.layoutManager = LinearLayoutManager(this)
        rvItems.adapter = adapter
    }

    private fun setupActions() {
        findViewById<MaterialButton>(R.id.btnVoid).setOnClickListener {
            showVoidConfirmation()
        }

        findViewById<MaterialButton>(R.id.btnPrintAgain).setOnClickListener {
            currentTransaction?.let { 
                generateReceiptPdf(it.transaction, itemsWithImages.map { itemWithImg ->
                    CartItem(
                        productId = itemWithImg.item.productId,
                        productCode = itemWithImg.item.productCode,
                        productName = itemWithImg.item.productName,
                        imagePath = itemWithImg.imagePath,
                        qty = itemWithImg.item.qty,
                        sellingPrice = itemWithImg.item.price,
                        costPrice = itemWithImg.item.costPrice,
                        subtotal = itemWithImg.item.subtotal
                    )
                })
            }
        }
    }

    private fun showVoidConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Batalkan Transaksi")
            .setMessage("Apakah Anda yakin ingin membatalkan transaksi ini? Stok barang akan dikembalikan otomatis.")
            .setPositiveButton("Ya, Batalkan") { _, _ ->
                viewModel.voidTransaction(trxId) { result ->
                    runOnUiThread {
                        result.fold(
                            onSuccess = {
                                Toast.makeText(this, "Transaksi berhasil dibatalkan", Toast.LENGTH_SHORT).show()
                                loadTransaction() 
                            },
                            onFailure = { e ->
                                Toast.makeText(this, "Gagal: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                }
            }
            .setNegativeButton("Kembali", null)
            .show()
    }

    private fun loadTransaction() {
        lifecycleScope.launch {
            val tw = viewModel.getTransactionWithItems(trxId)
            if (tw == null) {
                Toast.makeText(this@DetailTransactionActivity, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            currentTransaction = tw
            
            // Ambil items beserta gambarnya
            itemsWithImages = viewModel.getItemsWithImages(trxId)

            val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            findViewById<TextView>(R.id.tvDetailTrxCode).text = tw.transaction.transactionCode
            findViewById<TextView>(R.id.tvSubtotal).text = formatter.format(tw.transaction.total + tw.transaction.discount)
            findViewById<TextView>(R.id.tvDiscount).text = formatter.format(tw.transaction.discount)
            findViewById<TextView>(R.id.tvTotalFinal).text = formatter.format(tw.transaction.total)

            val btnVoid = findViewById<MaterialButton>(R.id.btnVoid)
            val tvStatus = findViewById<TextView>(R.id.tvDetailTrxCode) 
            
            if (tw.transaction.isVoided) {
                btnVoid.isEnabled = false
                btnVoid.text = "TRANSAKSI DIBATALKAN"
                btnVoid.setBackgroundColor(Color.LTGRAY)
                tvStatus.append(" (VOID)")
                tvStatus.setTextColor(Color.RED)
            }

            val cartItems = itemsWithImages.map {
                CartItem(
                    productId = it.item.productId,
                    productCode = it.item.productCode,
                    productName = it.item.productName,
                    imagePath = it.imagePath,
                    qty = it.item.qty,
                    sellingPrice = it.item.price,
                    costPrice = it.item.costPrice,
                    subtotal = it.item.subtotal
                )
            }
            adapter.update(cartItems)
        }
    }

    private fun generateReceiptPdf(transaction: TransactionEntity, items: List<CartItem>) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()
        val titlePaint = Paint()

        var yPos = 40f
        titlePaint.textAlign = Paint.Align.CENTER
        titlePaint.textSize = 14f
        titlePaint.isFakeBoldText = true
        canvas.drawText("TOKO SEMBAKO KITA", 150f, yPos, titlePaint)
        
        yPos += 20f
        paint.textSize = 9f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("Jl. Raya Sembako No. 123", 150f, yPos, paint)
        
        yPos += 15f
        canvas.drawLine(20f, yPos, 280f, yPos, paint)
        
        yPos += 20f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("No: ${transaction.transactionCode}", 20f, yPos, paint)
        yPos += 15f
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(transaction.date))
        canvas.drawText("Tgl: $dateStr", 20f, yPos, paint)
        
        yPos += 15f
        canvas.drawLine(20f, yPos, 280f, yPos, paint)
        
        items.forEach { item ->
            paint.isFakeBoldText = true
            canvas.drawText(item.productName, 20f, yPos, paint)
            paint.isFakeBoldText = false
            yPos += 12f
            val itemInfo = "${item.qty} x ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.sellingPrice)}"
            canvas.drawText(itemInfo, 20f, yPos, paint)
            val subtotalStr = NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.subtotal)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(subtotalStr, 280f, yPos, paint)
            paint.textAlign = Paint.Align.LEFT
            yPos += 15f
        }

        canvas.drawLine(20f, yPos, 280f, yPos, paint)
        val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
        yPos += 20f
        canvas.drawText("Total Akhir:", 20f, yPos, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Rp ${formatter.format(transaction.total)}", 280f, yPos, paint)
        
        if (transaction.isVoided) {
            yPos += 30f
            paint.textAlign = Paint.Align.CENTER
            paint.color = Color.RED
            paint.isFakeBoldText = true
            canvas.drawText("*** TRANSAKSI DIBATALKAN ***", 150f, yPos, paint)
        }

        pdfDocument.finishPage(page)
        val fileName = "Copy_Struk_${transaction.transactionCode}.pdf"
        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal membuka PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }
}
