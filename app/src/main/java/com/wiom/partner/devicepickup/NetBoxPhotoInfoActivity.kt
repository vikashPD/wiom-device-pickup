package com.wiom.partner.devicepickup

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

class NetBoxPhotoInfoActivity : AppCompatActivity() {

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val photoPath = result.data?.getStringExtra(NetBoxCameraActivity.EXTRA_PHOTO_PATH)
            if (!photoPath.isNullOrEmpty()) {
                Toast.makeText(this, "Photo saved!", Toast.LENGTH_SHORT).show()
                // TODO: Navigate to next step (netbox condition)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Light status bar with surface background
        window.statusBarColor = getColor(R.color.bg_surface)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        setContentView(R.layout.activity_netbox_photo_info)

        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Take photo CTA — launch camera
        findViewById<TextView>(R.id.btnTakePhoto).setOnClickListener {
            val intent = Intent(this, NetBoxCameraActivity::class.java)
            cameraLauncher.launch(intent)
        }
    }
}
