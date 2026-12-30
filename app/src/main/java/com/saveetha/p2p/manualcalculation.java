package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class manualcalculation extends AppCompatActivity {

    private LinearLayout subjectContainer;
    private LinearLayout savedSemestersContainer;
    private TextView liveGpaTextView;
    private TextView resultTextView;
    private TextView totalCreditsTextView;
    private TextView emptySemestersText;
    private TextView targetResultTextView;
    private EditText semesterNameEdit;
    private EditText targetCgpaEdit;
    private EditText upcomingCreditsEdit;

    private StudentDataDbHelper db;
    private List<CgpaCalculator.SemesterEntry> savedSemesters = new ArrayList<>();
    private CgpaCalculator.Result currentCgpa = new CgpaCalculator.Result(0.0, 0);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_manualcalculation);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("GPA & CGPA Calculator");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentScroll), true);

        db = new StudentDataDbHelper(this);

        subjectContainer = findViewById(R.id.subjectContainer);
        savedSemestersContainer = findViewById(R.id.savedSemestersContainer);
        liveGpaTextView = findViewById(R.id.liveGpaTextView);
        resultTextView = findViewById(R.id.resultTextView);
        totalCreditsTextView = findViewById(R.id.totalCreditsTextView);
        emptySemestersText = findViewById(R.id.emptySemestersText);
        targetResultTextView = findViewById(R.id.targetResultTextView);
        semesterNameEdit = findViewById(R.id.semesterNameEdit);
        targetCgpaEdit = findViewById(R.id.targetCgpaEdit);
        upcomingCreditsEdit = findViewById(R.id.upcomingCreditsEdit);

        MaterialButton addSubjectButton = findViewById(R.id.addSubjectButton);
        MaterialButton saveSemesterButton = findViewById(R.id.saveSemesterButton);
        MaterialButton addPastSemesterButton = findViewById(R.id.addPastSemesterButton);
        MaterialButton planTargetButton = findViewById(R.id.planTargetButton);
        MaterialButton shareCgpaButton = findViewById(R.id.shareCgpaButton);

        float savedTarget = StudentPrefs.getTargetCgpa(this);
        targetCgpaEdit.setText(String.format(Locale.US, "%.2f", savedTarget));
        upcomingCreditsEdit.setText("22");

        addSubjectButton.setOnClickListener(v -> addSubjectRow(""));
        saveSemesterButton.setOnClickListener(v -> saveCurrentSemester());
        addPastSemesterButton.setOnClickListener(v -> showAddOrEditSemesterDialog(null));
        planTargetButton.setOnClickListener(v -> computeTargetPlan());
        shareCgpaButton.setOnClickListener(v -> shareSummary());

        // Start with 3 ready-to-use rows
        for (int i = 0; i < 3; i++) {
            addSubjectRow("");
        }

        refreshSavedSemesters();
        updateLiveGpa();
    }

    private void addSubjectRow(String initialName) {
        View row = LayoutInflater.from(this).inflate(R.layout.subject_row, subjectContainer, false);
        EditText nameEdit = row.findViewById(R.id.subjectNameEdit);
        Spinner gradeSpinner = row.findViewById(R.id.gradeSpinner);
        Spinner creditSpinner = row.findViewById(R.id.creditSpinner);
        ImageButton removeButton = row.findViewById(R.id.removeRowButton);

        if (initialName != null && !initialName.isEmpty()) {
            nameEdit.setText(initialName);
        } else {
            nameEdit.setHint("Subject " + (subjectContainer.getChildCount() + 1));
        }
        // Default credit spinner to 3 credits (index 2)
        creditSpinner.setSelection(2);

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateLiveGpa();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        gradeSpinner.setOnItemSelectedListener(listener);
        creditSpinner.setOnItemSelectedListener(listener);

        removeButton.setOnClickListener(v -> {
            subjectContainer.removeView(row);
            updateLiveGpa();
        });

        subjectContainer.addView(row);
        updateLiveGpa();
    }

    private CgpaCalculator.Result computeCurrentRows() {
        List<CgpaCalculator.SubjectEntry> entries = new ArrayList<>();
        for (int i = 0; i < subjectContainer.getChildCount(); i++) {
            View row = subjectContainer.getChildAt(i);
            EditText nameEdit = row.findViewById(R.id.subjectNameEdit);
            Spinner gradeSpinner = row.findViewById(R.id.gradeSpinner);
            Spinner creditSpinner = row.findViewById(R.id.creditSpinner);

            String name = nameEdit.getText().toString();
            String grade = String.valueOf(gradeSpinner.getSelectedItem());
            int credits = Integer.parseInt(String.valueOf(creditSpinner.getSelectedItem()));
            entries.add(new CgpaCalculator.SubjectEntry(name, grade, credits));
        }
        return CgpaCalculator.calculateGpa(entries);
    }

    private void updateLiveGpa() {
        CgpaCalculator.Result res = computeCurrentRows();
        liveGpaTextView.setText(String.format(
                Locale.US, "Live GPA: %.2f (%d credits)", res.score, res.totalCredits));
    }

    private void saveCurrentSemester() {
        CgpaCalculator.Result res = computeCurrentRows();
        if (res.totalCredits <= 0) {
            Toast.makeText(this, "Add at least one subject first", Toast.LENGTH_SHORT).show();
            return;
        }
        String name = semesterNameEdit.getText().toString().trim();
        if (name.isEmpty()) {
            name = "Semester " + (savedSemesters.size() + 1);
        }
        long id = db.insertSemester(name, res.score, res.totalCredits);
        if (id != -1) {
            Toast.makeText(this, String.format(Locale.US, "Saved %s (GPA %.2f)", name, res.score),
                    Toast.LENGTH_SHORT).show();
            semesterNameEdit.setText("");
            refreshSavedSemesters();
        } else {
            Toast.makeText(this, "Could not save semester", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshSavedSemesters() {
        savedSemesters = db.getAllSemesters();
        currentCgpa = CgpaCalculator.calculateCgpa(savedSemesters);

        resultTextView.setText(String.format(Locale.US, "%.2f", currentCgpa.score));
        totalCreditsTextView.setText(String.format(Locale.US, "Saved Credits: %d", currentCgpa.totalCredits));

        savedSemestersContainer.removeAllViews();
        emptySemestersText.setVisibility(savedSemesters.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (CgpaCalculator.SemesterEntry sem : savedSemesters) {
            View item = inflater.inflate(R.layout.item_semester_row, savedSemestersContainer, false);
            TextView nameView = item.findViewById(R.id.semNameText);
            TextView detailView = item.findViewById(R.id.semDetailText);
            ImageButton editBtn = item.findViewById(R.id.editSemButton);
            ImageButton deleteBtn = item.findViewById(R.id.deleteSemButton);

            nameView.setText(sem.name);
            detailView.setText(String.format(Locale.US, "GPA %.2f  •  %d credits", sem.gpa, sem.credits));

            editBtn.setOnClickListener(v -> showAddOrEditSemesterDialog(sem));
            deleteBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Delete Semester")
                    .setMessage("Remove \"" + sem.name + "\" from your CGPA history?")
                    .setPositiveButton("Delete", (d, w) -> {
                        db.deleteSemester(sem.id);
                        refreshSavedSemesters();
                    })
                    .setNegativeButton("Cancel", null)
                    .show());

            savedSemestersContainer.addView(item);
        }

        if (semesterNameEdit.getText().toString().trim().isEmpty()) {
            semesterNameEdit.setHint("Semester Name (e.g., Semester " + (savedSemesters.size() + 1) + ")");
        }
    }

    private void showAddOrEditSemesterDialog(CgpaCalculator.SemesterEntry existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_semester, null);
        EditText nameInput = view.findViewById(R.id.dialogSemName);
        EditText gpaInput = view.findViewById(R.id.dialogSemGpa);
        EditText creditsInput = view.findViewById(R.id.dialogSemCredits);

        if (existing != null) {
            nameInput.setText(existing.name);
            gpaInput.setText(String.format(Locale.US, "%.2f", existing.gpa));
            creditsInput.setText(String.valueOf(existing.credits));
        } else {
            nameInput.setText("Semester " + (savedSemesters.size() + 1));
        }

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Past Semester" : "Edit Semester")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String gpaStr = gpaInput.getText().toString().trim();
                    String credStr = creditsInput.getText().toString().trim();
                    if (name.isEmpty() || gpaStr.isEmpty() || credStr.isEmpty()) {
                        Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        double gpa = Double.parseDouble(gpaStr);
                        int credits = Integer.parseInt(credStr);
                        if (gpa < 0 || gpa > 10 || credits <= 0 || credits > 100) {
                            Toast.makeText(this, "Enter GPA 0–10 and valid credits (1–100)", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (existing == null) {
                            db.insertSemester(name, gpa, credits);
                        } else {
                            db.updateSemester(existing.id, name, gpa, credits);
                        }
                        refreshSavedSemesters();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void computeTargetPlan() {
        String targetStr = targetCgpaEdit.getText().toString().trim();
        String creditsStr = upcomingCreditsEdit.getText().toString().trim();
        if (targetStr.isEmpty() || creditsStr.isEmpty()) {
            targetResultTextView.setText("Please enter both target CGPA and upcoming credits.");
            targetResultTextView.setTextColor(ContextCompat.getColor(this, R.color.status_danger));
            return;
        }
        try {
            double target = Double.parseDouble(targetStr);
            int upcoming = Integer.parseInt(creditsStr);
            StudentPrefs.setTargetCgpa(this, (float) target);

            CgpaCalculator.TargetPlan plan = CgpaCalculator.planTargetCgpa(
                    currentCgpa.score, currentCgpa.totalCredits, target, upcoming);
            switch (plan.status) {
                case INVALID_INPUT:
                    targetResultTextView.setText("Enter a target CGPA between 0 and 10 and credits > 0.");
                    targetResultTextView.setTextColor(ContextCompat.getColor(this, R.color.status_danger));
                    break;
                case ALREADY_ACHIEVED:
                    targetResultTextView.setText("Target already achieved with your current saved credits!");
                    targetResultTextView.setTextColor(ContextCompat.getColor(this, R.color.status_safe));
                    break;
                case UNREACHABLE:
                    targetResultTextView.setText(String.format(
                            Locale.US,
                            "You would need %.2f GPA in %d credits — not achievable in a single semester (max 10.00).",
                            plan.requiredGpa, upcoming));
                    targetResultTextView.setTextColor(ContextCompat.getColor(this, R.color.status_danger));
                    break;
                case ACHIEVABLE:
                    targetResultTextView.setText(String.format(
                            Locale.US,
                            "Aim for %.2f GPA across %d upcoming credits to hit %.2f CGPA.",
                            plan.requiredGpa, upcoming, target));
                    targetResultTextView.setTextColor(ContextCompat.getColor(this, R.color.accent_dark));
                    break;
            }
        } catch (NumberFormatException e) {
            targetResultTextView.setText("Please enter valid numeric values.");
            targetResultTextView.setTextColor(ContextCompat.getColor(this, R.color.status_danger));
        }
    }

    private void shareSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("My CGPA Summary (Saveetha Engineering College App)\n");
        sb.append(String.format(Locale.US, "Overall CGPA: %.2f (%d credits)\n",
                currentCgpa.score, currentCgpa.totalCredits));
        for (CgpaCalculator.SemesterEntry sem : savedSemesters) {
            sb.append(String.format(Locale.US, "- %s: GPA %.2f (%d credits)\n",
                    sem.name, sem.gpa, sem.credits));
        }
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, sb.toString().trim());
        startActivity(Intent.createChooser(share, "Share CGPA summary"));
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
