package com.eepiemi.materialbook.utils

import androidx.core.net.toUri

private val internalDomains = listOf("facebook.com", "fb.com", "fb.watch")

val redirectHosts = setOf("l.facebook.com", "lm.facebook.com")

// basically whether a URL should load inside the WebView
fun isFacebookUrl(url: String): Boolean {
    if ('\\' in url) return false
    val uri = url.toUri()
    val scheme = uri.scheme?.lowercase()
    if (scheme != "https" && scheme != "http") return false
    if (uri.encodedUserInfo != null) return false
    val host = uri.host?.lowercase() ?: return false
    if (host in redirectHosts) return false
    return internalDomains.any { host == it || host.endsWith(".$it") }
}
