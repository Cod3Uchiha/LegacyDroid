package com.cod3uchiha.legacydroid
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
class LegacyAccessibilityService : AccessibilityService() {
 override fun onServiceConnected() { super.onServiceConnected(); LegacyAccessibilityServiceHolder.instance = this }
 override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
 override fun onInterrupt() {}
 fun goBack() = performGlobalAction(GLOBAL_ACTION_BACK)
 fun goHome() = performGlobalAction(GLOBAL_ACTION_HOME)
 fun showRecents() = performGlobalAction(GLOBAL_ACTION_RECENTS)
 override fun onDestroy() { if (LegacyAccessibilityServiceHolder.instance === this) LegacyAccessibilityServiceHolder.instance = null; super.onDestroy() }
}
