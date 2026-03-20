package com.wiom.partner.devicepickup

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

class NetBoxConditionActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PHOTO_PATH = "photo_path"
    }

    private var selectedCondition: Int = -1
    private var selectedAdapter: Int = -1

    private lateinit var conditionOptions: List<LinearLayout>
    private lateinit var conditionRadios: List<ImageView>
    private lateinit var adapterSection: LinearLayout
    private lateinit var adapterOptions: List<LinearLayout>
    private lateinit var adapterRadios: List<ImageView>
    private lateinit var btnNext: TextView
    private lateinit var scrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = getColor(R.color.bg_surface)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        setContentView(R.layout.activity_netbox_condition)

        btnNext = findViewById(R.id.btnNext)
        adapterSection = findViewById(R.id.adapterSection)
        scrollView = findViewById(R.id.scrollView)

        // Load photo thumbnail
        val photoPath = intent.getStringExtra(EXTRA_PHOTO_PATH)
        val ivThumb = findViewById<ImageView>(R.id.ivPhotoThumb)
        if (!photoPath.isNullOrEmpty()) {
            val bitmap = BitmapFactory.decodeFile(photoPath)
            if (bitmap != null) {
                ivThumb.setImageBitmap(bitmap)
            }
        }

        // Back
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Remove photo — go back
        findViewById<ImageView>(R.id.btnRemovePhoto).setOnClickListener { finish() }

        // Condition options
        conditionOptions = listOf(
            findViewById(R.id.optionGood),
            findViewById(R.id.optionMinorDamage),
            findViewById(R.id.optionBroken)
        )
        conditionRadios = listOf(
            findViewById(R.id.radioGood),
            findViewById(R.id.radioMinorDamage),
            findViewById(R.id.radioBroken)
        )

        conditionOptions.forEachIndexed { index, layout ->
            layout.setOnClickListener { selectCondition(index) }
        }

        // Adapter options
        adapterOptions = listOf(
            findViewById(R.id.optionAdapterYes),
            findViewById(R.id.optionAdapterNo)
        )
        adapterRadios = listOf(
            findViewById(R.id.radioAdapterYes),
            findViewById(R.id.radioAdapterNo)
        )

        adapterOptions.forEachIndexed { index, layout ->
            layout.setOnClickListener { selectAdapter(index) }
        }

        // Next CTA — navigate to OTP screen
        btnNext.setOnClickListener {
            startActivity(Intent(this, OtpVerificationActivity::class.java))
        }
    }

    private fun selectCondition(index: Int) {
        selectedCondition = index
        selectedAdapter = -1

        // Update condition cards
        conditionOptions.forEachIndexed { i, layout ->
            if (i == index) {
                layout.setBackgroundResource(R.drawable.bg_option_card_selected)
                conditionRadios[i].setImageResource(R.drawable.ic_radio_checked)
            } else {
                layout.setBackgroundResource(R.drawable.bg_option_card_unselected)
                conditionRadios[i].setImageResource(R.drawable.ic_radio_unchecked)
            }
        }

        // Reset adapter selection
        adapterOptions.forEach { it.setBackgroundResource(R.drawable.bg_option_card_unselected) }
        adapterRadios.forEach { it.setImageResource(R.drawable.ic_radio_unchecked) }

        // Show adapter section and scroll to it
        adapterSection.visibility = View.VISIBLE
        btnNext.visibility = View.GONE

        adapterSection.post {
            scrollView.smoothScrollTo(0, adapterSection.top)
        }
    }

    private fun selectAdapter(index: Int) {
        selectedAdapter = index

        // Update adapter cards
        adapterOptions.forEachIndexed { i, layout ->
            if (i == index) {
                layout.setBackgroundResource(R.drawable.bg_option_card_selected)
                adapterRadios[i].setImageResource(R.drawable.ic_radio_checked)
            } else {
                layout.setBackgroundResource(R.drawable.bg_option_card_unselected)
                adapterRadios[i].setImageResource(R.drawable.ic_radio_unchecked)
            }
        }

        // Show CTA
        btnNext.visibility = View.VISIBLE
    }
}
