package com.wiom.partner.devicepickup

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

class PhotoConfirmationActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PHOTO_PATH = "photo_path"
    }

    private var photoPath: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Light status bar
        window.statusBarColor = getColor(R.color.bg_surface)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        setContentView(R.layout.activity_photo_confirmation)

        photoPath = intent.getStringExtra(EXTRA_PHOTO_PATH)

        // Load captured photo
        val ivPhoto = findViewById<ImageView>(R.id.ivCapturedPhoto)
        if (!photoPath.isNullOrEmpty()) {
            val bitmap = BitmapFactory.decodeFile(photoPath)
            if (bitmap != null) {
                ivPhoto.setImageBitmap(bitmap)
            }
        }

        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Remove photo — go back to retake
        findViewById<ImageView>(R.id.btnRemovePhoto).setOnClickListener {
            finish()
        }

        // Confirm photo CTA — route based on flow
        val helpFlow = intent.getBooleanExtra("help_flow", false)
        val helpStep = intent.getIntExtra("help_step", 0)

        findViewById<TextView>(R.id.btnConfirmPhoto).setOnClickListener {
            if (helpFlow && helpStep == 1) {
                // Help flow step 1: go to additional info screen for second photo
                val nextIntent = Intent(this, HelpAdditionalInfoActivity::class.java)
                nextIntent.putExtra("photo_path", photoPath)
                startActivity(nextIntent)
            } else if (helpFlow && helpStep == 2) {
                // Help flow step 2: both photos done, go to condition screen
                val nextIntent = Intent(this, NetBoxConditionActivity::class.java)
                nextIntent.putExtra(NetBoxConditionActivity.EXTRA_PHOTO_PATH,
                    intent.getStringExtra("photo_path_1") ?: photoPath)
                nextIntent.putExtra("photo_path_2", photoPath)
                startActivity(nextIntent)
            } else {
                // Normal flow: go to condition screen
                val nextIntent = Intent(this, NetBoxConditionActivity::class.java)
                nextIntent.putExtra(NetBoxConditionActivity.EXTRA_PHOTO_PATH, photoPath)
                startActivity(nextIntent)
            }
        }
    }
}
