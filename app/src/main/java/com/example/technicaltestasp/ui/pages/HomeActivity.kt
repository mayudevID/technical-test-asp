package com.example.technicaltestasp.ui.pages

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.example.technicaltestasp.R
import com.example.technicaltestasp.ui.core.BaseActivity

class HomeActivity : BaseActivity() {

    override val enableSessionTimeout: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val email = intent.getStringExtra(LoginActivity.USER_EMAIL) ?: ""
        val name = email.substringBefore("@")
            .replace(".", " ")
            .replaceFirstChar { it.uppercase() }

        tvGreeting.text = getString(R.string.halo, name)
        btnLogout.setOnClickListener {
            logout()
        }
    }
}
