package com.saveetha.p2p;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;

public class SubMenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_sub_menu);

        AppConfig.CardItem card = AppConfig.CardItem.fromJsonString(
                getIntent().getStringExtra(CardNavigator.EXTRA_CARD_JSON));
        if (card == null) {
            Toast.makeText(this, "Invalid menu configuration", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(card.name);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentContainer), false);

        LottieAnimationView lottie = findViewById(R.id.headerLottie);
        ImageView headerIcon = findViewById(R.id.headerIcon);
        View headerContainer = findViewById(R.id.headerContainer);

        boolean hasLottie = card.lottieUrl != null && !card.lottieUrl.isEmpty();
        boolean hasIcon = card.headerIcon != null && !card.headerIcon.isEmpty();

        if (!hasLottie && !hasIcon) {
            headerContainer.setVisibility(View.GONE);
        } else {
            if (hasLottie) {
                lottie.setVisibility(View.VISIBLE);
                lottie.setFailureListener(result -> lottie.setVisibility(View.GONE));
                lottie.setAnimationFromUrl(card.lottieUrl);
                lottie.playAnimation();
            }
            if (hasIcon) {
                headerIcon.setImageResource(CardGridAdapter.resolveDrawable(this, card.headerIcon));
                headerIcon.setContentDescription(card.name);
            } else {
                headerIcon.setVisibility(View.GONE);
            }
        }

        RecyclerView recyclerView = findViewById(R.id.subMenuRecyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setAdapter(new CardGridAdapter(card.items, item -> CardNavigator.open(this, item)));
    }
}
