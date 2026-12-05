package com.example.clockwall

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import android.view.View
import android.view.View.MeasureSpec
import android.webkit.WebView

class ClockWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = ClockEngine()

    inner class ClockEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var web: WebView? = null
        private var visible = false
        private val frame = object : Runnable {
            override fun run() { drawFrame(); if (visible) handler.postDelayed(this, 33) }
        }

        @SuppressLint("SetJavaScriptEnabled")
        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            web = WebView(applicationContext).apply {
                setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                setBackgroundColor(Color.TRANSPARENT)
                settings.javaScriptEnabled = true
                loadUrl("file:///android_asset/index.html")
            }
        }

        override fun onSurfaceChanged(h: SurfaceHolder, f: Int, w: Int, ht: Int) {
            web?.apply {
                measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(ht, MeasureSpec.EXACTLY))
                layout(0, 0, w, ht)
            }
            drawFrame()
        }

        override fun onVisibilityChanged(v: Boolean) {
            visible = v
            handler.removeCallbacks(frame)
            if (v) { web?.onResume(); handler.post(frame) } else web?.onPause()
        }

        private fun drawFrame() {
            val c = surfaceHolder.lockCanvas() ?: return
            try { web?.draw(c) } finally { surfaceHolder.unlockCanvasAndPost(c) }
        }

        override fun onDestroy() {
            visible = false; handler.removeCallbacks(frame); web?.destroy(); web = null
            super.onDestroy()
        }
    }
}
