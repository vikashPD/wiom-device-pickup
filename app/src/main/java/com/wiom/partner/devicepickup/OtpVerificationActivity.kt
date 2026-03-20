package com.wiom.partner.devicepickup

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

class OtpVerificationActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = getColor(R.color.bg_surface)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        setContentView(R.layout.activity_otp_verification)

        // Generate random 4-digit OTP
        val otp = (1000..9999).random().toString()
        findViewById<TextView>(R.id.otpDigit1).text = otp[0].toString()
        findViewById<TextView>(R.id.otpDigit2).text = otp[1].toString()
        findViewById<TextView>(R.id.otpDigit3).text = otp[2].toString()
        findViewById<TextView>(R.id.otpDigit4).text = otp[3].toString()

        // Close button
        findViewById<ImageView>(R.id.btnClose).setOnClickListener {
            finish()
        }

        // Read OTP mode from SharedPreferences
        val prefs = getSharedPreferences("device_pickup_prefs", MODE_PRIVATE)
        val otpMode = prefs.getInt("otp_mode", 0)

        val btnOtpManual = findViewById<TextView>(R.id.btnOtpManual)

        if (otpMode == 1) {
            // Manual mode: show the manual confirm button, no auto-navigate
            btnOtpManual.visibility = View.VISIBLE
            btnOtpManual.setOnClickListener {
                startActivity(Intent(this, PickupSuccessActivity::class.java))
                finish()
            }
        } else {
            // Auto mode: auto-navigate to success screen after 5 seconds
            btnOtpManual.visibility = View.GONE
            handler.postDelayed({
                startActivity(Intent(this, PickupSuccessActivity::class.java))
                finish()
            }, 5000)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
