package com.talkcalc.accessibility

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager as AndroidA11yManager

class AccessibilityManager(private val context: Context) {

    private val a11yManager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AndroidA11yManager

    fun isTalkBackActive(): Boolean {
        if (a11yManager == null || !a11yManager.isEnabled) return false
        val enabledServices = a11yManager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_SPOKEN)
        return enabledServices.isNotEmpty()
    }

    fun isTouchExplorationEnabled(): Boolean {
        return a11yManager?.isTouchExplorationEnabled == true
    }

    fun sendAccessibilityAnnouncement(message: String) {
        if (a11yManager == null || !a11yManager.isEnabled || message.isBlank()) return
        val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_ANNOUNCEMENT).apply {
            className = javaClass.name
            packageName = context.packageName
            contentDescription = message
        }
        try {
            a11yManager.sendAccessibilityEvent(event)
        } catch (_: Exception) {}
    }
}
