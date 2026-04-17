package com.tianshang.skipads

import com.tianshang.skipads.R

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var enableSwitch: Switch
    private lateinit var statusText: TextView
    private lateinit var serviceSwitch: Switch

    companion object {
        private const val PREFS_NAME = "skip_ads_prefs"
        private const val KEY_ENABLED = "enabled"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        enableSwitch = findViewById(R.id.enable_switch)
        statusText = findViewById(R.id.status_text)
        serviceSwitch = findViewById(R.id.service_switch)

        enableSwitch.isChecked = prefs.getBoolean(KEY_ENABLED, true)
        
        enableSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(KEY_ENABLED, isChecked).apply()
            updateStatusText()
        }

        findViewById<Button>(R.id.btn_enable_accessibility).setOnClickListener {
            openAccessibilitySettings()
        }

        findViewById<Button>(R.id.btn_check_status).setOnClickListener {
            refreshStatus()
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        val isAccessibilityEnabled = isAccessibilityServiceEnabled()
        serviceSwitch.isChecked = isAccessibilityEnabled
        
        if (isAccessibilityEnabled) {
            statusText.text = getString(R.string.service_running)
            statusText.setTextColor(getColor(R.color.status_active))
        } else {
            statusText.text = getString(R.string.service_not_enabled)
            statusText.setTextColor(getColor(R.color.status_inactive))
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val accessibilityManager = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_GENERIC
        )

        for (service in enabledServices) {
            val componentName = ComponentName(
                service.resolveInfo.serviceInfo.packageName,
                service.resolveInfo.serviceInfo.name
            )
            if (componentName.flattenToString() == "$packageName/${SkipAdAccessibilityService::class.java.name}") {
                return true
            }
        }
        return false
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }

    private fun updateStatusText() {
        if (enableSwitch.isChecked && isAccessibilityServiceEnabled()) {
            statusText.text = getString(R.string.service_running)
            statusText.setTextColor(getColor(R.color.status_active))
        } else if (!enableSwitch.isChecked) {
            statusText.text = getString(R.string.service_disabled_by_user)
            statusText.setTextColor(getColor(R.color.status_inactive))
        } else {
            statusText.text = getString(R.string.service_not_enabled)
            statusText.setTextColor(getColor(R.color.status_inactive))
        }
    }
}