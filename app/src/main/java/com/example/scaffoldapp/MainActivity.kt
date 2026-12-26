package com.example.scaffoldapp


// package com.example.jsrunner

import android.os.Bundle
import android.webkit.WebView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        // JavaScript must be enabled before evaluating scripts.
        webView.settings.javaScriptEnabled = true

        // Load a blank page so the WebView has a JavaScript context.
        webView.loadDataWithBaseURL(
            null,
            "<html><body></body></html>",
            "text/html",
            "UTF-8",
            null
        )

        webView.post {
            runScriptFromFile()
        }
    }

    private fun runScriptFromFile() {
        // Android/data/<package>/files/script.js
        val scriptFile = File(getExternalFilesDir(null), "script.js")

        if (!scriptFile.exists()) {
            Toast.makeText(
                this,
                "Missing file: ${scriptFile.absolutePath}",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val script = try {
            scriptFile.readText()
        } catch (e: Exception) {
            Toast.makeText(this, "Read error: ${e.message}", Toast.LENGTH_LONG).show()
            return
        }

        // evaluateJavascript runs the code in the loaded page.
        webView.evaluateJavascript(script) { result ->
            Toast.makeText(
                this,
                "Script finished: $result",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}



