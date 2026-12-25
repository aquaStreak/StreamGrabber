package com.aquaStreak.streamgrabber

import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val defaultUa =
        "Mozilla/5.0 (Linux; Android 17; 24069PC21I Build/CQ2A.260820.002-CP2A.260605.016; wv) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/159.0.8154.107 " +
            "Mobile Safari/537.36 /OS.Gatu v3.0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etFileName = findViewById<EditText>(R.id.etFileName)
        val etRawInput = findViewById<EditText>(R.id.etRawInput)
        val tvPreview = findViewById<TextView>(R.id.tvPreview)

        findViewById<Button>(R.id.btnPaste).setOnClickListener {
            val clip = getSystemService(ClipboardManager::class.java)
                ?.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty()
            etRawInput.setText(clip)
        }
         
         findViewById<View>(R.id.btnClear).setOnClickListener {
    etRawInput.text?.clear()
    tvPreview.text = "Command preview appears here" }
    
        findViewById<Button>(R.id.btnSendToTermux).setOnClickListener {
            val name = etFileName.text.toString().trim().ifEmpty { "video_720p" }
            val raw = etRawInput.text.toString().trim()
            val parsed = parseRequest(raw)

            if (parsed.url.isBlank()) {
                Toast.makeText(this, "No .m3u8 URL or GET request found", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val args = arrayOf(
                "-c",
                "mkdir -p ~/storage/downloads && yt-dlp " +
                    "--add-header ${shellQuote("Referer: ${parsed.referer}")} " +
                    "--add-header ${shellQuote("Origin: ${parsed.origin}")} " +
                    "--add-header ${shellQuote("X-Requested-With: ${parsed.reqWith}")} " +
                    "--add-header ${shellQuote("Accept-Language: ${parsed.lang}")} " +
                    "--user-agent ${shellQuote(parsed.userAgent)} " +
                    "--concurrent-fragments 4 " +
                    "-o ${shellQuote("/data/data/com.termux/files/home/storage/downloads/${name}.%(ext)s")} " +
                    shellQuote(parsed.url)
            )

            tvPreview.text = args[1]

            val intent = Intent("com.termux.RUN_COMMAND").apply {
                setClassName("com.termux", "com.termux.app.RunCommandService")
                putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash")
                putExtra("com.termux.RUN_COMMAND_ARGUMENTS", args)
                putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home")
                putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)
            }

            try {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        startForegroundService(intent)
    } else {
        startService(intent)
    }
} catch (_: Exception) {
    val cm = getSystemService(ClipboardManager::class.java)
    cm?.setPrimaryClip(android.content.ClipData.newPlainText("yt-dlp", args[1]))
    Toast.makeText(
        this,
        "Service blocked — command copied to clipboard. Opening Termux.",
        Toast.LENGTH_LONG
    ).show()
    packageManager.getLaunchIntentForPackage("com.termux")?.let { startActivity(it) }
}

        }
    }

    private data class ParsedRequest(
        val url: String,
        val referer: String,
        val origin: String,
        val reqWith: String,
        val lang: String,
        val userAgent: String
    )

    private fun parseRequest(raw: String): ParsedRequest {
        val lines = raw.lines().map { it.trim() }
        var host = ""
        var getPath = ""
        var referer = "https://net89.cc/"
        var origin = "https://net89.cc"
        var reqWith = "app.netmirror.netmirrornew"
        var lang = "en-IN,en-US;q=0.9,en;q=0.8"
        var ua = defaultUa

        for (line in lines) {
            when {
                line.startsWith("GET ", ignoreCase = true) -> {
                    getPath = line.removePrefix("GET ").substringBefore(" HTTP/").trim()
                }
                line.startsWith("Host:", ignoreCase = true) -> host = line.substringAfter(":").trim()
                line.startsWith("Referer:", ignoreCase = true) -> referer = line.substringAfter(":").trim()
                line.startsWith("Origin:", ignoreCase = true) -> origin = line.substringAfter(":").trim()
                line.startsWith("X-Requested-With:", ignoreCase = true) -> reqWith = line.substringAfter(":").trim()
                line.startsWith("Accept-Language:", ignoreCase = true) -> lang = line.substringAfter(":").trim()
                line.startsWith("User-Agent:", ignoreCase = true) -> ua = line.substringAfter(":").trim()
            }
        }

        val url = when {
            getPath.startsWith("http") -> getPath
            host.isNotBlank() && getPath.isNotBlank() -> "https://$host$getPath"
            raw.startsWith("http") -> raw.substringBefore(" ")
            else -> ""
        }

        return ParsedRequest(url, referer, origin, reqWith, lang, ua)
    }

    private fun shellQuote(value: String): String = "'" + value.replace("'", "'\\''") + "'"
}
