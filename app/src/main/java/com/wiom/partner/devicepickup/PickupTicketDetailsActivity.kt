package com.wiom.partner.devicepickup

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.google.android.material.bottomsheet.BottomSheetDialog

class PickupTicketDetailsActivity : AppCompatActivity() {

    private val scannerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Scanner handles navigation to photo info screen on success
        // Nothing to do here — scanner either navigated forward or user closed it
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make status bar match header color
        window.statusBarColor = getColor(R.color.bg_partner_header)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        setContentView(R.layout.activity_pickup_ticket_details)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Menu button
        findViewById<ImageView>(R.id.btnMenu).setOnClickListener {
            Toast.makeText(this, "Menu clicked", Toast.LENGTH_SHORT).show()
        }

        // Call button
        findViewById<ImageView>(R.id.btnCall).setOnClickListener {
            Toast.makeText(this, "Calling customer...", Toast.LENGTH_SHORT).show()
        }

        // Directions button
        findViewById<ImageView>(R.id.btnDirections).setOnClickListener {
            Toast.makeText(this, "Opening directions...", Toast.LENGTH_SHORT).show()
        }

        // Collapse/expand toggle
        findViewById<LinearLayout>(R.id.btnCollapse).setOnClickListener {
            Toast.makeText(this, "Toggle details", Toast.LENGTH_SHORT).show()
        }

        // Send comment
        findViewById<ImageView>(R.id.btnSendComment).setOnClickListener {
            val commentInput = findViewById<EditText>(R.id.etComment)
            val comment = commentInput.text.toString().trim()
            if (comment.isNotEmpty()) {
                Toast.makeText(this, "Comment sent: $comment", Toast.LENGTH_SHORT).show()
                commentInput.text.clear()
            }
        }

        // Close ticket CTA — opens bottom sheet
        findViewById<TextView>(R.id.btnCloseTicket).setOnClickListener {
            showCloseTicketBottomSheet()
        }

        // Recharge CTA
        findViewById<TextView>(R.id.btnRecharge).setOnClickListener {
            Toast.makeText(this, "Recharge flow...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showCloseTicketBottomSheet() {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_close_ticket, null)

        view.findViewById<TextView>(R.id.btnNo).setOnClickListener {
            dialog.dismiss()
        }

        view.findViewById<TextView>(R.id.btnYes).setOnClickListener {
            dialog.dismiss()
            // Launch scanner
            val intent = Intent(this, DeviceScannerActivity::class.java)
            scannerLauncher.launch(intent)
        }

        dialog.setContentView(view)

        // Make background transparent so rounded corners show
        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.setBackgroundColor(android.graphics.Color.TRANSPARENT)

        dialog.show()
    }
}
