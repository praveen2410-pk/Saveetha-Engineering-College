package com.saveetha.p2p;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;
import java.util.Locale;

public class dash extends AppCompatActivity {

    private AppConfig appConfig;
    private TextView toolbarTitle;
    private CardGridAdapter cardAdapter;
    private EditText searchEdit;
    private TextView deptPillText;
    private TextView statNextClassValue;
    private TextView statAttendanceValue;
    private TextView statReminderValue;
    private TextView statCgpaValue;
    private View pinnedLmsScroll;
    private ChipGroup pinnedLmsChipGroup;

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

        toolbarTitle = findViewById(R.id.toolbarTitle);
        if (!appConfig.appName.isEmpty()) {
            toolbarTitle.setText(appConfig.appName);
        }

        RecyclerView recyclerView = findViewById(R.id.dashboardRecyclerView);
        searchEdit = findViewById(R.id.dashboardSearchEdit);
        deptPillText = findViewById(R.id.deptPillText);
        statNextClassValue = findViewById(R.id.statNextClassValue);
        statAttendanceValue = findViewById(R.id.statAttendanceValue);
        statReminderValue = findViewById(R.id.statReminderValue);
        statCgpaValue = findViewById(R.id.statCgpaValue);
        pinnedLmsScroll = findViewById(R.id.pinnedLmsScroll);
        pinnedLmsChipGroup = findViewById(R.id.pinnedLmsChipGroup);

        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentContainer), false);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        cardAdapter = new CardGridAdapter(appConfig.cards, card -> CardNavigator.open(this, card));
        recyclerView.setAdapter(cardAdapter);

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderCards(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        deptPillText.setOnClickListener(v -> showDepartmentPicker());
        findViewById(R.id.statNextClass).setOnClickListener(v ->
                startActivity(new Intent(this, TimetableActivity.class)));
        findViewById(R.id.statAttendance).setOnClickListener(v ->
                startActivity(new Intent(this, AttendanceActivity.class)));
        findViewById(R.id.statReminder).setOnClickListener(v ->
                startActivity(new Intent(this, RemindersActivity.class)));
        findViewById(R.id.statCgpa).setOnClickListener(v ->
                startActivity(new Intent(this, manualcalculation.class)));

        refreshTodaySummary();

        // Silent throttled remote config check (keeps LMS & slot-booking links fresh)
        RemoteConfigManager.fetchIfNeeded(this, appConfig, false, (updated, message, config) -> {
            if (updated && config != null) {
                appConfig = config;
                if (!appConfig.appName.isEmpty()) {
                    toolbarTitle.setText(appConfig.appName);
                }
                renderCards(searchEdit.getText().toString());
                refreshPinnedLms();
            }
        });

        if (!StudentPrefs.isOnboardingDone(this)) {
            showDepartmentPicker();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshTodaySummary();
    }

    private void renderCards(String query) {
        List<AppConfig.CardItem> displayed = appConfig.searchAll(query);
        cardAdapter.updateItems(displayed);
    }

    private void refreshTodaySummary() {
        String deptCode = StudentPrefs.getDepartmentCode(this);
        if (deptCode.isEmpty()) {
            deptPillText.setText("Set Dept");
        } else {
            deptPillText.setText(StudentPrefs.labelForCode(deptCode) + " • Y" + StudentPrefs.getYear(this));
        }

        try (StudentDataDbHelper db = new StudentDataDbHelper(this)) {
            StudentDataDbHelper.TimetableSlot next = db.findNextClassToday();
            if (next != null) {
                statNextClassValue.setText(next.subject + " • " + TimetableActivity.formatTime(next.startMinutes));
            } else {
                statNextClassValue.setText("No more today");
            }

            List<StudentDataDbHelper.AttendanceSubject> subjects = db.getAllAttendanceSubjects();
            if (subjects.isEmpty()) {
                statAttendanceValue.setText("Start tracking");
                statAttendanceValue.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            } else {
                int sumA = 0, sumT = 0;
                AttendanceCalculator.Summary worst = null;
                String worstName = "";
                for (StudentDataDbHelper.AttendanceSubject sub : subjects) {
                    sumA += sub.attended;
                    sumT += sub.total;
                    AttendanceCalculator.Summary s =
                            AttendanceCalculator.calculate(sub.attended, sub.total, sub.targetPercent);
                    if (s.total > 0 && (worst == null || s.percentage < worst.percentage)) {
                        worst = s;
                        worstName = sub.name;
                    }
                }
                if (worst != null && worst.status != AttendanceCalculator.Status.SAFE) {
                    statAttendanceValue.setText(worstName + ": " + worst.formattedPercent());
                    statAttendanceValue.setTextColor(ContextCompat.getColor(this,
                            worst.status == AttendanceCalculator.Status.DANGER
                                    ? R.color.status_danger : R.color.status_warn));
                } else {
                    AttendanceCalculator.Summary overall = AttendanceCalculator.calculate(
                            sumA, sumT, StudentPrefs.getAttendanceTarget(this));
                    statAttendanceValue.setText(overall.total > 0 ? overall.formattedPercent() + " (Safe)" : "Add classes");
                    statAttendanceValue.setTextColor(ContextCompat.getColor(this,
                            overall.total > 0 ? R.color.status_safe : R.color.text_primary));
                }
            }

            StudentDataDbHelper.ReminderItem rem = db.getNextUpcomingReminder();
            if (rem != null) {
                String countdown = RemindersActivity.formatCountdown(rem.triggerAtMillis - System.currentTimeMillis());
                statReminderValue.setText(rem.title + " (" + countdown + ")");
            } else {
                statReminderValue.setText("None upcoming");
            }

            List<CgpaCalculator.SemesterEntry> sems = db.getAllSemesters();
            if (!sems.isEmpty()) {
                CgpaCalculator.Result cgpa = CgpaCalculator.calculateCgpa(sems);
                statCgpaValue.setText(String.format(Locale.US, "%.2f (%d cr)", cgpa.score, cgpa.totalCredits));
            } else {
                statCgpaValue.setText("Calculate");
            }
        }

        refreshPinnedLms();
    }

    private void refreshPinnedLms() {
        String deptCode = StudentPrefs.getDepartmentCode(this);
        List<String> pinnedIds = StudentPrefs.pinnedLmsIdsForDepartment(deptCode);
        pinnedLmsChipGroup.removeAllViews();

        if (!deptCode.isEmpty()) {
            for (String cardId : pinnedIds) {
                AppConfig.CardItem card = appConfig.findCardById(cardId);
                if (card == null) continue;
                Chip chip = new Chip(this);
                chip.setText("LMS: " + card.name);
                chip.setChipBackgroundColorResource(R.color.accent_soft_bg);
                chip.setTextColor(ContextCompat.getColor(this, R.color.accent_dark));
                chip.setOnClickListener(v -> CardNavigator.open(this, card));
                pinnedLmsChipGroup.addView(chip);
            }
        }

        pinnedLmsScroll.setVisibility(pinnedLmsChipGroup.getChildCount() > 0 ? View.VISIBLE : View.GONE);
    }

    private void showDepartmentPicker() {
        String[] depts = getResources().getStringArray(R.array.department_array);
        final int[] selectedIndex = {StudentPrefs.indexForCode(StudentPrefs.getDepartmentCode(this))};

        new AlertDialog.Builder(this)
                .setTitle("Personalize Dashboard (No Login)")
                .setSingleChoiceItems(depts, selectedIndex[0], (d, which) -> selectedIndex[0] = which)
                .setPositiveButton("Next", (d, w) -> showYearPicker(StudentPrefs.codeForIndex(selectedIndex[0])))
                .setNegativeButton("Skip", (d, w) -> StudentPrefs.setOnboardingDone(this, true))
                .show();
    }

    private void showYearPicker(String deptCode) {
        String[] years = getResources().getStringArray(R.array.year_array);
        final int[] selectedYear = {Math.max(0, StudentPrefs.getYear(this) - 1)};

        new AlertDialog.Builder(this)
                .setTitle("Select Year (" + StudentPrefs.labelForCode(deptCode) + ")")
                .setSingleChoiceItems(years, selectedYear[0], (d, which) -> selectedYear[0] = which)
                .setPositiveButton("Save", (d, w) -> {
                    StudentPrefs.setDepartmentAndYear(this, deptCode, selectedYear[0] + 1);
                    refreshTodaySummary();
                    Toast.makeText(this, "Pinned your department LMS links!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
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
        if (id == R.id.action_my_department) {
            showDepartmentPicker();
            return true;
        } else if (id == R.id.action_check_updates) {
            Toast.makeText(this, "Checking for updated links...", Toast.LENGTH_SHORT).show();
            RemoteConfigManager.fetchIfNeeded(this, appConfig, true, (updated, message, config) -> {
                if (updated && config != null) {
                    appConfig = config;
                    if (!appConfig.appName.isEmpty()) {
                        toolbarTitle.setText(appConfig.appName);
                    }
                    renderCards(searchEdit.getText().toString());
                    refreshPinnedLms();
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            });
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
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Help Request (v12.0.0)");

        Intent gmailIntent = new Intent(emailIntent);
        gmailIntent.setPackage("com.google.android.gm");
        if (gmailIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(gmailIntent);
        } else {
            startActivity(Intent.createChooser(emailIntent, "Send email..."));
        }
    }
}
