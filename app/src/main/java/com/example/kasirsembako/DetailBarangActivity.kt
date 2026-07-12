package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class DetailBarangActivity : AppCompatActivity() {

    private lateinit var viewModel: ProductViewModel
    private var productId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_barang)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""

        toolbar.setNavigationOnClickListener { finish() }

        viewModel = ViewModelProvider(this).get(ProductViewModel::class.java)
        productId = intent.getIntExtra("PRODUCT_ID", -1)

        if (productId == -1) {
            Toast.makeText(this, "Barang tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupActions()
    }

    override fun onResume() {
        super.onResume()
        loadProductData()
    }

    private fun loadProductData() {
        viewModel.getProductById(productId) { product ->
            runOnUiThread {
                product?.let { p ->
                    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                    
                    findViewById<TextView>(R.id.tvDetailName).text = p.name
                    findViewById<TextView>(R.id.tvDetailCategory).text = p.category
                    findViewById<TextView>(R.id.tvDetailCode).text = "Kode: ${p.productCode}"
                    findViewById<TextView>(R.id.tvDetailStock).text = "${p.stock} ${p.unit}"
                    findViewById<TextView>(R.id.tvDetailSellingPrice).text = formatter.format(p.sellingPrice)
                    findViewById<TextView>(R.id.tvDetailCostPrice).text = formatter.format(p.costPrice)
                    
                    val profit = p.sellingPrice - p.costPrice
                    findViewById<TextView>(R.id.tvDetailProfit).text = formatter.format(profit)

                    val ivProductDetail = findViewById<ImageView>(R.id.ivProductDetail)
                    ivProductDetail.clearColorFilter()
                    
                    Glide.with(this)
                        .load(p.imagePath)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_report_image)
                        .into(ivProductDetail)
                }
            }
        }
    }

    private fun setupActions() {
        findViewById<MaterialButton>(R.id.btnEditProduct).setOnClickListener {
            val intent = Intent(this, AddEditBarangActivity::class.java)
            intent.putExtra("PRODUCT_ID", productId)
            startActivity(intent)
        }

        findViewById<MaterialButton>(R.id.btnDeleteProduct).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Barang")
                .setMessage("Apakah Anda yakin ingin menghapus barang ini?")
                .setPositiveButton("Ya, Hapus") { _, _ ->
                    viewModel.getProductById(productId) { product ->
                        product?.let {
                            viewModel.deleteProduct(it) {
                                runOnUiThread {
                                    Toast.makeText(this@DetailBarangActivity, "Barang berhasil dihapus", Toast.LENGTH_SHORT).show()
                                    finish()
                                }
                            }
                        }
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}
