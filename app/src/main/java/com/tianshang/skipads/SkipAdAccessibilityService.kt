package com.tianshang.skipads

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.SharedPreferences
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class SkipAdAccessibilityService : AccessibilityService() {

    private lateinit var prefs: SharedPreferences
    private var isEnabled = true
    private val handler = Handler(Looper.getMainLooper())
    private var lastPackageName: String? = null
    private var lastClickTime: Long = 0
    private var currentThreshold = DEFAULT_THRESHOLD
    private var screenWidth = 0
    private var screenHeight = 0

    companion object {
        private const val PREFS_NAME = "skip_ads_prefs"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_THRESHOLD = "click_threshold"
        
        private const val DEFAULT_THRESHOLD = 60
        
        // 严格关键词
        private val SKIP_KEYWORDS = listOf(
            "跳过", "SKIP", "skip"
        )
        
        // 包含关键词（放宽匹配）
        private val SKIP_CONTAINS_KEYWORDS = listOf(
            "跳过", "skip", "跳过广告", "skip ad"
        )
        
        // 否定关键词
        private val NEGATIVE_KEYWORDS = listOf(
            "保存", "取消", "确认", "提交", "发送",
            "删除", "关闭键盘", "退出", "拒绝", "同意",
            "确定", "下一步", "上一步", "返回"
        )
        
        // 倒计时关键词
        private val COUNTDOWN_KEYWORDS = listOf(
            "秒", "s", "seconds", "可跳过", "后可跳"
        )
        
        // 正常操作关键词（存在时降低置信度）
        private val NORMAL_ACTION_KEYWORDS = listOf(
            "提交", "保存", "发送", "确认", "确定", "next", "submit", "save", "send", "confirm"
        )
        
        // 点击冷却时间
        private const val CLICK_DELAY_MS = 500L
        private const val CLICK_COOLDOWN_MS = 3000L
        
        // 置信度分数配置
        private const val SCORE_STRICT_MATCH = 40      // 文本严格匹配
        private const val SCORE_CONTAINS_MATCH = 20   // 文本包含匹配
        private const val SCORE_AT_EDGE = 15          // 在屏幕边缘
        private const val SCORE_SMALL_BUTTON = 10     // 小尺寸按钮
        private const val SCORE_COUNTDOWN = 30      // 存在倒计时
        private const val SCORE_SYSTEM_DIALOG = 25    // 系统对话框
        private const val SCORE_HAS_NORMAL_ACTION = -50   // 有正常操作按钮（扣分）
    }

    private fun log(msg: String) {
        android.util.Log.d("TianShangSkipAd", msg)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        isEnabled = prefs.getBoolean(KEY_ENABLED, true)
        currentThreshold = prefs.getInt(KEY_THRESHOLD, DEFAULT_THRESHOLD)
        
        // 获取屏幕尺寸
        val metrics = resources.displayMetrics
        screenWidth = metrics.widthPixels
        screenHeight = metrics.heightPixels

        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 100
        }
        log("Service connected, isEnabled: $isEnabled, threshold: $currentThreshold")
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
                    log("Window changed: $packageName")
                    lastPackageName = packageName
                    lastClickTime = 0
                    scheduleClick()
                }
            }
        }
    }

    private fun scheduleClick() {
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            try {
                performClickIfSkipButtonFound()
            } catch (e: Exception) {
                log("Error in scheduleClick: ${e.message}")
            }
        }, CLICK_DELAY_MS)
    }

    private fun performClickIfSkipButtonFound() {
        log("=== Start find skip button ===")

        val rootNode = rootInActiveWindow
        if (rootNode == null) {
            log("rootInActiveWindow is null")
            return
        }

        try {
            // 检查是否有正常操作关键词
            val hasNormalAction = hasNormalActionKeywords(rootNode)
            log("Has normal action buttons: $hasNormalAction")
            
            // 检查是否有倒计时
            val hasCountdown = hasCountdownText(rootNode)
            log("Has countdown: $hasCountdown")

            val result = findBestSkipButton(rootNode, hasNormalAction, hasCountdown)
            val skipNode = result.first
            val score = result.second
            
            if (skipNode != null) {
                if (score >= currentThreshold) {
                    try {
                        val bounds = Rect()
                        skipNode.getBoundsInScreen(bounds)
                        
                        if (bounds.width() == 0 || bounds.height() == 0) {
                            log("Invalid bounds, skipping")
                            skipNode.recycle()
                            return
                        }
                        
                        val x = (bounds.left + bounds.right) / 2f
                        val y = (bounds.top + bounds.bottom) / 2f
                        log("Found button score=$score threshold=$currentThreshold, clicking at ($x, $y)")

                        val clickResult = skipNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        log("Click result: $clickResult")

                        if (clickResult) {
                            lastClickTime = System.currentTimeMillis()
                            log("Click SUCCESS")
                        }
                        skipNode.recycle()
                    } catch (e: Exception) {
                        log("Click error: ${e.message}")
                        skipNode.recycle()
                    }
                } else {
                    log("Score $score below threshold $currentThreshold, skipping")
                    skipNode.recycle()
                }
            } else {
                log("No skip button found")
            }
        } catch (e: Exception) {
            log("Error finding button: ${e.message}")
        } finally {
            try { rootNode.recycle() } catch (e: Exception) {}
        }
    }

    // 查找最佳跳过按钮并计算置信度
    private fun findBestSkipButton(
        rootNode: AccessibilityNodeInfo,
        hasNormalAction: Boolean,
        hasCountdown: Boolean
    ): Pair<AccessibilityNodeInfo?, Int> {
        
        var bestNode: AccessibilityNodeInfo? = null
        var bestScore = 0

        // 遍历所有潜在按钮
        for (keyword in SKIP_CONTAINS_KEYWORDS) {
            try {
                val nodes = rootNode.findAccessibilityNodeInfosByText(keyword)
                if (nodes.isEmpty()) continue
                
                log("Found ${nodes.size} nodes for '$keyword'")

                for (node in nodes) {
                    try {
                        val score = calculateConfidence(
                            node, hasNormalAction, hasCountdown, false
                        )
                        log("Node '$keyword' score: $score")
                        
                        if (score > bestScore) {
                            bestNode?.recycle()
                            bestNode = node
                            bestScore = score
                        } else {
                            node.recycle()
                        }
                    } catch (e: Exception) {
                        try { node.recycle() } catch (e: Exception) {}
                    }
                }
            } catch (e: Exception) {
                log("Error finding: ${e.message}")
            }
        }

        return bestNode to bestScore
    }

    // 计算置信度分数
    private fun calculateConfidence(
        node: AccessibilityNodeInfo,
        hasNormalAction: Boolean,
        hasCountdown: Boolean,
        isSystemDialog: Boolean
    ): Int {
        var score = 0
        val features = mutableListOf<String>()
        
        try {
            val text = node.text?.toString()?.trim() ?: ""
            val desc = node.contentDescription?.toString()?.trim() ?: ""
            val combined = "$text $desc"
            
            // 1. 文本匹配分数
            val isStrictMatch = text.equals("跳过", ignoreCase = true) || 
                         text.equals("SKIP", ignoreCase = true) ||
                         text.equals("skip", ignoreCase = true) ||
                         desc.equals("跳过", ignoreCase = true) ||
                         desc.equals("SKIP", ignoreCase = true)
            
            if (isStrictMatch) {
                score += SCORE_STRICT_MATCH
                features.add("strict_match")
            } else if (combined.contains("跳过") || combined.contains("skip")) {
                score += SCORE_CONTAINS_MATCH
                features.add("contains")
            }
            
            // 2. 位置边缘分数
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            if (isAtEdge(bounds)) {
                score += SCORE_AT_EDGE
                features.add("at_edge")
            }
            
            // 3. 尺寸分数（小按钮）
            if (isSmallButton(bounds)) {
                score += SCORE_SMALL_BUTTON
                features.add("small_button")
            }
            
            // 4. 倒计时分数
            if (hasCountdown) {
                score += SCORE_COUNTDOWN
                features.add("countdown")
            }
            
            // 5. 系统对话框分数
            if (isSystemDialog) {
                score += SCORE_SYSTEM_DIALOG
                features.add("system_dialog")
            }
            
            // 6. 扣分：有正常操作按钮
            if (hasNormalAction) {
                score += SCORE_HAS_NORMAL_ACTION
                features.add("normal_action(-50)")
            }
            
            // 7. 否定关键词检查
            if (hasNegativeKeyword(text) || hasNegativeKeyword(desc)) {
                return 0
            }
            
        } catch (e: Exception) {
            log("Error calculating confidence: ${e.message}")
        }
        
        log("Final score: $score, features: $features")
        return score.coerceIn(0, 100)
    }

    // 检查是否在屏幕边缘
    private fun isAtEdge(bounds: Rect): Boolean {
        if (screenWidth == 0 || screenHeight == 0) return false
        
        val marginX = screenWidth * 0.15f  // 15% 边缘
        val marginY = screenHeight * 0.15f
        
        return bounds.left <= marginX || 
               bounds.right >= screenWidth - marginX ||
               bounds.top <= marginY || 
               bounds.bottom >= screenHeight - marginY
    }

    // 检查是否小按钮
    private fun isSmallButton(bounds: Rect): Boolean {
        val density = resources.displayMetrics.density
        val minWidth = (40 * density).toInt()
        val maxWidth = (150 * density).toInt()
        val minHeight = (25 * density).toInt()
        val maxHeight = (80 * density).toInt()
        
        return bounds.width() in minWidth..maxWidth && 
               bounds.height() in minHeight..maxHeight
    }

    // 检查是否有倒计时文本
    private fun hasCountdownText(rootNode: AccessibilityNodeInfo): Boolean {
        for (keyword in COUNTDOWN_KEYWORDS) {
            try {
                val nodes = rootNode.findAccessibilityNodeInfosByText(keyword)
                if (nodes.isNotEmpty()) {
                    for (node in nodes) {
                        try {
                            val text = node.text?.toString() ?: ""
                            if (text.matches(Regex(".*\\d+.*秒.*")) ||
                                text.matches(Regex(".*\\d+s.*"))) {
                                node.recycle()
                                return true
                            }
                        } catch (e: Exception) {
                        } finally {
                            try { node.recycle() } catch (e: Exception) {}
                        }
                    }
                }
            } catch (e: Exception) {}
        }
        return false
    }

    // 检查是否有正常操作按钮
    private fun hasNormalActionKeywords(rootNode: AccessibilityNodeInfo): Boolean {
        for (keyword in NORMAL_ACTION_KEYWORDS) {
            try {
                val nodes = rootNode.findAccessibilityNodeInfosByText(keyword)
                if (nodes.isNotEmpty()) {
                    for (node in nodes) {
                        try { node.recycle() } catch (e: Exception) {}
                    }
                    return true
                }
            } catch (e: Exception) {}
        }
        return false
    }

    private fun hasNegativeKeyword(text: String): Boolean {
        val upper = text.uppercase()
        return NEGATIVE_KEYWORDS.any { upper.contains(it.uppercase()) }
    }

    // 设置置信度阈值
    fun setThreshold(threshold: Int) {
        currentThreshold = threshold.coerceIn(0, 100)
        prefs.edit().putInt(KEY_THRESHOLD, currentThreshold).apply()
        log("Set threshold to: $currentThreshold")
    }
    
    fun getThreshold(): Int = currentThreshold

    override fun onInterrupt() {
        log("Service interrupted")
    }

    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        log("setEnabled: $enabled")
    }

    fun isServiceEnabled(): Boolean = isEnabled

    override fun onDestroy() {
        super.onDestroy()
        log("Service destroyed")
    }
}