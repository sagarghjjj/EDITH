package com.edith.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class EdithAccess : AccessibilityService() {
    override fun onServiceConnected() { live = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { live = null; super.onDestroy() }

    private fun swipe(from: Float, to: Float) {
        val m = resources.displayMetrics
        val path = Path()
        path.moveTo(m.widthPixels / 2f, m.heightPixels * from)
        path.lineTo(m.widthPixels / 2f, m.heightPixels * to)
        dispatchGesture(GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 300)).build(), null, null)
    }

    private fun tap(label: String): Boolean {
        var node: AccessibilityNodeInfo? =
            rootInActiveWindow?.findAccessibilityNodeInfosByText(label)?.firstOrNull()
        while (node != null && !node.isClickable) node = node.parent
        return node?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
    }

    companion object {
        private var live: EdithAccess? = null
        private val risky = Regex("pay|send|buy|order|delete|transfer|confirm|install|allow")

        fun run(cmd: String, out: SpeechOutput): Boolean {
            val isTap = cmd.startsWith("tap ") || cmd.startsWith("click ")
            if (!isTap && cmd !in listOf("go back", "go home", "scroll down", "scroll up")) return false
            val s = live
            if (s == null) {
                out.speak("Turn on EDITH in accessibility settings")
                return true
            }
            when (cmd) {
                "go back" -> s.performGlobalAction(GLOBAL_ACTION_BACK)
                "go home" -> s.performGlobalAction(GLOBAL_ACTION_HOME)
                "scroll down" -> s.swipe(0.75f, 0.25f)
                "scroll up" -> s.swipe(0.25f, 0.75f)
                else -> {
                    val label = cmd.substringAfter(" ")
                    if (risky.containsMatchIn(label)) out.speak("Please tap that yourself")
                    else if (!s.tap(label)) out.speak("I can't find $label")
                }
            }
            return true
        }
    }
}
