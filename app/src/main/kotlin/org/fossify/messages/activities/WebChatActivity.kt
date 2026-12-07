package org.fossify.messages.activities

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import org.fossify.commons.extensions.applyColorFilter
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisible
import org.fossify.commons.extensions.getContrastColor
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.messages.databinding.ActivityWebChatBinding

class WebChatActivity : SimpleActivity() {
    private val binding by viewBinding(ActivityWebChatBinding::inflate)
    private var lastWebPageBackgroundColor: Int? = null

    private val refreshBackButtonColor = object : Runnable {
        override fun run() {
            updateWebChatBackButtonColor()
            binding.webChatWebview.postDelayed(this, BACKGROUND_COLOR_REFRESH_INTERVAL)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupEdgeToEdge(padBottomImeAndSystem = listOf(binding.webChatWebview))

        binding.webChatWebview.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    lastWebPageBackgroundColor = null
                    binding.webChatProgress.beVisible()
                    super.onPageStarted(view, url, favicon)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    binding.webChatProgress.beGone()
                    updateWebChatBackButtonColor()
                }
            }

            val restoredState = savedInstanceState != null && restoreState(savedInstanceState) != null
            if (!restoredState) {
                binding.webChatProgress.beVisible()
                loadUrl(WEB_CHAT_URL)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        binding.webChatWebview.onResume()
        binding.webChatProgress.setIndicatorColor(getProperPrimaryColor())
        setupTopAppBar(binding.webChatAppbar, NavigationIcon.Arrow)
        lastWebPageBackgroundColor = null
        binding.webChatWebview.removeCallbacks(refreshBackButtonColor)
        binding.webChatWebview.post(refreshBackButtonColor)
    }

    override fun onPause() {
        binding.webChatWebview.removeCallbacks(refreshBackButtonColor)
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
            removeCallbacks(refreshBackButtonColor)
            stopLoading()
            (parent as? ViewGroup)?.removeView(this)
            destroy()
        }
        super.onDestroy()
    }

    private fun updateWebChatBackButtonColor() {
        binding.webChatWebview.evaluateJavascript(WEB_PAGE_BACKGROUND_COLOR_SCRIPT) { result ->
            val backgroundColor = parseWebColor(result) ?: return@evaluateJavascript
            if (lastWebPageBackgroundColor == backgroundColor) {
                return@evaluateJavascript
            }

            lastWebPageBackgroundColor = backgroundColor
            binding.webChatAppbar.navigationIcon?.applyColorFilter(backgroundColor.getContrastColor())
        }
    }

    private fun parseWebColor(result: String?): Int? {
        val values = result?.trim('"')?.split(',') ?: return null
        if (values.size != 3) {
            return null
        }

        val components = values.map { it.trim().toIntOrNull() ?: return null }
        if (components.any { it !in 0..255 }) {
            return null
        }

        return Color.rgb(components[0], components[1], components[2])
    }

    companion object {
        private const val WEB_CHAT_URL = "https://chatgpt.com/"
        private const val BACKGROUND_COLOR_REFRESH_INTERVAL = 500L

        private val WEB_PAGE_BACKGROUND_COLOR_SCRIPT = """
            (function() {
                var x = Math.min(24, window.innerWidth - 1);
                var y = Math.min(24, window.innerHeight - 1);
                var elements = document.elementsFromPoint(x, y);
                if (document.body && elements.indexOf(document.body) === -1) {
                    elements.push(document.body);
                }
                if (document.documentElement && elements.indexOf(document.documentElement) === -1) {
                    elements.push(document.documentElement);
                }

                var background = [255, 255, 255];
                for (var i = elements.length - 1; i >= 0; i--) {
                    var color = window.getComputedStyle(elements[i]).backgroundColor;
                    var match = color.match(/rgba?\(\s*([\d.]+)\s*,\s*([\d.]+)\s*,\s*([\d.]+)(?:\s*,\s*([\d.]+))?\s*\)/);
                    if (!match) continue;

                    var alpha = match[4] === undefined ? 1 : Number(match[4]);
                    if (!isFinite(alpha) || alpha <= 0) continue;
                    alpha = Math.min(1, alpha);
                    background[0] = Number(match[1]) * alpha + background[0] * (1 - alpha);
                    background[1] = Number(match[2]) * alpha + background[1] * (1 - alpha);
                    background[2] = Number(match[3]) * alpha + background[2] * (1 - alpha);
                }

                return Math.round(background[0]) + ',' + Math.round(background[1]) + ',' + Math.round(background[2]);
            })()
        """.trimIndent()
    }
}
