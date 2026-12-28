package com.saveetha.p2p;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;

public class webview extends AppCompatActivity {

    private ProgressBar progressBar;
    private WebView mywebView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);

        // Initialize WebView and ProgressBar
        mywebView = findViewById(R.id.mywebview);
        progressBar = findViewById(R.id.progressBar);

        mywebView.getSettings().setLoadsImagesAutomatically(true);
        mywebView.getSettings().setJavaScriptEnabled(true);
        mywebView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);

        // Load URL
        mywebView.loadUrl("https://saveetha.ac.in/");


        mywebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {

                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {

                progressBar.setVisibility(View.VISIBLE);
            }
        });

        mywebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress == 100) {

                    progressBar.setVisibility(View.GONE);
                } else {

                    progressBar.setVisibility(View.VISIBLE);
                }
            }
        });

    }
}
