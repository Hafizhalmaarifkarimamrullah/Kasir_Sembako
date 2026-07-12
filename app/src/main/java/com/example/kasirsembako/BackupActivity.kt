package com.example.kasirsembako

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class BackupActivity : AppCompatActivity() {

    private val dbName = "kasir_db"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_backup)

        findViewById<Button>(R.id.btnExport).setOnClickListener {
            exportDatabase()
        }

        findViewById<Button>(R.id.btnRestore).setOnClickListener {
            openFilePicker()
        }
    }

    // --- FUNGSI EXPORT ---
    private fun exportDatabase() {
        try {
            val dbFile = getDatabasePath(dbName)
            if (dbFile.exists()) {
                // Menggunakan FileProvider agar bisa di-share/simpan keluar
                val uri = FileProvider.getUriForFile(
                    this,
                    "$packageName.fileprovider",
                    dbFile
                )

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/octet-stream"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(intent, "Simpan Cadangan Database"))
            } else {
                Toast.makeText(this, "Database tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal backup: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // --- FUNGSI RESTORE ---
    private val restoreLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                restoreDatabase(uri)
            }
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        restoreLauncher.launch(intent)
    }

    private fun restoreDatabase(sourceUri: Uri) {
        try {
            // Tutup koneksi database sebelum menimpa
            AppDatabase.getInstance(this).close()

            val dbFile = getDatabasePath(dbName)
            contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dbFile).use { output ->
                    input.copyTo(output)
                }
            }
            
            Toast.makeText(this, "Restore Berhasil! Silakan buka ulang aplikasi.", Toast.LENGTH_LONG).show()
            
            // Restart aplikasi agar database baru ter-load
            finishAffinity()
            startActivity(Intent(this, MainActivity::class.java))
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal restore: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
