package com.example.kasirsembako

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.sqlite.db.SimpleSQLiteQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class BackupActivity : AppCompatActivity() {

    private val DB_NAME = "kasir_db"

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

    private fun exportDatabase() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 1. Dapatkan instance database
                val db = AppDatabase.getInstance(this@BackupActivity)
                
                // 2. Paksa checkpoint agar data dari WAL pindah ke file utama .db
                db.query(SimpleSQLiteQuery("PRAGMA wal_checkpoint(FULL)")).use { it.moveToFirst() }
                
                // 3. Tutup database agar file bisa disalin tanpa terkunci
                AppDatabase.destroyInstance()
                Thread.sleep(500)

                val dbFile = getDatabasePath(DB_NAME)
                if (dbFile.exists()) {
                    val backupFile = File(cacheDir, "Cadangan_Kasir.db")
                    dbFile.copyTo(backupFile, overwrite = true)

                    withContext(Dispatchers.Main) {
                        val uri = FileProvider.getUriForFile(this@BackupActivity, "${packageName}.fileprovider", backupFile)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/octet-stream"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        startActivity(Intent.createChooser(intent, "Simpan Cadangan"))
                    }
                }
            } catch (e: Exception) {
                Log.e("BACKUP", "Gagal Ekspor: ${e.message}")
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BackupActivity, "Gagal Ekspor", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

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

    private fun restoreDatabase(uri: Uri) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 1. Tutup database aktif
                AppDatabase.destroyInstance()
                Thread.sleep(1000)

                // 2. Dapatkan lokasi file database utama
                val dbFile = getDatabasePath(DB_NAME)
                val dbDir = dbFile.parentFile

                // 3. Hapus SEMUA file di dalam folder databases (termasuk -wal, -shm, dan jurnal)
                if (dbDir != null && dbDir.exists()) {
                    dbDir.listFiles()?.forEach { file ->
                        if (file.name.contains(DB_NAME)) {
                            file.delete()
                        }
                    }
                }
                
                // Pastikan folder ada kembali
                dbDir?.mkdirs()

                // 4. Salin file dari cadangan ke lokasi database internal
                contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dbFile).use { output ->
                        input.copyTo(output)
                    }
                }

                // 5. Verifikasi apakah file berhasil disalin
                if (dbFile.exists() && dbFile.length() > 0) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@BackupActivity, "Pulihkan BERHASIL! Aplikasi akan memuat ulang...", Toast.LENGTH_LONG).show()
                        
                        // Beri jeda 2 detik agar sistem benar-benar menyegarkan status file
                        Thread.sleep(2000)
                        
                        // 6. Restart aplikasi secara total
                        val intent = packageManager.getLaunchIntentForPackage(packageName)
                        intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        
                        // Matikan proses saat ini agar Room membaca ulang file baru saat restart
                        Runtime.getRuntime().exit(0)
                    }
                } else {
                    throw Exception("File gagal disalin.")
                }
            } catch (e: Exception) {
                Log.e("RESTORE", "Gagal Pulihkan: ${e.message}")
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BackupActivity, "Gagal Pulihkan Data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
