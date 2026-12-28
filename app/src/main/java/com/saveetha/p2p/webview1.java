package com.saveetha.p2p;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class webview1 extends AppCompatActivity {

    private ImageView img1, img2, img3, img4, img5, img6,img7,img8,img9,img10;
    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview1);

        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        img1 = findViewById(R.id.img1);
        img2 = findViewById(R.id.img2);
        img3 = findViewById(R.id.img3);
        img4 = findViewById(R.id.img4);
        img5 = findViewById(R.id.img5);
        img6 = findViewById(R.id.img6);
        img7 = findViewById(R.id.img7);
        img8 = findViewById(R.id.img8);
        img9 = findViewById(R.id.img9);
        img10 = findViewById(R.id.img10);
        webView = findViewById(R.id.webView);

        // Set up WebView settings
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE); // Avoid loading cached content
        webSettings.setDomStorageEnabled(true);
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                // Optionally, show a progress indicator here
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                // Optionally, hide the progress indicator here
            }
        });

        // Set click listeners for each image
        img1.setOnClickListener(v -> loadUrl("http://training.saveetha.in/"));
        img2.setOnClickListener(v -> loadUrl("http://lms.saveetha.in/"));
        img3.setOnClickListener(v -> loadUrl("https://lms2.ai.saveetha.in/"));
        img4.setOnClickListener(v -> loadUrl("https://lms2.cse.saveetha.in/"));
        img5.setOnClickListener(v -> loadUrl("http://lms.ai.saveetha.ac.in/"));
        img6.setOnClickListener(v -> loadUrl("http://lms.cse.saveetha.in/"));
        img7.setOnClickListener(v -> loadUrl("https://lms2.saveetha.in/"));
        img8.setOnClickListener(v -> loadUrl("https://lms2.eee.saveetha.in/"));
        img9.setOnClickListener(v -> loadUrl("https://lms2.ece.saveetha.in/"));
        img10.setOnClickListener(v -> loadUrl("http://lms.it.saveetha.in/"));
    }

    // Custom method to load a new URL
    private void loadUrl(String url) {
        // Stop any ongoing loading
        webView.stopLoading();
        // Clear cache and history to prevent old content from showing
        webView.clearCache(true);
        webView.clearHistory();
        // Load the new URL
        webView.setVisibility(View.VISIBLE);
        webView.loadUrl(url);   
    }

    @Override
    public void onBackPressed() {
        if (webView.getVisibility() == View.VISIBLE) {
            if (webView.canGoBack()) {
                webView.goBack(); // Go back within WebView history
            } else {
                webView.setVisibility(View.GONE); // Hide WebView if no history
            }
        } else {
            super.onBackPressed(); // Go back in app if no WebView history
        }
    }
}
