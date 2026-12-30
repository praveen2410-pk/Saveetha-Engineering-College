package com.saveetha.p2p;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 100% offline, deterministic note study helper.
 * Extracts key points, checklists, and Term/Definition flashcards with zero cloud calls or API keys.
 */
public final class StudyHelper {

    private StudyHelper() {
    }

    public static final class Flashcard {
        public final String front;
        public final String back;

        public Flashcard(String front, String back) {
            this.front = front;
            this.back = back;
        }
    }

    public static final class StudyReport {
        public final int wordCount;
        public final int readingMinutes;
        public final List<String> keyPoints;
        public final List<Flashcard> flashcards;

        StudyReport(
                int wordCount,
                int readingMinutes,
                List<String> keyPoints,
                List<Flashcard> flashcards
        ) {
            this.wordCount = wordCount;
            this.readingMinutes = readingMinutes;
            this.keyPoints = Collections.unmodifiableList(keyPoints);
            this.flashcards = Collections.unmodifiableList(flashcards);
        }
    }

    public static StudyReport analyze(String heading, String details) {
        String combined = ((heading != null ? heading.trim() : "") + "\n"
                + (details != null ? details.trim() : "")).trim();
        if (combined.isEmpty()) {
            return new StudyReport(0, 0, Collections.emptyList(), Collections.emptyList());
        }

        String[] words = combined.split("\\s+");
        int wordCount = words.length == 1 && words[0].isEmpty() ? 0 : words.length;
        int readingMinutes = wordCount == 0 ? 0 : Math.max(1, (int) Math.ceil(wordCount / 180.0));

        List<String> keyPoints = new ArrayList<>();
        List<Flashcard> flashcards = new ArrayList<>();

        String safeDetails = details != null ? details : "";
        String[] lines = safeDetails.split("\\r?\\n");
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            String cleaned = stripBulletPrefix(line);
            if (cleaned.isEmpty()) continue;

            // Detect "Term: Definition" or "Term - Definition" flashcards
            Flashcard card = tryExtractFlashcard(cleaned);
            if (card != null && flashcards.size() < 20) {
                flashcards.add(card);
            }

            boolean isBulletOrHeading = isBulletLine(line)
                    || line.startsWith("#")
                    || line.endsWith(":")
                    || line.toUpperCase(java.util.Locale.ROOT).startsWith("TODO")
                    || line.toLowerCase(java.util.Locale.ROOT).contains("important")
                    || line.toLowerCase(java.util.Locale.ROOT).contains("exam");

            if (isBulletOrHeading && keyPoints.size() < 12) {
                keyPoints.add(cleaned);
            }
        }

        // Fallback: take first concise sentences if no explicit bullets/headings were written
        if (keyPoints.isEmpty() && !safeDetails.trim().isEmpty()) {
            String[] sentences = safeDetails.trim().split("(?<=[.!?])\\s+");
            for (String sentence : sentences) {
                String trimmed = sentence.trim();
                if (!trimmed.isEmpty() && trimmed.length() >= 8) {
                    keyPoints.add(trimmed);
                    if (keyPoints.size() >= 5) break;
                }
            }
            if (keyPoints.isEmpty()) {
                keyPoints.add(safeDetails.trim());
            }
        }

        return new StudyReport(wordCount, readingMinutes, keyPoints, flashcards);
    }

    private static boolean isBulletLine(String line) {
        return line.startsWith("- ")
                || line.startsWith("* ")
                || line.startsWith("• ")
                || line.startsWith("☐ ")
                || line.startsWith("☑ ")
                || line.startsWith("[ ] ")
                || line.startsWith("[x] ")
                || line.matches("^\\d+[.)]\\s+.*");
    }

    private static String stripBulletPrefix(String line) {
        String s = line.replaceFirst("^(#+\\s+|[-*•☐☑]\\s+|\\[[ xX]\\]\\s+|\\d+[.)]\\s+)", "");
        return s.trim();
    }

    private static Flashcard tryExtractFlashcard(String line) {
        int sepIdx = line.indexOf(':');
        int sepLen = 1;
        if (sepIdx <= 1) {
            sepIdx = line.indexOf(" - ");
            sepLen = 3;
        }
        if (sepIdx <= 1 || sepIdx >= line.length() - sepLen) {
            return null;
        }
        // Avoid splitting URLs like "https://..."
        if (sepLen == 1 && line.startsWith("//", sepIdx + 1)) {
            return null;
        }
        String front = line.substring(0, sepIdx).trim();
        String back = line.substring(sepIdx + sepLen).trim();
        if (front.length() < 2 || front.length() > 60 || back.length() < 3) {
            return null;
        }
        return new Flashcard(front, back);
    }
}
