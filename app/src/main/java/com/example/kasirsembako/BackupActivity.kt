package com.example.kasirsembako

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BackupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_backup)

        val btnExport: Button = findViewById(R.id.btnExport)
        val btnRestore: Button = findViewById(R.id.btnRestore)

        btnExport.setOnClickListener {
            // Simulasi proses backup
            Toast.makeText(this, "Mengekspor database ke folder Documents... (Simulasi)", Toast.LENGTH_LONG).show()
        }

        btnRestore.setOnClickListener {
            // Simulasi proses restore
            Toast.makeText(this, "Membuka pengelola file untuk memilih backup... (Simulasi)", Toast.LENGTH_LONG).show()
        }
    }
}
