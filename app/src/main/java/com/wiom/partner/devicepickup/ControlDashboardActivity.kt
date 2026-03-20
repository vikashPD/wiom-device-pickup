package com.wiom.partner.devicepickup

import android.content.Intent
import android.os.Bundle
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

class ControlDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = getColor(R.color.bg_surface)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        setContentView(R.layout.activity_control_dashboard)

        val rgScanMode = findViewById<RadioGroup>(R.id.rgScanMode)
        val rgOtpMode = findViewById<RadioGroup>(R.id.rgOtpMode)
        val btnLaunchApp = findViewById<TextView>(R.id.btnLaunchApp)

        // Load saved preferences
        val prefs = getSharedPreferences("device_pickup_prefs", MODE_PRIVATE)
        val savedScanMode = prefs.getInt("scan_mode", 1) // default: fail_then_success
        val savedOtpMode = prefs.getInt("otp_mode", 0)   // default: auto

        // Restore scan mode selection
        when (savedScanMode) {
            0 -> rgScanMode.check(R.id.rbScanSuccess)
            1 -> rgScanMode.check(R.id.rbScanFailThenSuccess)
            2 -> rgScanMode.check(R.id.rbScanFail3Times)
        }

        // Restore OTP mode selection
        when (savedOtpMode) {
            0 -> rgOtpMode.check(R.id.rbOtpAuto)
            1 -> rgOtpMode.check(R.id.rbOtpManual)
        }

        // Update radio button drawables on selection change
        updateRadioDrawables(rgScanMode)
        updateRadioDrawables(rgOtpMode)

        rgScanMode.setOnCheckedChangeListener { group, _ -> updateRadioDrawables(group) }
        rgOtpMode.setOnCheckedChangeListener { group, _ -> updateRadioDrawables(group) }

        // Launch button
        btnLaunchApp.setOnClickListener {
            // Save selections
            val scanMode = when (rgScanMode.checkedRadioButtonId) {
                R.id.rbScanSuccess -> 0
                R.id.rbScanFailThenSuccess -> 1
                R.id.rbScanFail3Times -> 2
                else -> 1
            }
            val otpMode = when (rgOtpMode.checkedRadioButtonId) {
                R.id.rbOtpAuto -> 0
                R.id.rbOtpManual -> 1
                else -> 0
            }

            prefs.edit()
                .putInt("scan_mode", scanMode)
                .putInt("otp_mode", otpMode)
                .apply()

            // Launch the ticket details screen
            startActivity(Intent(this, PickupTicketDetailsActivity::class.java))
        }
    }

    private fun updateRadioDrawables(group: RadioGroup) {
        for (i in 0 until group.childCount) {
            val rb = group.getChildAt(i) as? RadioButton ?: continue
            val drawableRes = if (rb.isChecked) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked
            rb.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, drawableRes, 0)
        }
    }
}
