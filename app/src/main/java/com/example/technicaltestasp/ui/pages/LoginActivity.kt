package com.example.technicaltestasp.ui.pages

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import com.example.technicaltestasp.R
import com.example.technicaltestasp.ui.core.BaseActivity

class LoginActivity : BaseActivity() {
    companion object {
        const val USER_EMAIL = "USER_EMAIL"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            etEmail.error = null
            etPassword.error = null

            var isValid = true
            if (email.isEmpty()) {
                etEmail.error = getString(R.string.email_wajib_diisi)
                isValid = false
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = getString(R.string.format_email_tidak_valid)
                isValid = false
            }

            if (password.isEmpty()) {
                etPassword.error = getString(R.string.password_wajib_diisi)
                isValid = false
            }

            if (isValid) {
                val intent = Intent(this, HomeActivity::class.java).apply {
                    putExtra(USER_EMAIL, email)
                }
                startActivity(intent)
                finish()
            }
        }
    }
}
