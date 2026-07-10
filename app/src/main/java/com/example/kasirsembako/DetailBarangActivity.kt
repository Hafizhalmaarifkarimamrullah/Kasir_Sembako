package com.example.kasirsembako

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class DetailBarangActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_barang)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""

        toolbar.setNavigationOnClickListener { onBackPressed() }

        // Simulasi data dari intent atau dummy
        displayDummyData()

        findViewById<MaterialButton>(R.id.btnEditProduct).setOnClickListener {
            Toast.makeText(this, "Membuka Form Edit... (Simulasi)", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnDeleteProduct).setOnClickListener {
            Toast.makeText(this, "Menandai barang sebagai terhapus (Soft Delete)...", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun displayDummyData() {
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        
        findViewById<TextView>(R.id.tvDetailName).text = "Beras Ramos 5kg"
        findViewById<TextView>(R.id.tvDetailCode).text = "Kode: BRG-001"
        findViewById<TextView>(R.id.tvDetailStock).text = "25 Pcs"
        findViewById<TextView>(R.id.tvDetailSellingPrice).text = formatter.format(68000.0)
        findViewById<TextView>(R.id.tvDetailCostPrice).text = formatter.format(60000.0)
        findViewById<TextView>(R.id.tvDetailProfit).text = formatter.format(8000.0)
    }
}
