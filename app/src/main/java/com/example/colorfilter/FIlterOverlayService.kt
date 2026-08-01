package com.example.colorfilter

import android.app.Service
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView

class FilterOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: ImageView? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        removeOverlay()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val mode = intent?.getStringExtra("FILTER_MODE") ?: "DEUTAN"
        val intensity = intent?.getIntExtra("FILTER_INTENSITY", 180) ?: 180

        overlayView = ImageView(this).apply {
            val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.WHITE)
            setImageDrawable(BitmapDrawable(resources, bitmap))
            scaleType = ImageView.ScaleType.FIT_XY
            alpha = intensity / 255f

            colorFilter = ColorMatrixColorFilter(getColorMatrix(mode))
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        windowManager.addView(overlayView, params)

        return START_STICKY
    }

    private fun getColorMatrix(mode: String): ColorMatrix {
        return when (mode) {
            "PROTAN" -> ColorMatrix(floatArrayOf(
                0.567f, 0.433f, 0f, 0f, 0f,
                0.558f, 0.442f, 0f, 0f, 0f,
                0f, 0.242f, 0.758f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))

            "DEUTAN" -> ColorMatrix(floatArrayOf(
                0.625f, 0.375f, 0f, 0f, 0f,
                0.70f, 0.30f, 0f, 0f, 0f,
                0f, 0.30f, 0.70f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))

            "TRITAN" -> ColorMatrix(floatArrayOf(
                0.95f, 0.05f, 0f, 0f, 0f,
                0f, 0.433f, 0.567f, 0f, 0f,
                0f, 0.475f, 0.525f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))

            else -> ColorMatrix()
        }
    }

    private fun removeOverlay() {
        overlayView?.let {
            windowManager.removeView(it)
            overlayView = null
        }
    }

    override fun onDestroy() {
        removeOverlay()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}