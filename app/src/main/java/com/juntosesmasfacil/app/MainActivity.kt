package com.juntosesmasfacil.app

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var container: FrameLayout
    private var webView: WebView? = null
    private var pendingMediaRequest: PermissionRequest? = null
    private var pageLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            container = FrameLayout(this)
            container.setBackgroundColor(Color.WHITE)
            setContentView(container)
            createWebView()
            if (savedInstanceState == null) {
                webView?.loadUrl(GAME_URL)
            } else {
                val restored = webView?.restoreState(savedInstanceState)
                if (restored == null) webView?.loadUrl(GAME_URL)
            }
        } catch (error: Throwable) {
            showFatalError(error)
        }
    }

    private fun createWebView() {
        val view = WebView(this)
        webView = view
        view.setBackgroundColor(Color.WHITE)
        view.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
            loadsImagesAutomatically = true
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }

        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                pageLoaded = true
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    showMessage(
                        "No se pudo cargar el juego.\nComprueba tu conexión a internet y vuelve a intentarlo.\n\nDetalle: ${error?.description ?: "error de red"}"
                    )
                }
            }

            override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?
            ): Boolean {
                this@MainActivity.webView?.let {
                    container.removeView(it)
                    it.destroy()
                }
                this@MainActivity.webView = null
                pendingMediaRequest = null
                showMessage("El componente WebView de Android se reinició. Pulsa RECARGAR para volver a abrir el juego.")
                return true
            }
        }

        view.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                runOnUiThread {
                    val asksForAudio = request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
                    if (!asksForAudio) {
                        request.deny()
                        return@runOnUiThread
                    }
                    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        request.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
                    } else {
                        pendingMediaRequest = request
                        requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), AUDIO_PERMISSION_REQUEST)
                    }
                }
            }

            override fun onPermissionRequestCanceled(request: PermissionRequest) {
                if (pendingMediaRequest == request) pendingMediaRequest = null
            }
        }

        container.removeAllViews()
        container.addView(view, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
    }

    private fun showMessage(message: String) {
        val panel = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
            setBackgroundColor(Color.WHITE)
        }
        val text = TextView(this).apply {
            this.text = message
            textSize = 17f
            setTextColor(Color.DKGRAY)
        }
        val button = android.widget.Button(this).apply {
            this.text = "RECARGAR JUEGO"
            setOnClickListener {
                createWebView()
                webView?.loadUrl(GAME_URL)
            }
        }
        panel.addView(text)
        panel.addView(button)
        container.removeAllViews()
        container.addView(panel)
    }

    private fun showFatalError(error: Throwable) {
        val message = "La aplicación encontró un problema al iniciar.\n\n${error.javaClass.simpleName}: ${error.message ?: "sin detalles"}"
        val text = TextView(this).apply {
            this.text = message
            textSize = 16f
            setTextColor(Color.DKGRAY)
            setPadding(32, 48, 32, 32)
        }
        setContentView(text)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == AUDIO_PERMISSION_REQUEST) {
            val request = pendingMediaRequest
            pendingMediaRequest = null
            if (request != null) {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    request.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
                } else {
                    request.deny()
                    Toast.makeText(this, "Se necesita el micrófono para enviar audios.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView?.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated by Android; WebView handles back navigation here.")
    override fun onBackPressed() {
        val current = webView
        if (current != null && current.canGoBack()) current.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        pendingMediaRequest?.deny()
        pendingMediaRequest = null
        webView?.let {
            container.removeView(it)
            it.stopLoading()
            it.destroy()
        }
        webView = null
        super.onDestroy()
    }

    companion object {
        private const val GAME_URL = "https://juntos-es-mas-facil.higgsfield.app"
        private const val AUDIO_PERMISSION_REQUEST = 4102
    }
}
