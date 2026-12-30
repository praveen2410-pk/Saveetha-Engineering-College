package com.saveetha.p2p;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class NextClassWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int widgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId);
        }
    }

    public static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, NextClassWidgetProvider.class));
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_next_class);

        try (StudentDataDbHelper db = new StudentDataDbHelper(context)) {
            StudentDataDbHelper.TimetableSlot next = db.findNextClassToday();
            if (next != null) {
                views.setTextViewText(R.id.widgetNextClassTitle, next.subject);
                String sub = TimetableActivity.formatTime(next.startMinutes)
                        + (next.room.isEmpty() ? "" : " • Room " + next.room);
                views.setTextViewText(R.id.widgetNextClassSub, sub);
            } else {
                views.setTextViewText(R.id.widgetNextClassTitle, "No more classes today");
                views.setTextViewText(R.id.widgetNextClassSub, "Tap to view timetable");
            }

            StudentDataDbHelper.ReminderItem rem = db.getNextUpcomingReminder();
            if (rem != null) {
                String countdown = RemindersActivity.formatCountdown(rem.triggerAtMillis - System.currentTimeMillis());
                views.setTextViewText(R.id.widgetReminderText, "Next: " + rem.title + " (" + countdown + ")");
            } else {
                views.setTextViewText(R.id.widgetReminderText, "");
            }
        }

        Intent intent = new Intent(context, TimetableActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widgetRoot, pi);

        manager.updateAppWidget(widgetId, views);
    }
}
