package com.saveetha.p2p;

import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;

public class WebViewActivity extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private View errorLayout;
    private TextView errorMessage;
    private AppConfig.CardItem card;
    private String currentUrl;

    private ValueCallback<Uri[]> filePathCallback;
    private final ActivityResultLauncher<Intent> fileChooserLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (filePathCallback == null) return;
                Uri[] results = WebChromeClient.FileChooserParams.parseResult(
                        result.getResultCode(), result.getData());
                filePathCallback.onReceiveValue(results);
                filePathCallback = null;
            });

    @SuppressLint({"SetJavaScriptEnabled", "ClickableViewAccessibility"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_web_view);

        card = AppConfig.CardItem.fromJsonString(
                getIntent().getStringExtra(CardNavigator.EXTRA_CARD_JSON));
        if (card == null || card.url.isEmpty()) {
            Toast.makeText(this, "Invalid link configuration", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUrl = card.url;

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(card.name);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentContainer), true);

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        errorLayout = findViewById(R.id.errorLayout);
        errorMessage = findViewById(R.id.errorMessage);
        MaterialButton retryButton = findViewById(R.id.retryButton);
        MaterialButton openBrowserButton = findViewById(R.id.openBrowserButton);

        retryButton.setOnClickListener(v -> loadTargetUrl());
        openBrowserButton.setOnClickListener(v -> CustomTabsHelper.openUrl(this, currentUrl));

        configureSwipeRefresh(card.swipeRefresh);
        configureWebView(card);
        loadTargetUrl();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void loadTargetUrl() {
        if (card.checkNetwork && !isNetworkAvailable()) {
            showError("No internet connection. Please connect and tap Retry.");
            return;
        }
        hideError();
        webView.loadUrl(currentUrl);
    }

    private void showError(String message) {
        errorMessage.setText(message);
        errorLayout.setVisibility(View.VISIBLE);
        swipeRefreshLayout.setRefreshing(false);
        progressBar.setVisibility(View.GONE);
    }

    private void hideError() {
        errorLayout.setVisibility(View.GONE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_webview, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            if (errorLayout.getVisibility() == View.VISIBLE) {
                loadTargetUrl();
            } else {
                webView.reload();
            }
            return true;
        } else if (id == R.id.action_open_browser) {
            CustomTabsHelper.openUrl(this, currentUrl);
            return true;
        } else if (id == R.id.action_remind_link) {
            Intent intent = new Intent(this, RemindersActivity.class);
            intent.putExtra(RemindersActivity.EXTRA_PREFILL_TITLE, card.name);
            intent.putExtra(RemindersActivity.EXTRA_PREFILL_URL, currentUrl);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_copy_link) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(card.name, currentUrl));
                Toast.makeText(this, "Link copied", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.action_share_link) {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, card.name);
            share.putExtra(Intent.EXTRA_TEXT, card.name + "\n" + currentUrl);
            startActivity(Intent.createChooser(share, "Share link"));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void configureSwipeRefresh(boolean enabled) {
        swipeRefreshLayout.setEnabled(enabled);
        if (!enabled) return;

        swipeRefreshLayout.setOnRefreshListener(() -> {
            hideError();
            webView.reload();
        });
        webView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                swipeRefreshLayout.setEnabled(webView.getScrollY() == 0);
            }
            return false;
        });
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView(AppConfig.CardItem card) {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setCacheMode(card.noCache ? WebSettings.LOAD_NO_CACHE : WebSettings.LOAD_DEFAULT);
        settings.setSupportZoom(card.enableZoom);
        settings.setBuiltInZoomControls(card.enableZoom);
        settings.setDisplayZoomControls(false);
        settings.setAllowFileAccess(false);
        if (card.mixedContent) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
        webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);

        if (card.enableCookies) {
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.setAcceptCookie(true);
            cookieManager.setAcceptThirdPartyCookies(webView, true);
        }

        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            try {
                if (url == null || (!url.startsWith("http://") && !url.startsWith("https://"))) {
                    Toast.makeText(this, "Cannot download this file type directly", Toast.LENGTH_SHORT).show();
                    return;
                }
                String fileName = URLUtil.guessFileName(url, contentDisposition, mimeType);
                DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                request.setMimeType(mimeType);
                String cookies = CookieManager.getInstance().getCookie(url);
                if (cookies != null) request.addRequestHeader("cookie", cookies);
                request.addRequestHeader("User-Agent", userAgent);
                request.setTitle(fileName);
                request.setDescription("Downloading from " + card.name);
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
                DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                if (dm != null) {
                    dm.enqueue(request);
                    Toast.makeText(this, "Downloading " + fileName, Toast.LENGTH_SHORT).show();
                } else {
                    CustomTabsHelper.openUrl(this, url);
                }
            } catch (Exception e) {
                CustomTabsHelper.openUrl(this, url);
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase() : "";

                if ("http".equals(scheme) || "https".equals(scheme)) {
                    if (!card.allowHttp && "http".equals(scheme)) {
                        Toast.makeText(getApplicationContext(), "Insecure URL blocked", Toast.LENGTH_SHORT).show();
                        return true;
                    }
                    return false;
                }

                // Handle tel:, mailto:, whatsapp:, intent:, etc. safely
                try {
                    Intent external = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(external);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(getApplicationContext(), "No app available for this link", Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                currentUrl = url != null ? url : currentUrl;
                progressBar.setVisibility(View.VISIBLE);
                hideError();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                currentUrl = url != null ? url : currentUrl;
                progressBar.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                if (card.enableCookies) {
                    CookieManager.getInstance().flush();
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    CharSequence desc = error != null ? error.getDescription() : "";
                    String msg = (desc != null && desc.length() > 0)
                            ? "Could not load page (" + desc + "). Check your connection or open in Chrome."
                            : "Could not load page. Check your connection or open in Chrome.";
                    showError(msg);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                progressBar.setVisibility(newProgress < 100 ? View.VISIBLE : View.GONE);
            }

            @Override
            public boolean onShowFileChooser(
                    WebView webView,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams fileChooserParams
            ) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                try {
                    Intent intent = fileChooserParams.createIntent();
                    fileChooserLauncher.launch(intent);
                    return true;
                } catch (ActivityNotFoundException e) {
                    filePathCallback = null;
                    Toast.makeText(WebViewActivity.this, "No file picker available", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }
        });
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network active = cm.getActiveNetwork();
        if (active == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(active);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    @Override
    protected void onPause() {
        if (card != null && card.enableCookies) {
            CookieManager.getInstance().flush();
        }
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onDestroy() {
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (webView != null) {
            ViewGroup parent = (ViewGroup) webView.getParent();
            if (parent != null) parent.removeView(webView);
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
