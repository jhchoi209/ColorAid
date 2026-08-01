package com.example.colorfilter

import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private lateinit var mediaProjectionManager: MediaProjectionManager
    private val SCREEN_CAPTURE_REQUEST = 1001

    // 필터 강도 (0~255)
    private var intensity = 180

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mediaProjectionManager =
            getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        // 앱 시작 시 기본 필터 실행
        startFilter("DEUTAN")
    }

    fun startFilter(mode: String) {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }

        requestScreenCapture()

        val serviceIntent = Intent(this, FilterOverlayService::class.java).apply {
            putExtra("FILTER_MODE", mode)
            putExtra("FILTER_INTENSITY", intensity)
        }

        startService(serviceIntent)
    }

    fun stopFilter() {
        stopService(Intent(this, FilterOverlayService::class.java))
    }

    private fun requestScreenCapture() {
        val captureIntent = mediaProjectionManager.createScreenCaptureIntent()
        startActivityForResult(captureIntent, SCREEN_CAPTURE_REQUEST)
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == SCREEN_CAPTURE_REQUEST &&
            resultCode == RESULT_OK &&
            data != null
        ) {
            // 다음 단계에서 MediaProjection 연결 예정
        }
    }
}