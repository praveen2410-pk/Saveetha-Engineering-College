package com.saveetha.eng;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;

import java.util.Objects;

public class webview7 extends AppCompatActivity {

    WebView myweb;


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview1);// saveetha event

        myweb =findViewById(R.id.mywebview);

        myweb.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        myweb.getSettings().setLoadsImagesAutomatically(true);
        myweb.loadUrl("http://saveetha.ac.in/index.php/component/jevents/monthcalendar/2020/12/-?Itemid=828\");");
        myweb.getSettings().setJavaScriptEnabled(true);
        myweb.setWebViewClient(new WebViewClient());
        myweb.setWebChromeClient(new WebChromeClient());



    }
}