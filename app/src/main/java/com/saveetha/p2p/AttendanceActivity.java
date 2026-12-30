package com.saveetha.p2p;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Locale;

public class AttendanceActivity extends AppCompatActivity {

    private StudentDataDbHelper db;
    private LinearLayout subjectsContainer;
    private TextView overallPercentText;
    private TextView overallGuidanceText;
    private TextView emptyText;
    private MaterialButton changeTargetButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_attendance);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Attendance Tracker");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        FloatingActionButton addFab = findViewById(R.id.addSubjectFab);
        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentScroll), false);
        InsetsHelper.applyMarginInsets(addFab, false);

        db = new StudentDataDbHelper(this);
        subjectsContainer = findViewById(R.id.subjectsContainer);
        overallPercentText = findViewById(R.id.overallPercentText);
        overallGuidanceText = findViewById(R.id.overallGuidanceText);
        emptyText = findViewById(R.id.emptyAttendanceText);
        changeTargetButton = findViewById(R.id.changeTargetButton);

        changeTargetButton.setOnClickListener(v -> showTargetDialog());
        addFab.setOnClickListener(v -> showAddOrEditDialog(null));

        render();
    }

    private void render() {
        int defaultTarget = StudentPrefs.getAttendanceTarget(this);
        changeTargetButton.setText(String.format(Locale.US, "Target: %d%%", defaultTarget));

        List<StudentDataDbHelper.AttendanceSubject> subjects = db.getAllAttendanceSubjects();
        subjectsContainer.removeAllViews();
        emptyText.setVisibility(subjects.isEmpty() ? View.VISIBLE : View.GONE);

        int sumAttended = 0;
        int sumTotal = 0;

        LayoutInflater inflater = LayoutInflater.from(this);
        for (StudentDataDbHelper.AttendanceSubject sub : subjects) {
            sumAttended += sub.attended;
            sumTotal += sub.total;

            AttendanceCalculator.Summary summary =
                    AttendanceCalculator.calculate(sub.attended, sub.total, sub.targetPercent);

            View card = inflater.inflate(R.layout.item_attendance_subject, subjectsContainer, false);
            TextView nameText = card.findViewById(R.id.subjectNameText);
            TextView badgeText = card.findViewById(R.id.subjectPercentBadge);
            ProgressBar progress = card.findViewById(R.id.subjectProgress);
            TextView countsText = card.findViewById(R.id.subjectCountsText);
            TextView guidanceText = card.findViewById(R.id.subjectGuidanceText);
            MaterialButton presentBtn = card.findViewById(R.id.presentButton);
            MaterialButton absentBtn = card.findViewById(R.id.absentButton);
            ImageButton editBtn = card.findViewById(R.id.editSubjectButton);

            nameText.setText(sub.name);
            badgeText.setText(summary.formattedPercent());
            progress.setProgress((int) Math.round(summary.percentage));
            countsText.setText(String.format(Locale.US, "Attended %d / %d classes  •  Target %d%%",
                    sub.attended, sub.total, sub.targetPercent));
            guidanceText.setText(summary.guidanceMessage());

            int fgColor;
            int bgColor;
            switch (summary.status) {
                case SAFE:
                    fgColor = ContextCompat.getColor(this, R.color.status_safe);
                    bgColor = ContextCompat.getColor(this, R.color.status_safe_bg);
                    break;
                case WARNING:
                    fgColor = ContextCompat.getColor(this, R.color.status_warn);
                    bgColor = ContextCompat.getColor(this, R.color.status_warn_bg);
                    break;
                case DANGER:
                    fgColor = ContextCompat.getColor(this, R.color.status_danger);
                    bgColor = ContextCompat.getColor(this, R.color.status_danger_bg);
                    break;
                default:
                    fgColor = ContextCompat.getColor(this, R.color.text_secondary);
                    bgColor = ContextCompat.getColor(this, R.color.surface_bg);
                    break;
            }
            badgeText.setTextColor(fgColor);
            badgeText.setBackgroundColor(bgColor);
            guidanceText.setTextColor(fgColor);
            progress.setProgressTintList(ColorStateList.valueOf(fgColor));

            presentBtn.setOnClickListener(v -> markAttendance(sub, true));
            absentBtn.setOnClickListener(v -> markAttendance(sub, false));
            editBtn.setOnClickListener(v -> showAddOrEditDialog(sub));

            subjectsContainer.addView(card);
        }

        AttendanceCalculator.Summary overall =
                AttendanceCalculator.calculate(sumAttended, sumTotal, defaultTarget);
        overallPercentText.setText(overall.formattedPercent());
        overallGuidanceText.setText(sumTotal > 0
                ? String.format(Locale.US, "%d / %d total  •  %s",
                sumAttended, sumTotal, overall.guidanceMessage())
                : "Add your subjects below to track safe bunks and recovery classes.");
    }

    private void markAttendance(StudentDataDbHelper.AttendanceSubject sub, boolean present) {
        int prevAttended = sub.attended;
        int prevTotal = sub.total;
        int newAttended = prevAttended + (present ? 1 : 0);
        int newTotal = prevTotal + 1;
        db.updateAttendanceCounts(sub.id, newAttended, newTotal);
        render();
        Snackbar.make(subjectsContainer,
                        sub.name + ": marked " + (present ? "Present" : "Absent"),
                        Snackbar.LENGTH_LONG)
                .setAction("Undo", v -> {
                    db.updateAttendanceCounts(sub.id, prevAttended, prevTotal);
                    render();
                })
                .show();
    }

    private void showAddOrEditDialog(StudentDataDbHelper.AttendanceSubject existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_attendance, null);
        EditText nameInput = view.findViewById(R.id.dialogSubjectName);
        EditText attendedInput = view.findViewById(R.id.dialogAttended);
        EditText totalInput = view.findViewById(R.id.dialogTotal);
        EditText targetInput = view.findViewById(R.id.dialogTarget);

        int defaultTarget = StudentPrefs.getAttendanceTarget(this);
        if (existing != null) {
            nameInput.setText(existing.name);
            attendedInput.setText(String.valueOf(existing.attended));
            totalInput.setText(String.valueOf(existing.total));
            targetInput.setText(String.valueOf(existing.targetPercent));
        } else {
            attendedInput.setText("0");
            totalInput.setText("0");
            targetInput.setText(String.valueOf(defaultTarget));
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Subject" : "Edit Subject")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Enter a subject name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        int attended = parseOrZero(attendedInput.getText().toString());
                        int total = parseOrZero(totalInput.getText().toString());
                        int target = targetInput.getText().toString().trim().isEmpty()
                                ? defaultTarget
                                : Integer.parseInt(targetInput.getText().toString().trim());
                        if (attended > total) {
                            Toast.makeText(this, "Attended cannot exceed total classes", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (existing == null) {
                            db.insertAttendanceSubject(name, attended, total, target);
                        } else {
                            db.updateAttendanceSubject(existing.id, name, attended, total, target);
                        }
                        render();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid numbers entered", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null);

        if (existing != null) {
            builder.setNeutralButton("Delete", (d, w) -> {
                db.deleteAttendanceSubject(existing.id);
                render();
            });
        }
        builder.show();
    }

    private void showTargetDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(StudentPrefs.getAttendanceTarget(this)));
        input.setPadding(48, 32, 48, 24);
        new AlertDialog.Builder(this)
                .setTitle("Default Target Attendance %")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        int target = Integer.parseInt(input.getText().toString().trim());
                        StudentPrefs.setAttendanceTarget(this, target);
                        render();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Enter a valid number (50–100)", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static int parseOrZero(String text) {
        String trimmed = text != null ? text.trim() : "";
        return trimmed.isEmpty() ? 0 : Math.max(0, Integer.parseInt(trimmed));
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
