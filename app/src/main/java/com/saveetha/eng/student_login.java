package com.saveetha.eng;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class student_login extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview1);
        WebView mywebView =findViewById(R.id.mywebview);

        mywebView.getSettings().setLoadsImagesAutomatically(true);
        mywebView.getSettings().setJavaScriptEnabled(true);
        mywebView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        mywebView.loadUrl("https://www.google.com/maps/place/Saveetha+Engineering+College(Autonomous)/@13.0259643,80.0142284,17z/data=!3m1!4b1!4m5!3m4!1s0x3a52605c8001b0b3:0x17397b086e047e7c!8m2!3d13.0259591!4d80.0164171");
        mywebView.setWebViewClient(new WebViewClient());
        mywebView.setWebChromeClient(new WebChromeClient());
    }
}