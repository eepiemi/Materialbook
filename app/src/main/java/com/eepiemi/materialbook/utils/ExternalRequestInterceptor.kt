package com.eepiemi.materialbook.utils

import com.multiplatform.webview.request.RequestInterceptor
import com.multiplatform.webview.request.WebRequest
import com.multiplatform.webview.request.WebRequestInterceptResult
import com.multiplatform.webview.web.WebViewNavigator

class ExternalRequestInterceptor(
    private val handleExternalUrl: (String) -> Unit
) : RequestInterceptor {

    override fun onInterceptUrlRequest(
        request: WebRequest,
        navigator: WebViewNavigator
    ): WebRequestInterceptResult {

        if (isFacebookUrl(request.url)) return WebRequestInterceptResult.Allow

        if (request.isForMainFrame) {
            val target = fbRedirectSanitizer(request.url)
            if (isFacebookUrl(target)) navigator.loadUrl(target) else handleExternalUrl(target)
        }
        return WebRequestInterceptResult.Reject
    }
}