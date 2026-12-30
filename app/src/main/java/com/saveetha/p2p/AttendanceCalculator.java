package com.saveetha.p2p;

import java.util.Locale;

/**
 * Pure-Java attendance calculation helper for safe-bunk and recovery planning.
 */
public final class AttendanceCalculator {

    private AttendanceCalculator() {
    }

    public enum Status {
        NO_CLASSES,
        SAFE,
        WARNING,
        DANGER
    }

    public static final class Summary {
        public final int attended;
        public final int total;
        public final int targetPercent;
        public final double percentage;
        public final int classesCanSkip;
        public final int classesMustAttend;
        public final Status status;

        Summary(
                int attended,
                int total,
                int targetPercent,
                double percentage,
                int classesCanSkip,
                int classesMustAttend,
                Status status
        ) {
            this.attended = attended;
            this.total = total;
            this.targetPercent = targetPercent;
            this.percentage = percentage;
            this.classesCanSkip = classesCanSkip;
            this.classesMustAttend = classesMustAttend;
            this.status = status;
        }

        public String formattedPercent() {
            if (total <= 0) return "—";
            return String.format(Locale.US, "%.1f%%", percentage);
        }

        public String guidanceMessage() {
            if (total <= 0) {
                return "No classes logged yet. Tap + Present or + Absent to start tracking.";
            }
            if (percentage >= targetPercent) {
                if (classesCanSkip <= 0) {
                    return "On track at " + targetPercent + "%. Attend next class to stay safe.";
                }
                return "Safe! You can skip " + classesCanSkip
                        + (classesCanSkip == 1 ? " class." : " classes.");
            }
            if (targetPercent >= 100) {
                return "Target is 100% — already missed " + (total - attended) + " class(es).";
            }
            return "Attend next " + classesMustAttend
                    + (classesMustAttend == 1 ? " class" : " classes")
                    + " to reach " + targetPercent + "%.";
        }
    }

    public static Summary calculate(int attended, int total, int targetPercent) {
        int clampedTarget = Math.max(1, Math.min(100, targetPercent));
        int safeTotal = Math.max(0, total);
        int safeAttended = Math.max(0, Math.min(attended, safeTotal));

        if (safeTotal == 0) {
            return new Summary(0, 0, clampedTarget, 0.0, 0, 0, Status.NO_CLASSES);
        }

        double pct = (safeAttended * 100.0) / safeTotal;
        double targetRatio = clampedTarget / 100.0;

        int canSkip = 0;
        int mustAttend = 0;
        Status status;

        if (safeAttended * 100 >= clampedTarget * safeTotal) {
            // Maximum integer s such that safeAttended / (safeTotal + s) >= targetRatio
            canSkip = (int) Math.floor((safeAttended / targetRatio) - safeTotal + 1e-9);
            if (canSkip < 0) canSkip = 0;
            status = Status.SAFE;
        } else {
            if (clampedTarget < 100) {
                // Minimum integer x such that (safeAttended + x) / (safeTotal + x) >= targetRatio
                double numerator = (targetRatio * safeTotal) - safeAttended;
                double denominator = 1.0 - targetRatio;
                mustAttend = (int) Math.ceil((numerator / denominator) - 1e-9);
                if (mustAttend < 1) mustAttend = 1;
            }
            status = (pct >= clampedTarget - 5.0) ? Status.WARNING : Status.DANGER;
        }

        return new Summary(safeAttended, safeTotal, clampedTarget, pct, canSkip, mustAttend, status);
    }
}
