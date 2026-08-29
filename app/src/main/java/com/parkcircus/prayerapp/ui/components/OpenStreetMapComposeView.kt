package com.parkcircus.prayerapp.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OpenStreetMapComposeView(
    latitude: Double,
    longitude: Double,
    placeName: String,
    onLocationSelected: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val mapHtml = remember {
        """
        <!DOCTYPE html>
        <html lang="en">
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            <style>
                html, body {
                    height: 100%;
                    width: 100%;
                    margin: 0;
                    padding: 0;
                    background: #020617;
                    overflow: hidden;
                }
                #map {
                    height: 100%;
                    width: 100%;
                    background: #020617;
                }
                .mosque-pin-container {
                    position: relative;
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                    transform: translate(-50%, -100%);
                    user-select: none;
                    pointer-events: auto;
                }
                .pulse-wave {
                    position: absolute;
                    bottom: 4px;
                    width: 32px;
                    height: 32px;
                    background: rgba(16, 185, 129, 0.45);
                    border-radius: 50%;
                    animation: pulse 1.8s ease-out infinite;
                }
                @keyframes pulse {
                    0% { transform: scale(0.3); opacity: 1; }
                    100% { transform: scale(2.2); opacity: 0; }
                }
                .label-pill {
                    background: rgba(15, 23, 42, 0.95);
                    border: 1px solid #10B981;
                    color: #6EE7B7;
                    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                    font-size: 9px;
                    font-weight: 800;
                    letter-spacing: 0.5px;
                    padding: 2px 8px;
                    border-radius: 4px;
                    margin-bottom: 4px;
                    white-space: nowrap;
                    box-shadow: 0 4px 10px rgba(0,0,0,0.6);
                }
                .pin-body {
                    width: 44px;
                    height: 54px;
                    filter: drop-shadow(0 4px 12px rgba(16,185,129,0.5));
                }
                .leaflet-control-zoom {
                    border: 1px solid #334155 !important;
                    background: #0F172A !important;
                    border-radius: 8px !important;
                    overflow: hidden;
                    margin-top: 16px !important;
                    margin-left: 16px !important;
                }
                .leaflet-control-zoom a {
                    background: #0F172A !important;
                    color: #38BDF8 !important;
                    border-bottom: 1px solid #1E293B !important;
                    font-size: 18px !important;
                    font-weight: bold !important;
                    width: 34px !important;
                    height: 34px !important;
                    line-height: 34px !important;
                }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var map = null;
                var marker = null;

                function initMap() {
                    map = L.map('map', {
                        center: [$latitude, $longitude],
                        zoom: 14,
                        zoomControl: true,
                        attributionControl: false
                    });

                    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
                        maxZoom: 19,
                        crossOrigin: true
                    }).addTo(map);

                    var mosqueIcon = L.divIcon({
                        className: 'custom-mosque-marker',
                        html: `
                            <div class="mosque-pin-container">
                                <div class="pulse-wave"></div>
                                <div class="label-pill">🕌 SELECTED LOCATION</div>
                                <svg class="pin-body" viewBox="0 0 44 56" xmlns="http://www.w3.org/2000/svg">
                                    <defs>
                                        <linearGradient id="gPin" x1="0%" y1="0%" x2="100%" y2="100%">
                                            <stop offset="0%" stop-color="#10B981" />
                                            <stop offset="100%" stop-color="#047857" />
                                        </linearGradient>
                                    </defs>
                                    <path d="M22 0C9.85 0 0 9.85 0 22C0 35.5 18 52 22 56C26 52 44 35.5 44 22C44 9.85 34.15 0 22 0Z" fill="url(#gPin)" stroke="#34D399" stroke-width="1.5" />
                                    <circle cx="22" cy="20" r="14" fill="#064E3B" stroke="#FDE047" stroke-width="1.2" />
                                    <path d="M15.5 28C15.5 22 18.5 17 22 13C25.5 17 28.5 22 28.5 28Z" fill="#F8FAFC" />
                                    <path d="M19.5 28V24C19.5 22.5 20.5 21.5 22 21.5C23.5 21.5 24.5 22.5 24.5 24V28Z" fill="#064E3B" />
                                    <path d="M22 8.5C23.2 8.5 24.2 9.2 24.5 10.2C24.1 10.1 23.6 10 23.2 10C21.8 10 20.7 11.1 20.7 12.5C20.7 12.8 20.8 13.1 20.9 13.4C19.8 13.1 19 12 19 10.8C19 9.5 20.3 8.5 22 8.5Z" fill="#FDE047" />
                                </svg>
                            </div>
                        `,
                        iconSize: [44, 56],
                        iconAnchor: [22, 56]
                    });

                    marker = L.marker([$latitude, $longitude], {
                        icon: mosqueIcon,
                        draggable: true
                    }).addTo(map);

                    function notifyAndroid(lat, lng) {
                        if (window.AndroidBridge) {
                            window.AndroidBridge.onMapLocationSelected(lat, lng);
                        }
                    }

                    marker.on('dragend', function(e) {
                        var pos = e.target.getLatLng();
                        notifyAndroid(pos.lat, pos.lng);
                    });

                    map.on('click', function(e) {
                        marker.setLatLng(e.latlng);
                        notifyAndroid(e.latlng.lat, e.latlng.lng);
                    });

                    // Force invalidation after layout settles in Android WebView
                    setTimeout(function() {
                        map.invalidateSize();
                    }, 200);
                    setTimeout(function() {
                        map.invalidateSize();
                    }, 600);
                }

                window.addEventListener('load', initMap);
                window.addEventListener('resize', function() {
                    if (map) map.invalidateSize();
                });

                window.updateMapCenter = function(lat, lng) {
                    if (map && marker) {
                        map.setView([lat, lng], 14);
                        marker.setLatLng([lat, lng]);
                        map.invalidateSize();
                    }
                };
            </script>
        </body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    databaseEnabled = true
                    cacheMode = WebSettings.LOAD_DEFAULT
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    userAgentString = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36 AwkatAlsalah"
                }
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.evaluateJavascript("if (window.map) { window.map.invalidateSize(); }", null)
                    }
                }
                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onMapLocationSelected(lat: Double, lng: Double) {
                            post {
                                onLocationSelected(lat, lng)
                            }
                        }
                    },
                    "AndroidBridge"
                )
                loadDataWithBaseURL("https://www.openstreetmap.org", mapHtml, "text/html", "UTF-8", null)
                webViewRef = this
            }
        },
        update = { webView ->
            webView.evaluateJavascript("if (window.updateMapCenter) { window.updateMapCenter($latitude, $longitude); }", null)
        }
    )
}