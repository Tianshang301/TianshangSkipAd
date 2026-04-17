package com.tianshang.skipads

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class SkipAdAccessibilityService : AccessibilityService() {

    private lateinit var prefs: SharedPreferences
    private var isEnabled = true
    private val handler = Handler(Looper.getMainLooper())
    private var lastPackageName: String? = null

    private var isInStartupWindow = false
    private var startupWindowPackage: String? = null
    private var startupWindowStartTime: Long = 0
    private var retryCount = 0

    companion object {
        private const val PREFS_NAME = "skip_ads_prefs"
        private const val KEY_ENABLED = "enabled"

        private val SKIP_KEYWORDS = listOf(
            "跳过", "SKIP", "skip", "跳過"
        )

        private const val STARTUP_WINDOW_MS = 2000L
        private const val DETECTION_DELAY_MS = 300L
        private const val RETRY_INTERVAL_MS = 500L
        private const val MAX_RETRY_COUNT = 3
    }

    private fun log(msg: String) {
        android.util.Log.d("TianShangSkipAd", msg)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        isEnabled = prefs.getBoolean(KEY_ENABLED, true)

        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 100
        }
        log("Service connected, isEnabled: $isEnabled")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isEnabled) return
        if (event == null) return

        val eventType = event.eventType
        val packageName = event.packageName?.toString() ?: return

        if (packageName == this.packageName) return

        when (eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                if (packageName != lastPackageName) {
                    log("App switched to: $packageName")
                    lastPackageName = packageName
                    startStartupWindow(packageName)
                }
            }
        }
    }

    private fun startStartupWindow(packageName: String) {
        handler.removeCallbacksAndMessages(null)
        isInStartupWindow = true
        startupWindowPackage = packageName
        startupWindowStartTime = System.currentTimeMillis()
        retryCount = 0
        log("Startup window started for: $packageName")

        handler.postDelayed({
            performStartupDetection()
        }, DETECTION_DELAY_MS)
    }

    private fun performStartupDetection() {
        if (!isInStartupWindow) {
            log("Not in startup window")
            return
        }

        if (System.currentTimeMillis() - startupWindowStartTime > STARTUP_WINDOW_MS) {
            closeStartupWindow()
            log("Startup window timeout")
            return
        }

        log("Detection attempt: ${retryCount + 1}")

        val rootNode = rootInActiveWindow
        if (rootNode == null) {
            scheduleRetry()
            return
        }

        val packageName = startupWindowPackage ?: run {
            rootNode.recycle()
            closeStartupWindow()
            return
        }

        try {
            val skipNode = findSkipNode(rootNode)

            if (skipNode != null) {
                try {
                    val bounds = android.graphics.Rect()
                    skipNode.getBoundsInScreen(bounds)

                    if (bounds.width() == 0 || bounds.height() == 0) {
                        skipNode.recycle()
                        scheduleRetry()
                        return
                    }

                    val x = (bounds.left + bounds.right) / 2f
                    val y = (bounds.top + bounds.bottom) / 2f
                    log("Found skip button, clicking at ($x, $y)")

                    val clickResult = skipNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    if (clickResult) {
                        log("Click SUCCESS")
                        closeStartupWindow()
                    } else {
                        skipNode.recycle()
                        scheduleRetry()
                    }
                } catch (e: Exception) {
                    log("Click error: ${e.message}")
                    skipNode.recycle()
                    scheduleRetry()
                }
            } else {
                log("No skip button found")
                scheduleRetry()
            }
        } catch (e: Exception) {
            log("Detection error: ${e.message}")
            scheduleRetry()
        } finally {
            try { rootNode.recycle() } catch (e: Exception) {}
        }
    }

    private fun scheduleRetry() {
        if (!isInStartupWindow) return

        retryCount++
        if (retryCount >= MAX_RETRY_COUNT) {
            closeStartupWindow()
            log("Max retries reached")
            return
        }

        log("Retry $retryCount / $MAX_RETRY_COUNT")
        handler.postDelayed({
            performStartupDetection()
        }, RETRY_INTERVAL_MS)
    }

    private fun closeStartupWindow() {
        isInStartupWindow = false
        startupWindowPackage = null
        handler.removeCallbacksAndMessages(null)
        log("Startup window closed")
    }

    private fun findSkipNode(rootNode: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        for (keyword in SKIP_KEYWORDS) {
            try {
                val nodes = rootNode.findAccessibilityNodeInfosByText(keyword)
                if (nodes.isNullOrEmpty()) continue

                log("Found ${nodes.size} nodes for '$keyword'")

                for (node in nodes) {
                    if (node.isClickable) {
                        val text = node.text?.toString() ?: ""
                        val desc = node.contentDescription?.toString() ?: ""
                        val combined = "$text $desc"

                        if (keyword.equals(text, ignoreCase = true) ||
                            keyword.equals(desc, ignoreCase = true) ||
                            combined.contains(keyword)) {

                            for (n in nodes) {
                                if (n != node) try { n.recycle() } catch (e: Exception) {}
                            }
                            return node
                        }
                    }
                }

                for (node in nodes) {
                    try { node.recycle() } catch (e: Exception) {}
                }
            } catch (e: Exception) {
                log("Error finding: ${e.message}")
            }
        }
        return null
    }

    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        log("setEnabled: $enabled")
    }

    fun isServiceEnabled(): Boolean = isEnabled

    override fun onInterrupt() {
        log("Service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        log("Service destroyed")
    }
}