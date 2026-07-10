package com.example.kasirsembako

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kasirsembako.databinding.ActivityMainBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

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
                if (username == "admin" && password == "admin") {
                    val intent = Intent(this, DashboardActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    btnLogin.isEnabled = true
                    btnLogin.text = "Login Sekarang"
                    tilPassword?.error = "Username atau password salah"
                }
            }, 1500)
        }
    }
}
