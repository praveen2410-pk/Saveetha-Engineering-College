package com.saveetha.p2p;

import androidx.appcompat.app.AppCompatActivity;
import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.ProgressBar;

public class webview6 extends AppCompatActivity {

    TextView messageTextView;
    ProgressBar loadingProgressBar;

    private static final String TAG = "WebViewActivity";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview6); // Ensure correct layout is used

        // Initialize UI components for "Feature Coming Soon" and Progress Bar
        messageTextView = findViewById(R.id.messageTextView);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);

        // Logging to verify if views are correctly initialized
        if (messageTextView == null) {
            Log.e(TAG, "messageTextView is null. Check your layout.");
        }
        if (loadingProgressBar == null) {
            Log.e(TAG, "loadingProgressBar is null. Check your layout.");
        }

        // Display the "Feature Coming Soon" message directly
        if (messageTextView != null) {
            messageTextView.setVisibility(View.VISIBLE);
            messageTextView.setText("Feature coming soon...");
        }

        // Hide progress bar if it exists
        if (loadingProgressBar != null) {
            loadingProgressBar.setVisibility(View.GONE);
        }

        // Use a handler to go back to the previous activity after a delay
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Navigate back to the previous page
                finish(); // This will close the current activity and return to the previous one
            }
        }, 2000); // Delay of 2 seconds before navigating back
    }
}

/*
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
*/