package com.edith.app

class CommandProcessor(
    private val flashlightController: FlashlightController,
    private val speechOutput: SpeechOutput,
    private val appLauncher: AppLauncher,
    private val batteryInfoProvider: BatteryInfoProvider,
    private val bluetoothController: BluetoothController
) {
    fun process(text: String) {
        val lower = text.lowercase().trim()
        val words = lower.split(" ")
        val isLight = "flashlight" in lower || "flash light" in lower || "torch" in lower

        when {
            lower.startsWith("open ") && "bluetooth" !in lower -> openApp(lower.removePrefix("open ").trim())
            isLight && "off" in words -> setFlashlight(false)
            isLight && "on" in words -> setFlashlight(true)
            "battery" in lower -> {
                val info = batteryInfoProvider.getBatteryInfo()
                speechOutput.speak("Battery is at ${info.percentage} percent")
            }
            "bluetooth" in lower -> {
                speechOutput.speak("Opening Bluetooth settings")
                bluetoothController.openBluetoothSettings()
            }
            else -> speechOutput.speak("Sorry, I didn't understand that command")
        }
    }

    private fun openApp(name: String) {
        if (appLauncher.launchApp(name)) speechOutput.speak("Opening $name")
        else speechOutput.speak("I couldn't find an app called $name")
    }

    private fun setFlashlight(on: Boolean) {
        if (flashlightController.isOn != on) flashlightController.toggle()
        speechOutput.speak(if (on) "Flashlight on" else "Flashlight off")
    }
}
