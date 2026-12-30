package com.saveetha.p2p;

import org.junit.Test;

import static org.junit.Assert.*;

public class StudyHelperTest {

    @Test
    public void emptyNoteReturnsEmptyReport() {
        StudyHelper.StudyReport report = StudyHelper.analyze("", "   ");
        assertEquals(0, report.wordCount);
        assertEquals(0, report.readingMinutes);
        assertTrue(report.keyPoints.isEmpty());
        assertTrue(report.flashcards.isEmpty());
    }

    @Test
    public void extractsBulletsAndFlashcardsWithoutSplittingUrls() {
        String details = "- Deadlock: Four conditions hold simultaneously\n"
                + "☐ Semaphore - Synchronization primitive for threads\n"
                + "Reference: https://example.com/os-notes\n"
                + "Important for exam revision!";

        StudyHelper.StudyReport report = StudyHelper.analyze("OS Unit 2", details);
        assertTrue(report.wordCount >= 15);
        assertTrue(report.readingMinutes >= 1);
        assertTrue(report.keyPoints.size() >= 3);
        assertEquals(3, report.flashcards.size()); // Deadlock, Semaphore, Reference
        assertEquals("Deadlock", report.flashcards.get(0).front);
        assertEquals("Semaphore", report.flashcards.get(1).front);
    }

    @Test
    public void ignoresBareUrlAsFlashcard() {
        String details = "https://saveetha.ac.in/portal";
        StudyHelper.StudyReport report = StudyHelper.analyze("Link", details);
        assertTrue(report.flashcards.isEmpty());
        assertFalse(report.keyPoints.isEmpty());
    }

    @Test
    public void sentenceFallbackWhenNoBullets() {
        String details = "Normalization reduces redundancy in databases. Indexing speeds up SELECT queries.";
        StudyHelper.StudyReport report = StudyHelper.analyze("DBMS", details);
        assertEquals(2, report.keyPoints.size());
    }
}
