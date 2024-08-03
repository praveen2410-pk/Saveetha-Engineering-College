package com.saveetha.eng;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;

import android.webkit.WebView;
import android.webkit.WebViewClient;


public class webview1 extends AppCompatActivity {

    WebView myweb;



    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview1);//moodle
        myweb =findViewById(R.id.mywebview);

        myweb.getSettings().setLoadsImagesAutomatically(true);
        myweb.loadUrl("http://lms.saveetha.ac.in/");
        myweb.getSettings().setJavaScriptEnabled(true);
        myweb.setWebViewClient(new WebViewClient());
        myweb.setWebChromeClient(new WebChromeClient());
        myweb.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);


        }
}