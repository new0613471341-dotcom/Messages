package org.fossify.messages.activities

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisible
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.viewBinding
import org.fossify.messages.databinding.ActivityWebChatBinding

class WebChatActivity : SimpleActivity() {
    private val binding by viewBinding(ActivityWebChatBinding::inflate)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupEdgeToEdge(padBottomImeAndSystem = listOf(binding.webChatWebview))

        binding.webChatWebview.apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
            }

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    binding.webChatProgress.beVisible()
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    binding.webChatProgress.beGone()
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        binding.webChatProgress.beGone()
                    }
                }
            }

            val restored = savedInstanceState != null && restoreState(savedInstanceState) != null
            if (!restored) {
                binding.webChatProgress.beVisible()
                loadUrl(WEB_CHAT_URL)
            }
        }

        binding.webChatBackButton.setOnClickListener {
            if (binding.webChatWebview.canGoBack()) {
                binding.webChatWebview.goBack()
            } else {
                finish()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        binding.webChatWebview.onResume()
        binding.webChatProgress.setIndicatorColor(getProperPrimaryColor())
    }

    override fun onPause() {
        binding.webChatWebview.onPause()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        binding.webChatWebview.saveState(outState)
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
            webViewClient = WebViewClient()
            (parent as? ViewGroup)?.removeView(this)
            destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val WEB_CHAT_URL = "https://discord.com/login"
    }
}
