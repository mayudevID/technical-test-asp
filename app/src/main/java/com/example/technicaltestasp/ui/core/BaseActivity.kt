package com.example.technicaltestasp.ui.core

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.technicaltestasp.R
import com.example.technicaltestasp.ui.pages.LoginActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

abstract class BaseActivity : AppCompatActivity() {

    protected open val enableSessionTimeout: Boolean = false

    private val sessionTimeOut = 5 * 60
    private var counterSession = sessionTimeOut
    private var sessionJob: Job? = null
    private val sessionScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    }

    override fun onResume() {
        super.onResume()
        if (enableSessionTimeout) startSessionTimer()
    }

    override fun onPause() {
        super.onPause()
        stopSessionTimer()
    }

    private fun startSessionTimer() {
        sessionJob?.cancel()
        sessionJob = sessionScope.launch {
            while (counterSession >= 0) {
                counterSession--
                delay(1000L)
            }
        }
        sessionJob?.invokeOnCompletion {
            if (sessionJob?.isCancelled == false) {
                sessionScope.launch {
                    showSessionExpiredDialog()
                }
            }
        }
    }

    protected fun stopSessionTimer() {
        sessionJob?.cancel()
        sessionJob = null
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (enableSessionTimeout && event.action == MotionEvent.ACTION_DOWN) {
            startSessionTimer()
        }
        return super.dispatchTouchEvent(event)
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        counterSession = sessionTimeOut
    }

    protected open fun logout() {
        stopSessionTimer()
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun showSessionExpiredDialog() {
        if (isFinishing || isDestroyed) return
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.sesi_telah_berakhir))
            .setMessage(getString(R.string.sesi_telah_berakhir_deskripsi))
            .setCancelable(false)
            .setPositiveButton(getString(R.string.login_kembali)) { _, _ ->
                logout()
            }
            .show()
    }
}