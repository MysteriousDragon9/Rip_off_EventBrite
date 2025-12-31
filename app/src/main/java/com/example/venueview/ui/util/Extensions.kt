package com.example.venueview.ui.util

import android.webkit.WebView
import org.json.JSONObject

fun WebView.addLeafletMarker(lat: Double, lon: Double, label: String) {
    val safeLabel = JSONObject.quote(label)
    val js = "addMarker($lat, $lon, $safeLabel)"
    this.evaluateJavascript(js, null)
}

fun WebView.clearLeafletMarkers() {
    this.evaluateJavascript("clearMarkers()", null)
}