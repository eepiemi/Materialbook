package com.eepiemi.materialbook.utils

import android.util.Log
import androidx.core.net.toUri
import com.eepiemi.materialbook.BuildConfig

fun fbRedirectSanitizer(link: String): String {
    try {
        var uri = link.toUri()

        if (BuildConfig.DEBUG) {
            Log.d("MaterialbookWebView", "URL: ${uri}")
            Log.d("MaterialbookWebView", "Raw query: ${uri.query}")
            Log.d("MaterialbookWebView", "Scope: ${uri.getQueryParameter("scope")}")
        }

        if (uri.host?.lowercase() in redirectHosts && uri.path == "/l.php") {
            val redirect = uri.getQueryParameter("u")?.toUri()

            if (redirect?.scheme == "http" || redirect?.scheme == "https") {
                uri = redirect
            } else {
                return link
            }
        }

        val rawQuery = uri.encodedQuery ?: return uri.toString()

        val filteredQuery = rawQuery
            .split("&")
            .filterNot { parameter ->
                parameter.substringBefore("=") == "fbclid"
            }
            .joinToString("&")

        if (BuildConfig.DEBUG) {
            Log.d("MaterialbookWebView", "Filtered query: $filteredQuery")
            Log.d(
                "MaterialbookWebView",
                "Final URL: ${uri.buildUpon().encodedQuery(filteredQuery.ifEmpty { null }).build()}"
            )
        }

        return uri.buildUpon()
            .encodedQuery(filteredQuery.ifEmpty { null })
            .build()
            .toString()
    } catch (_: Exception) {
        return link
    }
}