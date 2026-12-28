package com.saveetha.p2p;


import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;


public class dash extends AppCompatActivity  {
    public ImageView img1, img2, img3, img4, img5, img6, img7, img8, img9, img10, img11,img12,img13,img14;




    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dash);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        // Custom icon for menu
        toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.hm));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(true);

            getSupportActionBar().setDisplayHomeAsUpEnabled(false);

        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.gradient_end_color));

            // ADD THIS BLOCK for white status bar icons (API 23+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                WindowInsetsControllerCompat insetsController = ViewCompat.getWindowInsetsController(window.getDecorView());
                if (insetsController != null) {
                    insetsController.setAppearanceLightStatusBars(false); // false for dark background, light icons
                }
            }
        }








        //img = findViewById(R.id.image);//banner
        img1 = findViewById(R.id.img1);// saveetha home ----------Webview.java
        img2 = findViewById(R.id.img2);//Moodle--------------Webview1.java
        img3 = findViewById(R.id.img3);//CGPA ----------------manualcalculation.java
        img4 = findViewById(R.id.img4);//food ---------------Webview3.java
        img5 = findViewById(R.id.img5);//hostel--------------Webview4.java
        img6 = findViewById(R.id.img6);//exam slot book ------Webview5.java
        img7 = findViewById(R.id.img7);//bus-----------------Webview6.java
        img8 = findViewById(R.id.img8);//event---------------Webview7.java
        img9 = findViewById(R.id.img9);//Camu----------------Webview8.java
        img10 = findViewById(R.id.img10); // youtube---------Webview9.java
       // img12 =findViewById(R.id.img12); //letter template---template.java
        img11 = findViewById(R.id.img11);//whatsapp
         img12 =findViewById(R.id.img12);
        img13 =findViewById(R.id.img13);//notes
        img14 =findViewById(R.id.img14);//coding profiles



/*
        img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent gh = new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/dev?id=8997229119513586660&hl=en_US&gl=US"));
                startActivity(gh);

            }
        });
*/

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
                Intent c = new Intent(dash.this, manualcalculation.class);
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
        img11.setOnClickListener(v -> {
            Intent pk = new Intent(Intent.ACTION_DIAL);
            pk.setData(Uri.parse("tel:+91 89399 02737"));
            startActivity(pk);
        });


        img12.setOnClickListener(v -> {
            Intent placement = new Intent(dash.this,webview10.class);
            startActivity(placement);
        });
        img13.setOnClickListener(v -> {
            Intent placement = new Intent(dash.this,webviewnotes.class);
            startActivity(placement);
        });//notes

        img14.setOnClickListener(v -> {
            Intent i = new Intent(dash.this,Coding.class);
            startActivity(i);
        });//coding profiles

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu, menu);

        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            return true;
        } else if (id == R.id.action_about_us) {
            openPlayStoreLink();
            return true;
        } else if (id == R.id.action_help) {
            sendHelpEmail();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    @SuppressLint("QueryPermissionsNeeded")
    private void openPlayStoreLink() {
        String playStoreUrl = "https://play.google.com/store/apps/dev?id=8997229119513586660&hl=en_US&gl=US";
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(playStoreUrl));
        startActivity(intent);
    }    private void sendHelpEmail() {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:"));
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"p2psystemsofficial@gmail.com"});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Help Request");

        // Check if there's a Gmail app
        Intent gmailIntent = new Intent(Intent.ACTION_SENDTO);
        gmailIntent.setData(Uri.parse("mailto:"));
        gmailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"p2psystemsofficial@gmail.com"});
        gmailIntent.putExtra(Intent.EXTRA_SUBJECT, "Help Request");
        gmailIntent.setPackage("com.google.android.gm"); // Gmail package name

        // Check if Gmail is installed
        if (gmailIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(gmailIntent);
        } else {
            startActivity(Intent.createChooser(emailIntent, "Send email..."));
        }
    }


}