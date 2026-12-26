package com.example.scaffoldapp

import android.net.Uri
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
// import androidx.appcompat.app.AppCompatActivity
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {
// class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private var pageReady = false
    private var pendingScript: String? = null

    // Opens the system file picker and returns the selected file's URI.
    private val pickJsFile = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) {
            Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show()
            return@registerForActivityResult
        }

        readAndRunScript(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val chooseButton = Button(this).apply {
            text = "Choose JavaScript file"
            setOnClickListener {
                // "*/*" ensures .js files are selectable on all file managers.
                pickJsFile.launch(arrayOf("*/*"))
            }
        }

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    pageReady = true

                    // Run a script selected before the page finished loading.
                    pendingScript?.let { script ->
                        pendingScript = null
                        executeScript(script)
                    }
                }
            }
        }

        root.addView(chooseButton)

        root.addView(
            webView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        // Create a blank page with a JavaScript context.
        webView.loadDataWithBaseURL(
            null,
            "<html><body></body></html>",
            "text/html",
            "UTF-8",
            null
        )
    }

    private fun readAndRunScript(uri: Uri) {
        val script = try {
            contentResolver.openInputStream(uri)
                ?.bufferedReader()
                ?.use { it.readText() }
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Could not read file: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (script.isNullOrBlank()) {
            Toast.makeText(this, "The selected file is empty", Toast.LENGTH_SHORT).show()
            return
        }

        if (pageReady) {
            executeScript(script)
        } else {
            pendingScript = script
        }
    }

    private fun executeScript(script: String) {
        // evaluateJavascript executes the code in the loaded page.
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
