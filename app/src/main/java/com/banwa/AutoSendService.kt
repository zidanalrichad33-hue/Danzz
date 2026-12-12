package com.banwa

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.os.Handler
import android.os.Looper

class AutoSendService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val rootNode = rootInActiveWindow ?: return
        val packageName = rootNode.packageName?.toString() ?: ""
        if (packageName.contains("com.whatsapp")) {
            Handler(Looper.getMainLooper()).postDelayed({
                val sendButton = rootNode.findAccessibilityNodeInfosByViewId("com.whatsapp:id/send")
                if (sendButton != null && sendButton.isNotEmpty()) {
                    val btn = sendButton[0]
                    if (btn.isEnabled && btn.isClickable) btn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                } else {
                    findAndClickSendButton(rootNode)
                }
            }, 2000)
        }
    }
    private fun findAndClickSendButton(node: AccessibilityNodeInfo?) {
        if (node == null) return
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                if (child.contentDescription?.toString()?.contains("Send", true) == true || child.contentDescription?.toString()?.contains("Kirim", true) == true) {
                    if (child.isClickable) { child.performAction(AccessibilityNodeInfo.ACTION_CLICK); return }
                }
                findAndClickSendButton(child)
            }
        }
    }
    override fun onInterrupt() {}
}
