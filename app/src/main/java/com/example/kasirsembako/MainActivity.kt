package com.example.kasirsembako

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.kasirsembako.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tilUsername = binding.tilUsername
        val edtUsername = binding.edtUsername
        val tilPassword = binding.tilPassword
        val edtPassword = binding.edtPassword
        val btnLogin = binding.btnLogin

        btnLogin.setOnClickListener {
            val username = edtUsername?.text.toString().trim()
            val password = edtPassword?.text.toString().trim()

            // Ambil kredensial dari SharedPreferences (Default: admin/admin)
            val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val savedUser = prefs.getString("username", "admin")
            val savedPass = prefs.getString("password", "admin")

            // Reset Errors
            tilUsername.error = null
            tilPassword?.error = null

            if (username.isEmpty()) {
                tilUsername.error = "Username tidak boleh kosong"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                tilPassword?.error = "Password tidak boleh kosong"
                return@setOnClickListener
            }

            // Simulasi Loading
            btnLogin.isEnabled = false
            btnLogin.text = "Mohon tunggu..."
            
            Handler(Looper.getMainLooper()).postDelayed({
                if (username == savedUser && password == savedPass) {
                    val intent = Intent(this, DashboardActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    btnLogin.isEnabled = true
                    btnLogin.text = "Login Sekarang"
                    tilPassword?.error = "Username atau password salah"
                }
            }, 1000)
        }
    }
}
