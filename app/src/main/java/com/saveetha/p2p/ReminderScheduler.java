package com.saveetha.p2p;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.List;

/**
 * Schedules and cancels local notification alarms for exams, deadlines, and exam slot drops.
 * Uses setAndAllowWhileIdle so no restricted SCHEDULE_EXACT_ALARM permission is needed for Play Store.
 */
public final class ReminderScheduler {

    public static final String CHANNEL_ID = "saveetha_reminders_channel";
    public static final String EXTRA_REMINDER_ID = "extra_reminder_id";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_CATEGORY = "extra_category";
    public static final String EXTRA_LINK_URL = "extra_link_url";

    private ReminderScheduler() {
    }

    public static void ensureNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm == null) return;
            NotificationChannel existing = nm.getNotificationChannel(CHANNEL_ID);
            if (existing == null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.reminder_channel_name),
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription(context.getString(R.string.reminder_channel_desc));
                nm.createNotificationChannel(channel);
            }
        }
    }

    public static void schedule(Context context, StudentDataDbHelper.ReminderItem item) {
        if (item == null || item.done || item.triggerAtMillis <= System.currentTimeMillis()) {
            return;
        }
        ensureNotificationChannel(context);

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        PendingIntent pi = buildPendingIntent(context, item.id, item.title, item.category, item.linkUrl);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.triggerAtMillis, pi);
    }

    public static void cancel(Context context, long reminderId) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = buildPendingIntent(context, reminderId, "", "", "");
        am.cancel(pi);
        pi.cancel();
    }

    public static void rescheduleAll(Context context) {
        try (StudentDataDbHelper db = new StudentDataDbHelper(context)) {
            List<StudentDataDbHelper.ReminderItem> items = db.getAllReminders();
            for (StudentDataDbHelper.ReminderItem item : items) {
                if (!item.done && item.triggerAtMillis > System.currentTimeMillis()) {
                    schedule(context, item);
                }
            }
        }
    }

    private static PendingIntent buildPendingIntent(
            Context context, long id, String title, String category, String linkUrl
    ) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_REMINDER_ID, id);
        intent.putExtra(EXTRA_TITLE, title);
        intent.putExtra(EXTRA_CATEGORY, category);
        intent.putExtra(EXTRA_LINK_URL, linkUrl);
        int requestCode = (int) (id & 0x7fffffff);
        return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
