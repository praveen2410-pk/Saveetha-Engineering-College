package com.saveetha.p2p;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ComingSoonActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_coming_soon);

        AppConfig.CardItem card = AppConfig.CardItem.fromJsonString(
                getIntent().getStringExtra(CardNavigator.EXTRA_CARD_JSON));

        String title = card != null ? card.name : getString(R.string.app_name);
        String message = (card != null && !card.message.isEmpty())
                ? card.message
                : "Feature coming soon...";

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentContainer), false);

        TextView messageTextView = findViewById(R.id.messageTextView);
        messageTextView.setText(message);
    }
}
