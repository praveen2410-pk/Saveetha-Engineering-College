package com.saveetha.eng;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.OnPaidEventListener;
import com.google.android.gms.ads.ResponseInfo;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;


public class dash extends AppCompatActivity  {
    public ImageView img1, img2, img3, img4, img5, img6, img7, img8, img9, img10, img11,imageButton,img12;

    private InterstitialAd mInterstitialAd;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dash);


        /// install banner add
        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
            }
        });

        AdView mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);


        //// install id

        img1 = findViewById(R.id.img1);// saveetha home ----------Webview.java
        img2 = findViewById(R.id.img2);//Moodle--------------Webview1.java
        img3 = findViewById(R.id.img3);//Student portal -----Webview2.java
        img4 = findViewById(R.id.img4);//Epay ---------------Webview3.java
        img5 = findViewById(R.id.img5);//hostel--------------Webview4.java
        img6 = findViewById(R.id.img6);//anna university ----Webview5.java
        img7 = findViewById(R.id.img7);//bus-----------------Webview6.java
        img8 = findViewById(R.id.img8);//event---------------Webview7.java
        img9 = findViewById(R.id.img9);//Camu----------------Webview8.java
        img10 = findViewById(R.id.img10); // youtube---------Webview9.java
       // img12 =findViewById(R.id.img12); //letter template---template.java
        img11 = findViewById(R.id.img11);//whats app
img12 =findViewById(R.id.img12);
        imageButton= findViewById(R.id.image);




        img1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent a = new Intent(dash.this, webview.class);
                startActivity(a);
            }
        });

        img2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent b = new Intent(dash.this, webview1.class);
                startActivity(b);


            }
        });
        img3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent c = new Intent(dash.this, webview2.class);
                startActivity(c);
            }
        });
        img4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent d = new Intent(dash.this, webview3.class);
                startActivity(d);
            }
        });
        img5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent e = new Intent(dash.this, webview4.class);
                startActivity(e);
            }
        });
        img6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent f = new Intent(dash.this, webview5.class);
                startActivity(f);
            }
        });
        img7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent g = new Intent(dash.this, webview6.class);
                startActivity(g);
            }
        });
        img8.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent h = new Intent(dash.this, webview7.class);
                startActivity(h);
            }
        });
        img9.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(dash.this, webview8.class);
                startActivity(i);
            }
        });
        img10.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent a = new Intent(dash.this, webview9.class);
                startActivity(a);
            }
        });
        img11.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent pk = new Intent(Intent.ACTION_DIAL);
                pk.setData(Uri.parse("tel:+91 89399 02737"));
                startActivity(pk);
            }
        });


        imageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent gh = new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.saveetha.eng"));
                startActivity(gh);

            }
        });
        img12.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent placement = new Intent(dash.this,webview10.class);
                startActivity(placement);
            }
        });

    }
}