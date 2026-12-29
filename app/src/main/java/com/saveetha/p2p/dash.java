package com.saveetha.p2p;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class dash extends AppCompatActivity {

    private AppConfig appConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_dash);

        appConfig = AppConfig.load(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setOverflowIcon(ContextCompat.getDrawable(this, R.drawable.hm));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }

        TextView toolbarTitle = findViewById(R.id.toolbarTitle);
        if (!appConfig.appName.isEmpty()) {
            toolbarTitle.setText(appConfig.appName);
        }

        RecyclerView recyclerView = findViewById(R.id.dashboardRecyclerView);
        InsetsHelper.applyTopBarAndContentInsets(toolbar, recyclerView, false);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setAdapter(new CardGridAdapter(appConfig.cards, card -> CardNavigator.open(this, card)));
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
            openAboutLink();
            return true;
        } else if (id == R.id.action_help) {
            sendHelpEmail();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openAboutLink() {
        if (appConfig.aboutUrl.isEmpty()) return;
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(appConfig.aboutUrl)));
    }

    private void sendHelpEmail() {
        if (appConfig.helpEmail.isEmpty()) return;
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{appConfig.helpEmail});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Help Request");

        Intent gmailIntent = new Intent(emailIntent);
        gmailIntent.setPackage("com.google.android.gm");
        if (gmailIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(gmailIntent);
        } else {
            startActivity(Intent.createChooser(emailIntent, "Send email..."));
        }
    }
}
