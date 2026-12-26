package com.ogabek17.lucyapp

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class LucyAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Ekran hodisalari shu yerda qayta ishlanadi
    }

    override fun onInterrupt() {
        // Xizmat vaqtincha to'xtatilganda
    }
}
