package com.wiom.partner.devicepickup

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class DeviceScannerActivity : AppCompatActivity() {

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
        const val EXTRA_SCANNED_VALUE = "scanned_value"
    }

    private lateinit var cameraPreview: PreviewView
    private lateinit var scannerOverlay: ScannerOverlayView
    private lateinit var btnStartScan: TextView
    private lateinit var tvScanError: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var scanAttempt = 0
    private var scanMode = 1 // default: fail_then_success
    private var dialogShown = false // tracks if fail dialog was shown (for mode 2 retry)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Immersive fullscreen
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContentView(R.layout.activity_device_scanner)

        cameraPreview = findViewById(R.id.cameraPreview)
        scannerOverlay = findViewById(R.id.scannerOverlay)
        btnStartScan = findViewById(R.id.btnStartScan)
        tvScanError = findViewById(R.id.tvScanError)

        // Read scan mode from SharedPreferences
        val prefs = getSharedPreferences("device_pickup_prefs", MODE_PRIVATE)
        scanMode = prefs.getInt("scan_mode", 1)

        // Close button
        findViewById<ImageView>(R.id.btnClose).setOnClickListener {
            finish()
        }

        // Start scan CTA
        btnStartScan.setOnClickListener {
            startScanAttempt()
        }

        // Check camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
        }
    }

    private fun startScanAttempt() {
        scanAttempt++

        // Hide error if visible
        tvScanError.visibility = View.GONE

        // Show scanning state
        scannerOverlay.startScanAnimation()
        btnStartScan.text = "स्कैन हो रहा है..."
        btnStartScan.alpha = 0.5f
        btnStartScan.isEnabled = false

        handler.postDelayed({
            scannerOverlay.stopScanAnimation()

            when (scanMode) {
                0 -> {
                    // Mode 0: Always succeed immediately
                    navigateToSuccess()
                }
                1 -> {
                    // Mode 1: Fail first attempt, succeed on second
                    if (scanAttempt == 1) {
                        showScanError()
                    } else {
                        navigateToSuccess()
                    }
                }
                2 -> {
                    // Mode 2: Fail 3 times, show popup on 4th attempt
                    if (dialogShown) {
                        // After dialog retry, next scan succeeds
                        navigateToSuccess()
                    } else if (scanAttempt <= 3) {
                        // First 3 attempts: show error toast + retry CTA
                        showScanError()
                    } else {
                        // 4th attempt: show the scan failed dialog
                        showScanFailedDialog()
                    }
                }
            }
        }, 800)
    }

    private fun showScanError() {
        tvScanError.visibility = View.VISIBLE
        btnStartScan.text = getString(R.string.scanner_retry_cta)
        btnStartScan.alpha = 1f
        btnStartScan.isEnabled = true
    }

    private fun navigateToSuccess() {
        val intent = Intent(this, NetBoxPhotoInfoActivity::class.java)
        intent.putExtra("scanned_value", "NETBOX-2024-QR789")
        startActivity(intent)
        // Also set result for calling activity
        val resultIntent = Intent().apply {
            putExtra(EXTRA_SCANNED_VALUE, "NETBOX-2024-QR789")
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    private fun showScanFailedDialog() {
        btnStartScan.alpha = 1f
        btnStartScan.isEnabled = true
        btnStartScan.text = getString(R.string.scanner_retry_cta)

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_scan_failed)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.setCancelable(false)

        // Retry button: dismiss dialog, reset attempts so next scan succeeds
        dialog.findViewById<TextView>(R.id.btnRetry).setOnClickListener {
            dialogShown = true
            scanAttempt = 0
            dialog.dismiss()
        }

        // Help link — enter help flow
        dialog.findViewById<TextView>(R.id.btnHelp).setOnClickListener {
            dialog.dismiss()
            val helpIntent = Intent(this, HelpInfoActivity::class.java)
            startActivity(helpIntent)
            finish()
        }

        dialog.show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera()
            } else {
                Toast.makeText(this, R.string.camera_permission_required, Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            // Preview only — scanning is simulated
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(cameraPreview.surfaceProvider)
            }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview)
            } catch (e: Exception) {
                Toast.makeText(this, "Camera error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
