package com.saveetha.p2p;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Locale;

public class TimetableActivity extends AppCompatActivity {

    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    private StudentDataDbHelper db;
    private LinearLayout slotsContainer;
    private TextView emptyText;
    private int selectedDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_timetable);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Weekly Timetable");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        FloatingActionButton addFab = findViewById(R.id.addSlotFab);
        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentContainer), false);
        InsetsHelper.applyMarginInsets(addFab, false);

        db = new StudentDataDbHelper(this);
        slotsContainer = findViewById(R.id.slotsContainer);
        emptyText = findViewById(R.id.emptyTimetableText);
        ChipGroup dayChipGroup = findViewById(R.id.dayChipGroup);

        selectedDay = StudentDataDbHelper.todayDayOfWeek();

        for (int i = 0; i < DAYS.length; i++) {
            final int dayValue = i + 1;
            Chip chip = new Chip(this);
            chip.setText(DAYS[i]);
            chip.setCheckable(true);
            chip.setChecked(dayValue == selectedDay);
            chip.setOnClickListener(v -> {
                selectedDay = dayValue;
                renderDay();
            });
            dayChipGroup.addView(chip);
        }

        addFab.setOnClickListener(v -> showAddOrEditDialog(null));
        renderDay();
    }

    private void renderDay() {
        List<StudentDataDbHelper.TimetableSlot> slots = db.getTimetableForDay(selectedDay);
        slotsContainer.removeAllViews();
        emptyText.setVisibility(slots.isEmpty() ? View.VISIBLE : View.GONE);

        int today = StudentDataDbHelper.todayDayOfWeek();
        int nowMins = StudentDataDbHelper.currentMinutesOfDay();
        boolean nextMarked = false;

        LayoutInflater inflater = LayoutInflater.from(this);
        for (StudentDataDbHelper.TimetableSlot slot : slots) {
            View item = inflater.inflate(R.layout.item_timetable_slot, slotsContainer, false);
            MaterialCardView card = item.findViewById(R.id.slotCard);
            TextView startText = item.findViewById(R.id.slotStartText);
            TextView endText = item.findViewById(R.id.slotEndText);
            TextView statusBadge = item.findViewById(R.id.slotStatusBadge);
            TextView subjectText = item.findViewById(R.id.slotSubjectText);
            TextView metaText = item.findViewById(R.id.slotMetaText);
            ImageButton markAttBtn = item.findViewById(R.id.markAttBtn);

            startText.setText(formatTime(slot.startMinutes));
            endText.setText(formatTime(slot.endMinutes));
            subjectText.setText(slot.subject);

            StringBuilder meta = new StringBuilder();
            if (!slot.room.isEmpty()) meta.append("Room ").append(slot.room);
            if (!slot.faculty.isEmpty()) {
                if (meta.length() > 0) meta.append("  •  ");
                meta.append(slot.faculty);
            }
            if (meta.length() == 0) meta.append("Tap to edit details");
            metaText.setText(meta.toString());

            if (selectedDay == today) {
                if (nowMins >= slot.startMinutes && nowMins < slot.endMinutes) {
                    statusBadge.setVisibility(View.VISIBLE);
                    statusBadge.setText("NOW");
                    statusBadge.setBackgroundColor(ContextCompat.getColor(this, R.color.status_safe_bg));
                    statusBadge.setTextColor(ContextCompat.getColor(this, R.color.status_safe));
                    card.setStrokeColor(ContextCompat.getColor(this, R.color.status_safe));
                    card.setStrokeWidth(3);
                    nextMarked = true;
                } else if (!nextMarked && slot.startMinutes > nowMins) {
                    statusBadge.setVisibility(View.VISIBLE);
                    statusBadge.setText("NEXT");
                    statusBadge.setBackgroundColor(ContextCompat.getColor(this, R.color.accent_soft_bg));
                    statusBadge.setTextColor(ContextCompat.getColor(this, R.color.accent_dark));
                    card.setStrokeColor(ContextCompat.getColor(this, R.color.gradient_end_color));
                    card.setStrokeWidth(2);
                    nextMarked = true;
                }
            }

            item.setOnClickListener(v -> showAddOrEditDialog(slot));
            markAttBtn.setOnClickListener(v -> quickMarkAttendance(slot.subject));

            slotsContainer.addView(item);
        }

        // Refresh home screen widget after any timetable update
        NextClassWidgetProvider.updateAll(this);
    }

    private void quickMarkAttendance(String subjectName) {
        String[] choices = {"Mark Present", "Mark Absent"};
        new AlertDialog.Builder(this)
                .setTitle("Attendance: " + subjectName)
                .setItems(choices, (d, which) -> {
                    boolean present = (which == 0);
                    StudentDataDbHelper.AttendanceSubject existing = db.getAttendanceByName(subjectName);
                    long id;
                    int prevA, prevT;
                    if (existing == null) {
                        prevA = 0;
                        prevT = 0;
                        id = db.insertAttendanceSubject(subjectName, present ? 1 : 0, 1,
                                StudentPrefs.getAttendanceTarget(this));
                    } else {
                        prevA = existing.attended;
                        prevT = existing.total;
                        id = existing.id;
                        db.updateAttendanceCounts(id, prevA + (present ? 1 : 0), prevT + 1);
                    }
                    final long finalId = id;
                    Snackbar.make(slotsContainer,
                                    subjectName + " marked " + (present ? "Present" : "Absent"),
                                    Snackbar.LENGTH_LONG)
                            .setAction("Undo", v -> {
                                if (existing == null) {
                                    db.deleteAttendanceSubject(finalId);
                                } else {
                                    db.updateAttendanceCounts(finalId, prevA, prevT);
                                }
                            })
                            .show();
                })
                .show();
    }

    private void showAddOrEditDialog(StudentDataDbHelper.TimetableSlot existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_timetable, null);
        EditText subjectInput = view.findViewById(R.id.dialogSlotSubject);
        EditText roomInput = view.findViewById(R.id.dialogSlotRoom);
        EditText facultyInput = view.findViewById(R.id.dialogSlotFaculty);
        MaterialButton pickStart = view.findViewById(R.id.pickStartButton);
        MaterialButton pickEnd = view.findViewById(R.id.pickEndButton);

        final int[] startMins = {existing != null ? existing.startMinutes : 9 * 60};
        final int[] endMins = {existing != null ? existing.endMinutes : 9 * 60 + 50};

        if (existing != null) {
            subjectInput.setText(existing.subject);
            roomInput.setText(existing.room);
            facultyInput.setText(existing.faculty);
        }
        pickStart.setText("Start: " + formatTime(startMins[0]));
        pickEnd.setText("End: " + formatTime(endMins[0]));

        pickStart.setOnClickListener(v -> new TimePickerDialog(this, (tp, h, m) -> {
            startMins[0] = h * 60 + m;
            pickStart.setText("Start: " + formatTime(startMins[0]));
            if (endMins[0] <= startMins[0]) {
                endMins[0] = Math.min(23 * 60 + 59, startMins[0] + 50);
                pickEnd.setText("End: " + formatTime(endMins[0]));
            }
        }, startMins[0] / 60, startMins[0] % 60, false).show());

        pickEnd.setOnClickListener(v -> new TimePickerDialog(this, (tp, h, m) -> {
            endMins[0] = h * 60 + m;
            pickEnd.setText("End: " + formatTime(endMins[0]));
        }, endMins[0] / 60, endMins[0] % 60, false).show());

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Class (" + DAYS[selectedDay - 1] + ")" : "Edit Class")
                .setView(view)
                .setPositiveButton("Save", (d, w) -> {
                    String subject = subjectInput.getText().toString().trim();
                    if (subject.isEmpty()) {
                        Toast.makeText(this, "Enter a subject name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (endMins[0] <= startMins[0]) {
                        Toast.makeText(this, "End time must be after start time", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existing == null) {
                        db.insertTimetableSlot(selectedDay, subject,
                                roomInput.getText().toString(), facultyInput.getText().toString(),
                                startMins[0], endMins[0]);
                    } else {
                        db.updateTimetableSlot(existing.id, selectedDay, subject,
                                roomInput.getText().toString(), facultyInput.getText().toString(),
                                startMins[0], endMins[0]);
                    }
                    renderDay();
                })
                .setNegativeButton("Cancel", null);

        if (existing != null) {
            builder.setNeutralButton("Delete", (d, w) -> {
                db.deleteTimetableSlot(existing.id);
                renderDay();
            });
        }
        builder.show();
    }

    public static String formatTime(int minutesSinceMidnight) {
        int h24 = (minutesSinceMidnight / 60) % 24;
        int m = minutesSinceMidnight % 60;
        String suffix = h24 >= 12 ? "PM" : "AM";
        int h12 = h24 % 12;
        if (h12 == 0) h12 = 12;
        return String.format(Locale.US, "%d:%02d %s", h12, m, suffix);
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
