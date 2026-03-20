package com.wiom.partner.devicepickup

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

class HelpAdditionalInfoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = getColor(R.color.bg_surface)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        setContentView(R.layout.activity_help_additional_info)

        val photoPath = intent.getStringExtra("photo_path")

        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Take sticker photo CTA — launch camera in help flow step 2
        findViewById<TextView>(R.id.btnTakePhoto).setOnClickListener {
            val intent = Intent(this, NetBoxCameraActivity::class.java)
            intent.putExtra("help_flow", true)
            intent.putExtra("help_step", 2)
            intent.putExtra("photo_path_1", photoPath)
            startActivity(intent)
            finish()
        }

        DevOverlay.attach(this)
    }
}
