package com.saveetha.p2p;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;

/**
 * Opens URLs in Chrome Custom Tabs for faster loading, shared sessions, and SSO support,
 * with automatic fallback to the standard browser if Custom Tabs are unavailable.
 */
public final class CustomTabsHelper {

    private CustomTabsHelper() {
    }

    public static void openUrl(Context context, String url) {
        if (url == null || url.trim().isEmpty()) {
            Toast.makeText(context, "Invalid link", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = Uri.parse(url.trim());
        int toolbarColor = ContextCompat.getColor(context, R.color.gradient_end_color);
        CustomTabColorSchemeParams colorParams = new CustomTabColorSchemeParams.Builder()
                .setToolbarColor(toolbarColor)
                .build();

        CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(colorParams)
                .setShowTitle(true)
                .build();
        try {
            customTabsIntent.launchUrl(context, uri);
        } catch (ActivityNotFoundException e) {
            try {
                context.startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(context, "No browser app found to open link", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
