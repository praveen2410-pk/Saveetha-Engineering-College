package com.saveetha.p2p;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class webview9 extends AppCompatActivity {

    WebView myweb;


    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview9);// youtube
        myweb =findViewById(R.id.mywebview);

        myweb.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        myweb.getSettings().setLoadsImagesAutomatically(true);
        myweb.loadUrl("https://www.youtube.com/@saveethaengineeringcollege1624");;
        myweb.getSettings().setJavaScriptEnabled(true);
        myweb.setWebViewClient(new WebViewClient());
        myweb.setWebChromeClient(new WebChromeClient());


    }
}