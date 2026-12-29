package com.edith.app

import android.app.AlertDialog
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.EditText
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

object Gemini {
    private const val MODEL = "gemini-3.5-flash-lite"

    private fun prefs(c: Context) = c.getSharedPreferences("gemini", Context.MODE_PRIVATE)

    fun setKey(c: Context) {
        val box = EditText(c)
        box.inputType = 129
        AlertDialog.Builder(c).setTitle("Gemini API key").setView(box)
            .setPositiveButton("Save") { _, _ ->
                prefs(c).edit().putString("key", box.text.toString().trim()).apply()
            }.show()
    }

    fun ask(c: Context, question: String, out: SpeechOutput, act: (String) -> Unit) {
        val key = prefs(c).getString("key", "").orEmpty()
        if (key.isEmpty()) {
            out.speak("Long press the listen button to add your Gemini key")
            return
        }
        thread {
            val answer = try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
                val con = url.openConnection() as HttpURLConnection
                con.requestMethod = "POST"
                con.connectTimeout = 15000
                con.readTimeout = 30000
                con.doOutput = true
                con.setRequestProperty("Content-Type", "application/json")
                con.setRequestProperty("x-goog-api-key", key)
                val prompt = "You control a phone. If the user wants one of these actions, reply with only that text: flashlight on, flashlight off, battery, bluetooth, go back, go home, scroll down, scroll up, open APPNAME. Otherwise answer in two short plain sentences. User said: $question"
                val body = """{"contents":[{"parts":[{"text":${JSONObject.quote(prompt)}}]}]}"""
                con.outputStream.use { it.write(body.toByteArray()) }
                if (con.responseCode != 200) "Gemini error ${con.responseCode}"
                else JSONObject(con.inputStream.bufferedReader().readText())
                    .getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts")
                    .getJSONObject(0).getString("text")
            } catch (e: Exception) {
                "I couldn't reach Gemini"
            }
            Handler(Looper.getMainLooper()).post { val a = answer.trim().lowercase(); if (a == "flashlight on" || a == "flashlight off" || a == "battery" || a == "bluetooth" || a == "go back" || a == "go home" || a == "scroll down" || a == "scroll up" || a.startsWith("open ")) act(a) else out.speak(answer) }
        }
    }
}
