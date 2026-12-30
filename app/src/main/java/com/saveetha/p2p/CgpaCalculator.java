package com.saveetha.p2p;

import java.util.List;

/**
 * Pure-Java GPA, CGPA, and Target CGPA planner helper.
 */
public final class CgpaCalculator {

    private CgpaCalculator() {
    }

    public static final class SubjectEntry {
        public final String name;
        public final String grade;
        public final int credits;

        public SubjectEntry(String name, String grade, int credits) {
            this.name = name != null ? name.trim() : "";
            this.grade = grade != null ? grade.trim() : "";
            this.credits = credits;
        }
    }

    public static final class SemesterEntry {
        public final long id;
        public final String name;
        public final double gpa;
        public final int credits;

        public SemesterEntry(long id, String name, double gpa, int credits) {
            this.id = id;
            this.name = name != null ? name.trim() : "";
            this.gpa = gpa;
            this.credits = credits;
        }
    }

    public static final class Result {
        public final double score;
        public final int totalCredits;

        public Result(double score, int totalCredits) {
            this.score = score;
            this.totalCredits = totalCredits;
        }
    }

    public enum TargetStatus {
        INVALID_INPUT,
        ALREADY_ACHIEVED,
        ACHIEVABLE,
        UNREACHABLE
    }

    public static final class TargetPlan {
        public final TargetStatus status;
        public final double requiredGpa;

        public TargetPlan(TargetStatus status, double requiredGpa) {
            this.status = status;
            this.requiredGpa = requiredGpa;
        }
    }

    public static double getGradePoint(String grade) {
        if (grade == null) return 0.0;
        switch (grade.trim()) {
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
            case "RA":
            case "SA":
            case "W":
            default:
                return 0.0;
        }
    }

    public static Result calculateGpa(List<SubjectEntry> subjects) {
        if (subjects == null || subjects.isEmpty()) {
            return new Result(0.0, 0);
        }
        double totalPoints = 0.0;
        int totalCredits = 0;
        for (SubjectEntry subject : subjects) {
            if (subject == null || subject.credits <= 0) continue;
            totalPoints += getGradePoint(subject.grade) * subject.credits;
            totalCredits += subject.credits;
        }
        double gpa = totalCredits > 0 ? totalPoints / totalCredits : 0.0;
        return new Result(gpa, totalCredits);
    }

    public static Result calculateCgpa(List<SemesterEntry> semesters) {
        if (semesters == null || semesters.isEmpty()) {
            return new Result(0.0, 0);
        }
        double totalPoints = 0.0;
        int totalCredits = 0;
        for (SemesterEntry sem : semesters) {
            if (sem == null || sem.credits <= 0 || sem.gpa < 0.0 || sem.gpa > 10.0) continue;
            totalPoints += sem.gpa * sem.credits;
            totalCredits += sem.credits;
        }
        double cgpa = totalCredits > 0 ? totalPoints / totalCredits : 0.0;
        return new Result(cgpa, totalCredits);
    }

    public static TargetPlan planTargetCgpa(
            double currentCgpa,
            int completedCredits,
            double targetCgpa,
            int upcomingCredits
    ) {
        if (upcomingCredits <= 0 || completedCredits < 0
                || targetCgpa < 0.0 || targetCgpa > 10.0
                || currentCgpa < 0.0 || currentCgpa > 10.0) {
            return new TargetPlan(TargetStatus.INVALID_INPUT, 0.0);
        }

        double currentPoints = currentCgpa * completedCredits;
        double requiredPoints = targetCgpa * (completedCredits + upcomingCredits);
        double requiredGpa = (requiredPoints - currentPoints) / upcomingCredits;

        if (requiredGpa <= 0.0) {
            return new TargetPlan(TargetStatus.ALREADY_ACHIEVED, 0.0);
        }
        if (requiredGpa > 10.0 + 1e-9) {
            return new TargetPlan(TargetStatus.UNREACHABLE, requiredGpa);
        }
        return new TargetPlan(TargetStatus.ACHIEVABLE, Math.min(10.0, requiredGpa));
    }
}
