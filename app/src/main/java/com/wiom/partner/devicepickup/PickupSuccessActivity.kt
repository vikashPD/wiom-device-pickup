package com.wiom.partner.devicepickup

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

class PickupSuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = getColor(R.color.bg_surface)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        setContentView(R.layout.activity_pickup_success)
    }

    @Deprecated("Use OnBackPressedDispatcher")
    override fun onBackPressed() {
        // Go all the way back to ticket details
        super.onBackPressed()
        finishAffinity()
    }
}
