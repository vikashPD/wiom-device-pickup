package com.wiom.partner.devicepickup

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator

class ScannerOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Scanner viewport dimensions (dp -> px)
    private val density = resources.displayMetrics.density
    private val viewportWidth = (312 * density).toInt()
    private val viewportHeight = (80 * density).toInt()
    private val viewportRadius = 12 * density
    private val cornerLength = 28 * density
    private val cornerStrokeWidth = 3 * density

    // Colors
    private val overlayColor = Color.argb(140, 0, 0, 0) // Dark semi-transparent
    private val viewportBgColor = Color.argb(51, 231, 189, 255) // rgba(231,189,255,0.2)
    private val viewportBorderColor = Color.parseColor("#E8E4F0")
    private val cornerColor = Color.parseColor("#D9008D")
    private val scanLineColor = Color.parseColor("#D9008D")

    // Paints
    private val overlayPaint = Paint().apply { color = overlayColor }
    private val viewportBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = viewportBgColor
    }
    private val viewportBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = viewportBorderColor
        style = Paint.Style.STROKE
        strokeWidth = density
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4DD92B90")
        maskFilter = BlurMaskFilter(12 * density, BlurMaskFilter.Blur.NORMAL)
    }
    private val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cornerColor
        style = Paint.Style.STROKE
        strokeWidth = cornerStrokeWidth
        strokeCap = Paint.Cap.ROUND
    }
    private val scanLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 2 * density
        strokeCap = Paint.Cap.ROUND
    }

    private var viewportRect = RectF()
    private var scanLineY = 0f
    private var scanAnimator: ValueAnimator? = null
    private var isScanning = false

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val left = (w - viewportWidth) / 2f
        val top = h / 2f - viewportHeight / 2f
        viewportRect = RectF(left, top, left + viewportWidth, top + viewportHeight)
    }

    fun startScanAnimation() {
        isScanning = true
        scanAnimator?.cancel()
        scanAnimator = ValueAnimator.ofFloat(viewportRect.top, viewportRect.bottom).apply {
            duration = 1500
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            interpolator = LinearInterpolator()
            addUpdateListener { animation ->
                scanLineY = animation.animatedValue as Float
                invalidate()
            }
        }
        scanAnimator?.start()
    }

    fun stopScanAnimation() {
        isScanning = false
        scanAnimator?.cancel()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Disable hardware acceleration for blur
        setLayerType(LAYER_TYPE_SOFTWARE, null)

        val w = width.toFloat()
        val h = height.toFloat()

        // 1. Draw dark overlay with viewport cutout
        val path = Path().apply {
            addRect(0f, 0f, w, h, Path.Direction.CW)
            addRoundRect(viewportRect, viewportRadius, viewportRadius, Path.Direction.CCW)
        }
        path.fillType = Path.FillType.EVEN_ODD
        canvas.drawPath(path, overlayPaint)

        // 2. Draw glow shadow behind viewport
        canvas.drawRoundRect(viewportRect, viewportRadius, viewportRadius, glowPaint)

        // 3. Draw viewport background
        canvas.drawRoundRect(viewportRect, viewportRadius, viewportRadius, viewportBgPaint)

        // 4. Draw viewport border
        canvas.drawRoundRect(viewportRect, viewportRadius, viewportRadius, viewportBorderPaint)

        // 5. Draw corner brackets (pink L-shapes)
        val offset = 10 * density // offset from viewport edges
        val vr = viewportRect

        // Top-left corner
        canvas.drawLine(
            vr.left - offset, vr.top - offset + cornerLength,
            vr.left - offset, vr.top - offset,
            cornerPaint
        )
        canvas.drawLine(
            vr.left - offset, vr.top - offset,
            vr.left - offset + cornerLength, vr.top - offset,
            cornerPaint
        )

        // Top-right corner
        canvas.drawLine(
            vr.right + offset - cornerLength, vr.top - offset,
            vr.right + offset, vr.top - offset,
            cornerPaint
        )
        canvas.drawLine(
            vr.right + offset, vr.top - offset,
            vr.right + offset, vr.top - offset + cornerLength,
            cornerPaint
        )

        // Bottom-left corner
        canvas.drawLine(
            vr.left - offset, vr.bottom + offset - cornerLength,
            vr.left - offset, vr.bottom + offset,
            cornerPaint
        )
        canvas.drawLine(
            vr.left - offset, vr.bottom + offset,
            vr.left - offset + cornerLength, vr.bottom + offset,
            cornerPaint
        )

        // Bottom-right corner
        canvas.drawLine(
            vr.right + offset - cornerLength, vr.bottom + offset,
            vr.right + offset, vr.bottom + offset,
            cornerPaint
        )
        canvas.drawLine(
            vr.right + offset, vr.bottom + offset,
            vr.right + offset, vr.bottom + offset - cornerLength,
            cornerPaint
        )

        // 6. Draw animated scan line
        if (isScanning && scanLineY >= viewportRect.top && scanLineY <= viewportRect.bottom) {
            val lineMargin = 8 * density
            val alpha = 1f - Math.abs(scanLineY - viewportRect.centerY()) / (viewportRect.height() / 2f)
            scanLinePaint.shader = LinearGradient(
                viewportRect.left + lineMargin, scanLineY,
                viewportRect.right - lineMargin, scanLineY,
                intArrayOf(
                    Color.argb(0, 217, 0, 141),
                    Color.argb((200 * alpha).toInt(), 217, 0, 141),
                    Color.argb((200 * alpha).toInt(), 217, 0, 141),
                    Color.argb(0, 217, 0, 141)
                ),
                floatArrayOf(0f, 0.2f, 0.8f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawLine(
                viewportRect.left + lineMargin, scanLineY,
                viewportRect.right - lineMargin, scanLineY,
                scanLinePaint
            )
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        scanAnimator?.cancel()
    }
}
