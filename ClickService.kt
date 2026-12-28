package com.example.autoclicker

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Path
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class ClickService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var px = 0f
    private var py = 0f
    private var interval = 500L

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                "com.example.autoclicker.START" -> {
                    px = intent.getFloatExtra("x", 0f)
                    py = intent.getFloatExtra("y", 0f)
                    interval = intent.getLongExtra("interval", 500L).coerceIn(100L, 1000L)
                    running = true
                    handler.removeCallbacks(clickRunnable)
                    handler.post(clickRunnable)
                }
                "com.example.autoclicker.STOP" -> {
                    running = false
                    handler.removeCallbacks(clickRunnable)
                }
            }
        }
    }

    private val clickRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            val path = Path().apply { moveTo(px, py) }
            val gesture = android.accessibilityservice.GestureDescription.Builder()
                .addStroke(android.accessibilityservice.GestureDescription.StrokeDescription(path, 0, 45))
                .build()
            dispatchGesture(gesture, null, null)
            handler.postDelayed(this, interval)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        val filter = IntentFilter().apply {
            addAction("com.example.autoclicker.START")
            addAction("com.example.autoclicker.STOP")
        }
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else registerReceiver(receiver, filter)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {
        running = false
        handler.removeCallbacks(clickRunnable)
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(clickRunnable)
        try { unregisterReceiver(receiver) } catch (_: Exception) {}
        super.onDestroy()
    }
}
