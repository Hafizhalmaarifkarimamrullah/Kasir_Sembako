package com.example.kasirsembako

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val edtUsername = findViewById<TextInputEditText>(R.id.edtNewUsername)
        val edtPassword = findViewById<TextInputEditText>(R.id.edtNewPassword)
        val btnSave = findViewById<Button>(R.id.btnSaveProfile)

        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        
        // Tampilkan username saat ini
        edtUsername.setText(prefs.getString("username", "admin"))

        btnSave.setOnClickListener {
            val newUser = edtUsername.text.toString().trim()
            val newPass = edtPassword.text.toString().trim()

            if (newUser.isEmpty() || newPass.isEmpty()) {
                Toast.makeText(this, "Username dan Password tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit().apply {
                putString("username", newUser)
                putString("password", newPass)
                apply()
            }

            Toast.makeText(this, "Profil diperbarui! Gunakan kredensial baru saat login berikutnya.", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}
