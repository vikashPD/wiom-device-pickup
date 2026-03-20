package com.wiom.partner.devicepickup

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class PhotoFrameOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density

    // Frame dimensions — wider rectangle for netbox
    private val frameRadius = 16 * density
    private val cornerLength = 32 * density
    private val cornerStrokeWidth = 3 * density

    // Colors
    private val overlayColor = Color.argb(160, 0, 0, 0)
    private val cornerColor = Color.WHITE

    // Paints
    private val overlayPaint = Paint().apply { color = overlayColor }
    private val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cornerColor
        style = Paint.Style.STROKE
        strokeWidth = cornerStrokeWidth
        strokeCap = Paint.Cap.ROUND
    }

    private var frameRect = RectF()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val margin = 24 * density
        val frameWidth = w - (margin * 2)
        val frameHeight = frameWidth * 0.65f // aspect ratio for netbox
        val left = margin
        val top = h * 0.35f // position frame in upper-middle area
        frameRect = RectF(left, top, left + frameWidth, top + frameHeight)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        // 1. Draw dark overlay with frame cutout
        val path = Path().apply {
            addRect(0f, 0f, w, h, Path.Direction.CW)
            addRoundRect(frameRect, frameRadius, frameRadius, Path.Direction.CCW)
        }
        path.fillType = Path.FillType.EVEN_ODD
        canvas.drawPath(path, overlayPaint)

        // 2. Draw corner brackets (white L-shapes)
        val fr = frameRect
        val offset = 0f // corners on the frame edge

        // Top-left
        canvas.drawLine(
            fr.left + offset, fr.top + offset + cornerLength,
            fr.left + offset, fr.top + offset,
            cornerPaint
        )
        canvas.drawLine(
            fr.left + offset, fr.top + offset,
            fr.left + offset + cornerLength, fr.top + offset,
            cornerPaint
        )

        // Top-right
        canvas.drawLine(
            fr.right - offset - cornerLength, fr.top + offset,
            fr.right - offset, fr.top + offset,
            cornerPaint
        )
        canvas.drawLine(
            fr.right - offset, fr.top + offset,
            fr.right - offset, fr.top + offset + cornerLength,
            cornerPaint
        )

        // Bottom-left
        canvas.drawLine(
            fr.left + offset, fr.bottom - offset - cornerLength,
            fr.left + offset, fr.bottom - offset,
            cornerPaint
        )
        canvas.drawLine(
            fr.left + offset, fr.bottom - offset,
            fr.left + offset + cornerLength, fr.bottom - offset,
            cornerPaint
        )

        // Bottom-right
        canvas.drawLine(
            fr.right - offset - cornerLength, fr.bottom - offset,
            fr.right - offset, fr.bottom - offset,
            cornerPaint
        )
        canvas.drawLine(
            fr.right - offset, fr.bottom - offset,
            fr.right - offset, fr.bottom - offset - cornerLength,
            cornerPaint
        )
    }
}
