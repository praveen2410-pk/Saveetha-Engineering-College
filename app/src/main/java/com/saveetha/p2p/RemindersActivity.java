package com.saveetha.p2p;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RemindersActivity extends AppCompatActivity {

    public static final String EXTRA_PREFILL_TITLE = "prefill_title";
    public static final String EXTRA_PREFILL_URL = "prefill_url";

    private StudentDataDbHelper db;
    private LinearLayout remindersContainer;
    private TextView emptyText;

    private final ActivityResultLauncher<String> notifPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Toast.makeText(this,
                            "Notifications off — reminders will still show inside the app.",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_reminders);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Exam & Slot Reminders");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        FloatingActionButton addFab = findViewById(R.id.addReminderFab);
        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentScroll), false);
        InsetsHelper.applyMarginInsets(addFab, false);

        ReminderScheduler.ensureNotificationChannel(this);
        requestNotifPermissionIfNeeded();

        db = new StudentDataDbHelper(this);
        remindersContainer = findViewById(R.id.remindersContainer);
        emptyText = findViewById(R.id.emptyRemindersText);

        MaterialButton sebBtn = findViewById(R.id.quickSebReminderButton);
        MaterialButton vivaBtn = findViewById(R.id.quickVivaReminderButton);

        AppConfig config = AppConfig.load(this);
        AppConfig.CardItem sebCard = config.findCardById("seb_assessment");
        AppConfig.CardItem vivaCard = config.findCardById("viva");

        sebBtn.setOnClickListener(v -> showAddDialog(
                "SEB Assessment Slot Drop",
                "Slot Booking",
                sebCard != null ? sebCard.url : "https://lms2.ai.saveetha.in/mod/scheduler/view.php?id=36298"
        ));
        vivaBtn.setOnClickListener(v -> showAddDialog(
                "VIVA Slot Drop",
                "Slot Booking",
                vivaCard != null ? vivaCard.url : "https://lms2.ai.saveetha.in/mod/scheduler/view.php?id=36137"
        ));
        addFab.setOnClickListener(v -> showAddDialog("", "Exam", ""));

        render();

        // If launched from WebViewActivity "Set Reminder for This Page"
        String prefillTitle = getIntent().getStringExtra(EXTRA_PREFILL_TITLE);
        String prefillUrl = getIntent().getStringExtra(EXTRA_PREFILL_URL);
        if (prefillTitle != null || prefillUrl != null) {
            showAddDialog(
                    prefillTitle != null ? prefillTitle + " Reminder" : "",
                    "Slot Booking",
                    prefillUrl != null ? prefillUrl : ""
            );
        }
    }

    private void requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void render() {
        List<StudentDataDbHelper.ReminderItem> items = db.getAllReminders();
        remindersContainer.removeAllViews();
        emptyText.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        SimpleDateFormat dateFmt = new SimpleDateFormat("EEE, dd MMM yyyy • h:mm a", Locale.US);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (StudentDataDbHelper.ReminderItem item : items) {
            View card = inflater.inflate(R.layout.item_reminder, remindersContainer, false);
            TextView catBadge = card.findViewById(R.id.remCategoryBadge);
            TextView countdown = card.findViewById(R.id.remCountdownBadge);
            TextView title = card.findViewById(R.id.remTitleText);
            TextView dateText = card.findViewById(R.id.remDateText);
            TextView notesText = card.findViewById(R.id.remNotesText);
            MaterialButton openLinkBtn = card.findViewById(R.id.remOpenLinkButton);
            MaterialButton doneBtn = card.findViewById(R.id.remDoneButton);
            MaterialButton deleteBtn = card.findViewById(R.id.remDeleteButton);

            catBadge.setText(item.category);
            title.setText(item.title);
            dateText.setText(dateFmt.format(new Date(item.triggerAtMillis)));

            if (!item.notes.isEmpty()) {
                notesText.setVisibility(View.VISIBLE);
                notesText.setText(item.notes);
            }

            if (item.done) {
                countdown.setText("DONE");
                countdown.setTextColor(ContextCompat.getColor(this, R.color.status_safe));
                card.setAlpha(0.65f);
                doneBtn.setText("Undo");
            } else {
                long diff = item.triggerAtMillis - System.currentTimeMillis();
                countdown.setText(formatCountdown(diff));
                int colorRes = diff < 0 ? R.color.status_danger
                        : (diff < 24 * 60 * 60 * 1000L ? R.color.status_warn : R.color.accent_dark);
                countdown.setTextColor(ContextCompat.getColor(this, colorRes));
            }

            if (!item.linkUrl.isEmpty()
                    && (item.linkUrl.startsWith("https://") || item.linkUrl.startsWith("http://"))) {
                openLinkBtn.setVisibility(View.VISIBLE);
                openLinkBtn.setOnClickListener(v -> openLinkInWebView(item.title, item.linkUrl));
            }

            doneBtn.setOnClickListener(v -> {
                boolean nextDone = !item.done;
                db.setReminderDone(item.id, nextDone);
                if (nextDone) {
                    ReminderScheduler.cancel(this, item.id);
                } else {
                    ReminderScheduler.schedule(this, new StudentDataDbHelper.ReminderItem(
                            item.id, item.title, item.category, item.notes, item.linkUrl,
                            item.triggerAtMillis, false));
                }
                render();
            });

            deleteBtn.setOnClickListener(v -> {
                ReminderScheduler.cancel(this, item.id);
                db.deleteReminder(item.id);
                render();
            });

            remindersContainer.addView(card);
        }

        NextClassWidgetProvider.updateAll(this);
    }

    private void openLinkInWebView(String title, String url) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("id", "reminder_link");
            obj.put("name", title);
            obj.put("type", "webview");
            obj.put("url", url);
            JSONObject wv = new JSONObject();
            wv.put("enable_cookies", true);
            wv.put("swipe_refresh", true);
            wv.put("enable_zoom", true);
            wv.put("mixed_content", true);
            obj.put("webview", wv);
            CardNavigator.open(this, AppConfig.CardItem.fromJsonString(obj.toString()));
        } catch (JSONException ignored) {
            CustomTabsHelper.openUrl(this, url);
        }
    }

    private void showAddDialog(String prefillTitle, String prefillCategory, String prefillUrl) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_reminder, null);
        EditText titleInput = view.findViewById(R.id.dialogRemTitle);
        Spinner categorySpinner = view.findViewById(R.id.dialogRemCategory);
        MaterialButton pickDateBtn = view.findViewById(R.id.pickDateButton);
        MaterialButton pickTimeBtn = view.findViewById(R.id.pickTimeButton);
        EditText notesInput = view.findViewById(R.id.dialogRemNotes);
        EditText urlInput = view.findViewById(R.id.dialogRemUrl);

        titleInput.setText(prefillTitle);
        urlInput.setText(prefillUrl);

        String[] categories = getResources().getStringArray(R.array.reminder_category_array);
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equalsIgnoreCase(prefillCategory)) {
                categorySpinner.setSelection(i);
                break;
            }
        }

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR_OF_DAY, 1);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        SimpleDateFormat dFmt = new SimpleDateFormat("dd MMM yyyy", Locale.US);
        SimpleDateFormat tFmt = new SimpleDateFormat("h:mm a", Locale.US);
        pickDateBtn.setText(dFmt.format(cal.getTime()));
        pickTimeBtn.setText(tFmt.format(cal.getTime()));

        pickDateBtn.setOnClickListener(v -> new DatePickerDialog(
                this,
                (dp, year, month, dayOfMonth) -> {
                    cal.set(Calendar.YEAR, year);
                    cal.set(Calendar.MONTH, month);
                    cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    pickDateBtn.setText(dFmt.format(cal.getTime()));
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show());

        pickTimeBtn.setOnClickListener(v -> new TimePickerDialog(
                this,
                (tp, hourOfDay, minute) -> {
                    cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    cal.set(Calendar.MINUTE, minute);
                    pickTimeBtn.setText(tFmt.format(cal.getTime()));
                },
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false
        ).show());

        new AlertDialog.Builder(this)
                .setTitle("New Reminder")
                .setView(view)
                .setPositiveButton("Save", (d, w) -> {
                    String title = titleInput.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(this, "Enter a reminder title", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String category = String.valueOf(categorySpinner.getSelectedItem());
                    String notes = notesInput.getText().toString().trim();
                    String url = urlInput.getText().toString().trim();
                    long triggerAt = cal.getTimeInMillis();

                    long id = db.insertReminder(title, category, notes, url, triggerAt);
                    if (id != -1) {
                        ReminderScheduler.schedule(this, new StudentDataDbHelper.ReminderItem(
                                id, title, category, notes, url, triggerAt, false));
                        Toast.makeText(this,
                                triggerAt > System.currentTimeMillis()
                                        ? "Reminder saved & scheduled!"
                                        : "Reminder saved",
                                Toast.LENGTH_SHORT).show();
                    }
                    render();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static String formatCountdown(long diffMillis) {
        if (diffMillis < -60_000L) return "Passed";
        if (diffMillis <= 60_000L) return "Now!";
        long totalMinutes = diffMillis / 60_000L;
        if (totalMinutes < 60) return "In " + totalMinutes + " min";
        long hours = totalMinutes / 60;
        long mins = totalMinutes % 60;
        if (hours < 24) return mins > 0 ? "In " + hours + "h " + mins + "m" : "In " + hours + "h";
        long days = hours / 24;
        return days == 1 ? "In 1 day" : "In " + days + " days";
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
