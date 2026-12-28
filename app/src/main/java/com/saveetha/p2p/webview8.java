package com.saveetha.p2p;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class webview8 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview); // Update with your layout

        WebView myWebView = findViewById(R.id.mywebview);

        // Set up WebView settings
        WebSettings webSettings = myWebView.getSettings();
        webSettings.setJavaScriptEnabled(true); // Enable JavaScript
        webSettings.setDomStorageEnabled(true); // Enable DOM storage
        webSettings.setSupportZoom(true); // Support zoom controls
        webSettings.setBuiltInZoomControls(true); // Enable built-in zoom controls
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT); // Enable caching
        webSettings.setLoadsImagesAutomatically(true); // Load images automatically

        myWebView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY); // Scroll bar style

        // Set WebViewClient to handle page navigation within the WebView
        myWebView.setWebViewClient(new WebViewClient());

        // Set WebChromeClient to handle JavaScript dialogs and other related features
        myWebView.setWebChromeClient(new WebChromeClient());

        // Load the URL
        myWebView.loadUrl("https://www.mycamu.co.in/");
    }
}
