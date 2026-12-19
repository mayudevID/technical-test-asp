package com.example.technicaltestasp.ui.core

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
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
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.time.Duration.Companion.milliseconds

abstract class BaseActivity : AppCompatActivity() {

    companion object {
        private val KEY_SP = "session_preferences"
        private val KEY_LAST_INTERACTION = "last_interaction"
    }

    private val preferences by lazy {
        getSharedPreferences(
            KEY_SP,
            MODE_PRIVATE
        )
    }


    private var isSystemGesture = false
    private var lastInteractionUpdate = -1L
    private val interactionIntervalMs = 1_000L

    protected open val enableSessionTimeout: Boolean = false

    private val sessionTimeOut = 5 * 60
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
        startSessionTimer()
    }

    override fun onPause() {
        super.onPause()
        stopSessionTimer()
    }

    private fun startSessionTimer() {
        if (!enableSessionTimeout) return

        sessionJob?.cancel()

        if (guardSession()) return

        sessionJob = sessionScope.launch {
            val systemTimeoutMs = sessionTimeOut * 1000L

            while (true) {
                val now = SystemClock.elapsedRealtime()

                val lastInteraction = preferences.getLong(
                    KEY_LAST_INTERACTION,
                    now
                )

                //* Jarak waktu antara interaksi terakhir dan waktu ini
                val elapsedTime = now - lastInteraction
                //* Sisa waktu sebelum sesi expirasi
                val remainingTime = systemTimeoutMs - elapsedTime

                if (remainingTime <= 0L) {
                    showSessionExpiredDialog()
                    break
                }

                val totalSeconds = remainingTime / 1000
                val minutes = totalSeconds / 60
                val seconds = totalSeconds % 60

                Log.d("BaseActivity", "Time: %02d:%02d".format(minutes, seconds))

                delay(1000L.milliseconds)
            }
        }
    }

    protected fun stopSessionTimer() {
        if (!enableSessionTimeout) return

        sessionJob?.cancel()
        sessionJob = null
    }

    private fun isSystemGestureArea(event: MotionEvent): Boolean {
        val decorView = window.decorView

        val insets = ViewCompat.getRootWindowInsets(decorView)
            ?.getInsets(WindowInsetsCompat.Type.systemGestures())
            ?: return false

        return event.x < insets.left ||
                event.x >= decorView.width - insets.right ||
                event.y < insets.top ||
                event.y >= decorView.height - insets.bottom
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        Log.d("BaseActivity", "dispatchTouchEvent triggered")

        if (!enableSessionTimeout) {
            return super.dispatchTouchEvent(event)
        }

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isSystemGesture = isSystemGestureArea(event)
            }

            MotionEvent.ACTION_CANCEL -> {
                isSystemGesture = false
                return super.dispatchTouchEvent(event)
            }
        }

        if (!isSystemGesture) {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN,
                MotionEvent.ACTION_MOVE,
                MotionEvent.ACTION_UP -> {
                    if (guardSession()) return true

                    val now = SystemClock.elapsedRealtime()

                    if (
                        lastInteractionUpdate == -1L ||
                        now - lastInteractionUpdate >= interactionIntervalMs ||
                        event.actionMasked == MotionEvent.ACTION_UP
                    ) {
                        preferences.edit {
                            putLong(KEY_LAST_INTERACTION, now)
                        }

                        lastInteractionUpdate = now
                    }
                }
            }
        }

        if (event.actionMasked == MotionEvent.ACTION_UP) {
            isSystemGesture = false
        }

        return super.dispatchTouchEvent(event)
    }

    override fun onUserInteraction() {
        super.onUserInteraction()

        Log.d("BaseActivity", "onUserInteraction triggered")
    }

    fun guardSession(): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (!preferences.contains(KEY_LAST_INTERACTION)) {
            preferences.edit {
                putLong(KEY_LAST_INTERACTION, now)
            }
            return false
        }

        val elapsed = now - preferences.getLong(KEY_LAST_INTERACTION, now)
        val timeoutMillis = sessionTimeOut * 1_000L

        Log.d("BaseActivity", "Sisa waktu (guard session): $elapsed")

        //* Jika waktu di luar kurang dari 0 atau lebih dari 300 detik, expired
        if (elapsed !in 0L..<timeoutMillis) {
            Log.d("BaseActivity", "Waktu Habis")
            showSessionExpiredDialog()
            return true
        }

        return false
    }

    protected open fun logout() {
        stopSessionTimer()
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        preferences.edit {
            remove(KEY_LAST_INTERACTION)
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
