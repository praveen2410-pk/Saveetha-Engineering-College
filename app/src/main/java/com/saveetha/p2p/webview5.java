package com.saveetha.p2p;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class webview5 extends AppCompatActivity {

    private ImageView img1, img2;
    private WebView webView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private String currentUrl = "";
    private ProgressBar progressBar;

    @SuppressLint({"SetJavaScriptEnabled", "MissingInflatedId", "ClickableViewAccessibility"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview5);

        initializeViews();
        optimizeWebView();
        setupSwipeRefresh();
        setupClickListeners();
    }

    private void initializeViews() {
        img1 = findViewById(R.id.img1);
        img2 = findViewById(R.id.img2);
        webView = findViewById(R.id.webView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        progressBar = findViewById(R.id.progressBar);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void optimizeWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        CookieManager.getInstance().setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
            }
        });

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        );
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(() -> {
            webView.reload();
            swipeRefreshLayout.setRefreshing(false);
        });

        webView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                swipeRefreshLayout.setEnabled(webView.getScrollY() == 0);
            }
            return false;
        });
    }


        private void setupClickListeners()
        {
            img1.setOnClickListener(v -> showWebView("https://lms2.ai.saveetha.in/mod/scheduler/view.php?id=36298"));//assessment
            img2.setOnClickListener(v -> showWebView("https://lms2.ai.saveetha.in/mod/scheduler/view.php?id=36137"));//viva
        }

    private void showWebView(String url) {
        if (!url.equals(currentUrl)) {
            webView.setVisibility(View.VISIBLE);
            swipeRefreshLayout.setVisibility(View.VISIBLE);
            webView.loadUrl(url);
            currentUrl = url;
            hideImages(); // Hide images after clicking
        }
    }


    private void hideImages() {
        img1.setVisibility(View.GONE);
        img2.setVisibility(View.GONE);
    }

    private void showImages() {
        img1.setVisibility(View.VISIBLE);
        img2.setVisibility(View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        if (webView.getVisibility() == View.VISIBLE) {
            currentUrl = "";
            webView.setVisibility(View.GONE);
            swipeRefreshLayout.setVisibility(View.GONE);
            showImages();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        webView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }

    @Override
    protected void onDestroy() {
        webView.destroy();
        super.onDestroy();
    }
}
