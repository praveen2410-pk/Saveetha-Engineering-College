package com.saveetha.p2p;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class webview3 extends AppCompatActivity {

    private WebView myWebView;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview3);

        myWebView = findViewById(R.id.mywebview);
        progressBar = findViewById(R.id.progressBar);

        if (isNetworkAvailable()) {
            configureWebView();
            myWebView.loadUrl("https://life.saveetha.com/Food/Index.aspx");
        } else {
            Toast.makeText(this, "No internet connection. Please try again.", Toast.LENGTH_LONG).show();
        }
    }

    // Check for network connectivity
    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnected();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        WebSettings webSettings = myWebView.getSettings();

        // Enable JavaScript and necessary settings
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setSupportZoom(false);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            webSettings.setSafeBrowsingEnabled(true);
        }

        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);

        // Enable Cookies
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            cookieManager.setAcceptThirdPartyCookies(myWebView, true);
        }

        // Load URL with cookies
        syncCookies("https://life.saveetha.com/Food/Index.aspx");

        // Set WebViewClient
        myWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();

                // Allow all HTTPS URLs (including payment URLs)
                if (url.startsWith("https://")) {
                    syncCookies(url);
                    return false; // Allow the WebView to load
                } else {
                    Toast.makeText(getApplicationContext(), "Insecure URL blocked", Toast.LENGTH_SHORT).show();
                    return true; // Block non-HTTPS URLs
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                syncCookies(url);
            }
        });

        myWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int progress) {
                if (progress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });

        myWebView.loadUrl("https://life.saveetha.com/");
    }
    private void syncCookies(String url) {
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);

        String cookies = cookieManager.getCookie(url);
        if (cookies != null) {
            Log.d("WebView Cookies", "Cookies for " + url + ": " + cookies);
        }
    }



    // Fetch updated balance dynamically from WebView
    private void fetchUpdatedBalance() {
        myWebView.evaluateJavascript(
                "(function() { " +
                        "var balanceElement = document.getElementById('balance');" +
                        "return balanceElement ? balanceElement.innerText.trim() : ''; })();",
                value -> {
                    if (value != null && !value.isEmpty() && !value.equals("\"\"")) {
                        Toast.makeText(getApplicationContext(), "Updated Balance: " + value, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    // JavaScript Interface for secure interaction
    public class WebAppInterface {
        Context mContext;

        WebAppInterface(Context c) {
            mContext = c;
        }

        @JavascriptInterface
        public void updateBalance(final String balance) {
            if (myWebView.getUrl() != null && myWebView.getUrl().startsWith("https://life.saveetha.com/")) {
                runOnUiThread(() -> {
                    if (balance != null && !balance.trim().isEmpty()) {
                        Toast.makeText(mContext, "Balance Updated: " + balance, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
    }

    // Handle back button for in-WebView navigation
    @Override
    public void onBackPressed() {
        if (myWebView.canGoBack()) {
            myWebView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}