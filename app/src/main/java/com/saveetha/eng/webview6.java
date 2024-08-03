package com.saveetha.eng;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;

import java.util.Objects;

public class webview6 extends AppCompatActivity {

    WebView myweb;


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview6);
        myweb =findViewById(R.id.mywebview);
        Button btn1=findViewById(R.id.button1);
        Button btn2=findViewById(R.id.button2);
        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent driver =new Intent(webview6.this,driver_login.class);
                startActivity( driver);
            }
        });


        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent student =new Intent(webview6.this,student_login.class);
                startActivity( student);
            }
        });

       // myweb.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
      //  myweb.getSettings().setLoadsImagesAutomatically(true);
     //   myweb.loadUrl("https://praveenmathi2410.wixsite.com/iotgps-module");
     //   myweb.getSettings().setJavaScriptEnabled(true);
      //  myweb.setWebViewClient(new WebViewClient());
      ///  myweb.setWebChromeClient(new WebChromeClient());




    }
}