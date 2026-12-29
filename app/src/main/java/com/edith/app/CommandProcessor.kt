package com.edith.app

class CommandProcessor(
    private val flashlightController: FlashlightController,
    private val speechOutput: SpeechOutput,
    private val appLauncher: AppLauncher,
    private val context: android.content.Context
) {
    fun process(text: String) {
        val lower = text.lowercase().trim()
        if (EdithAccess.run(lower, speechOutput)) return
        val words = lower.split(" ")
        val isLight = "flashlight" in lower || "flash light" in lower || "torch" in lower

        when {
            lower.startsWith("open ") && "bluetooth" !in lower -> openApp(lower.removePrefix("open ").trim())
            isLight && ("off" in words || "of" in words) -> setFlashlight(false)
            isLight && "on" in words -> setFlashlight(true)
            "battery" in lower -> {
                val level = (context.getSystemService("batterymanager") as android.os.BatteryManager).getIntProperty(4)
                speechOutput.speak("Battery is at $level percent")
            }
            "bluetooth" in lower -> {
                speechOutput.speak("Opening Bluetooth settings")
                context.startActivity(android.content.Intent("android.settings.BLUETOOTH_SETTINGS").addFlags(268435456))
            }
            else -> Gemini.ask(context, text, speechOutput) { process(it) }
        }
    }

    private fun openApp(name: String) {
        if (appLauncher.launchApp(name)) speechOutput.speak("Opening $name")
        else speechOutput.speak("I couldn't find an app called $name")
    }

    private fun setFlashlight(on: Boolean) {
        val cm = context.getSystemService("camera") as android.hardware.camera2.CameraManager
        val id = cm.cameraIdList.first { cm.getCameraCharacteristics(it).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }
        cm.setTorchMode(id, on)
        speechOutput.speak(if (on) "Flashlight on" else "Flashlight off")
    }
}
