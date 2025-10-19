package com.example.petpatrol.ui.help

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

/**
 * PetPatrol — HelpActivity
 * Displays RSPCA QLD lost animals page in a WebView (spec requirement).
 */
class HelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val wv = WebView(this).apply {
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
            loadUrl("https://www.rspcaqld.org.au/what-we-do/lost-animals")
        }
        setContentView(wv)
    }
}
