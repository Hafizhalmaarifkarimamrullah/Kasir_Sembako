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
import androidx.lifecycle.lifecycleScope
import androidx.sqlite.db.SimpleSQLiteQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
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

    private fun exportDatabase() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 1. Jalankan Checkpoint di Background Thread
                val database = AppDatabase.getInstance(this@BackupActivity)
                database.query(SimpleSQLiteQuery("PRAGMA wal_checkpoint(FULL)"))
                
                withContext(Dispatchers.Main) {
                    val dbFile = getDatabasePath(dbName)
                    if (dbFile.exists()) {
                        val uri = FileProvider.getUriForFile(this@BackupActivity, "$packageName.fileprovider", dbFile)

                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/octet-stream"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        startActivity(Intent.createChooser(intent, "Simpan Cadangan Database"))
                    } else {
                        Toast.makeText(this@BackupActivity, "Database masih kosong!", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BackupActivity, "Gagal backup: ${e.message}", Toast.LENGTH_SHORT).show()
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

    private fun restoreDatabase(sourceUri: Uri) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 1. Tutup database
                AppDatabase.getInstance(this@BackupActivity).close()

                val dbFile = getDatabasePath(dbName)
                val dbWal = File(dbFile.path + "-wal")
                val dbShm = File(dbFile.path + "-shm")

                // 2. Hapus file database saat ini dan file sisa WAL/SHM
                if (dbFile.exists()) dbFile.delete()
                if (dbWal.exists()) dbWal.delete()
                if (dbShm.exists()) dbShm.delete()

                // 3. Pastikan direktori database ada
                dbFile.parentFile?.mkdirs()

                // 4. Copy file dari backup ke lokasi database internal
                contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(dbFile).use { output ->
                        input.copyTo(output)
                    }
                }
                
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BackupActivity, "Restore Berhasil! Aplikasi akan dimulai ulang.", Toast.LENGTH_LONG).show()
                    
                    // 5. Restart aplikasi
                    val intent = Intent(this@BackupActivity, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    Runtime.getRuntime().exit(0)
                }
                
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BackupActivity, "Gagal restore: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
