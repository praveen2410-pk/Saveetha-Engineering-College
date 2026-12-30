package com.saveetha.p2p;

import android.Manifest;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONException;
import org.json.JSONObject;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        ReminderScheduler.ensureNotificationChannel(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        long id = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, 0L);
        String title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE);
        String category = intent.getStringExtra(ReminderScheduler.EXTRA_CATEGORY);
        String linkUrl = intent.getStringExtra(ReminderScheduler.EXTRA_LINK_URL);

        if (title == null || title.trim().isEmpty()) {
            title = "Student Reminder";
        }
        String subtitle = (category != null && !category.isEmpty() ? category : "Reminder")
                + (linkUrl != null && !linkUrl.isEmpty() ? " — Tap to open link" : " — Tap to view");

        Intent tapIntent;
        if (linkUrl != null && (linkUrl.startsWith("https://") || linkUrl.startsWith("http://"))) {
            JSONObject cardJson = new JSONObject();
            try {
                cardJson.put("id", "reminder_" + id);
                cardJson.put("name", title);
                cardJson.put("type", "webview");
                cardJson.put("url", linkUrl);
                JSONObject wv = new JSONObject();
                wv.put("enable_cookies", true);
                wv.put("swipe_refresh", true);
                wv.put("enable_zoom", true);
                wv.put("mixed_content", true);
                cardJson.put("webview", wv);
            } catch (JSONException ignored) {
            }
            tapIntent = new Intent(context, WebViewActivity.class);
            tapIntent.putExtra(CardNavigator.EXTRA_CARD_JSON, cardJson.toString());
        } else {
            tapIntent = new Intent(context, RemindersActivity.class);
        }
        tapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                (int) (id & 0x7fffffff),
                tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(subtitle)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        NotificationManagerCompat.from(context).notify((int) (id & 0x7fffffff), builder.build());
    }
}
