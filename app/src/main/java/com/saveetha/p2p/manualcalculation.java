package com.saveetha.p2p;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class manualcalculation extends AppCompatActivity {

    private LinearLayout subjectContainer;
    private int subjectCount = 0;
    private final List<Pair<Double, Integer>> semesterData = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeLightBars(this);
        setContentView(R.layout.activity_manualcalculation);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.root), true);

        subjectContainer = findViewById(R.id.subjectContainer);

        Button addSubjectButton = findViewById(R.id.addSubjectButton);
        Button calculateGpaButton = findViewById(R.id.calculateGpaButton);
        Button calculateCgpaButton = findViewById(R.id.calculateCgpaButton);
        TextView resultTextView = findViewById(R.id.resultTextView);
        TextView totalCreditsTextView = findViewById(R.id.totalCreditsTextView);

        addSubjectButton.setOnClickListener(view -> addSubjectRow());

        calculateGpaButton.setOnClickListener(view -> {
            double gpa = calculateGPA();
            int totalCredits = getTotalCredits();

            if (totalCredits > 0) {
                semesterData.add(new Pair<>(gpa, totalCredits));
                resultTextView.setText(String.format(Locale.getDefault(), "Semester GPA: %.2f", gpa));
                totalCreditsTextView.setText(String.format(Locale.getDefault(), "Total Credits: %d", totalCredits));
                clearSubjectRows();
            } else {
                Toast.makeText(this, "Please add subjects", Toast.LENGTH_SHORT).show();
            }
        });

        calculateCgpaButton.setOnClickListener(view -> {
            if (!semesterData.isEmpty()) {
                double cgpa = calculateCGPA();
                resultTextView.setText(String.format(Locale.getDefault(), "CGPA: %.2f", cgpa));
            } else {
                Toast.makeText(this, "Please add GPA for at least one semester", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Function to dynamically add a subject row
    @SuppressLint("SetTextI18n")
    private void addSubjectRow() {
        subjectCount++;
        LayoutInflater inflater = getLayoutInflater();
        View subjectRow = inflater.inflate(R.layout.subject_row, subjectContainer, false);
        TextView subjectTitle = subjectRow.findViewById(R.id.subjectTitle);
        subjectTitle.setText("Subject " + subjectCount);
        subjectContainer.addView(subjectRow);
    }

    // Calculate GPA for the current semester
    private double calculateGPA() {
        double totalPoints = 0.0;
        int totalCredits = 0;

        for (int i = 0; i < subjectContainer.getChildCount(); i++) {
            View subjectRow = subjectContainer.getChildAt(i);
            Spinner gradeSpinner = subjectRow.findViewById(R.id.gradeSpinner);
            Spinner creditSpinner = subjectRow.findViewById(R.id.creditSpinner);

            double grade = getGradePoint(gradeSpinner.getSelectedItem().toString());
            int credit = Integer.parseInt(creditSpinner.getSelectedItem().toString());

            totalPoints += grade * credit;
            totalCredits += credit;
        }

        return (totalCredits > 0) ? totalPoints / totalCredits : 0.0;
    }

    // Get the total credits for the current semester
    private int getTotalCredits() {
        int totalCredits = 0;
        for (int i = 0; i < subjectContainer.getChildCount(); i++) {
            View subjectRow = subjectContainer.getChildAt(i);
            Spinner creditSpinner = subjectRow.findViewById(R.id.creditSpinner);
            totalCredits += Integer.parseInt(creditSpinner.getSelectedItem().toString());
        }
        return totalCredits;
    }

    // Convert grade letter to grade point
    private double getGradePoint(String grade) {
        switch (grade) {
            case "O":
                return 10.0;
            case "A+":
                return 9.0;
            case "A":
                return 8.0;
            case "B+":
                return 7.0;
            case "B":
                return 6.0;
            case "RA":  // RA, SA, and W should return 0 points
            case "SA":
            case "W":
                return 0.0;
            default:
                return 0.0;
        }
    }
    // Calculate CGPA across all semesters
    private double calculateCGPA() {
        double totalPoints = 0.0;
        int totalCredits = 0;

        for (Pair<Double, Integer> semester : semesterData) {
            double gpa = semester.first;
            int credits = semester.second;
            totalPoints += gpa * credits;
            totalCredits += credits;
        }

        return (totalCredits > 0) ? totalPoints / totalCredits : 0.0;
    }

    // Clear all subject rows to prepare for the next semester
    private void clearSubjectRows() {
        subjectContainer.removeAllViews();
        subjectCount = 0;
    }
    // Helper class to store GPA and total credits as a pair
    public static class Pair<F, S> {
        public final F first;
        public final S second;

        public Pair(F first, S second) {
            this.first = first;
            this.second = second;
        }
    }
}
