package com.example.petpatrol.ui.help

import android.os.Bundle
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.petpatrol.R
import com.example.petpatrol.databinding.ActivityHelpBinding

/**
 * PetPatrol — HelpActivity
 * Displays the RSPCA lost animals webpage inside a WebView,
 * with a toolbar back button to return to the app.
 */
class HelpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHelpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up toolbar as ActionBar with a back arrow
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.action_help)
        }

        // Configure WebView
        binding.webView.webViewClient = WebViewClient()
        binding.webView.settings.javaScriptEnabled = true
        binding.webView.loadUrl("https://www.rspcaqld.org.au/what-we-do/lost-animals")
    }

    // Handle toolbar back arrow
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    // Handle hardware back button for in-page navigation
    override fun onBackPressed() {
        if (binding.webView.canGoBack()) {
            binding.webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
