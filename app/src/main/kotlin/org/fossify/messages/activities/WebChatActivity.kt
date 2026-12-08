package org.fossify.messages.activities

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.messages.databinding.ActivityWebChatBinding

class WebChatActivity : SimpleActivity() {
    private val binding by viewBinding(ActivityWebChatBinding::inflate)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupEdgeToEdge(padBottomImeAndSystem = listOf(binding.webChatWebview))

        binding.webChatWebview.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()

            if (savedInstanceState == null || restoreState(savedInstanceState) == null) {
                loadUrl(WEB_CHAT_URL)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        binding.webChatWebview.onResume()
        setupTopAppBar(binding.webChatAppbar, NavigationIcon.Arrow)
    }

    override fun onPause() {
        binding.webChatWebview.onPause()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        binding.webChatWebview.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onBackPressedCompat(): Boolean {
        return if (binding.webChatWebview.canGoBack()) {
            binding.webChatWebview.goBack()
            true
        } else {
            false
        }
    }

    override fun onDestroy() {
        binding.webChatWebview.apply {
            stopLoading()
            (parent as? ViewGroup)?.removeView(this)
            destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val WEB_CHAT_URL = "https://discord.com/login"
    }
}
