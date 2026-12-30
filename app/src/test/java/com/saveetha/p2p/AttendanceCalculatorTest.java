package com.saveetha.p2p;

import org.junit.Test;

import static org.junit.Assert.*;

public class AttendanceCalculatorTest {

    @Test
    public void noClassesHandledCleanly() {
        AttendanceCalculator.Summary s = AttendanceCalculator.calculate(0, 0, 75);
        assertEquals(AttendanceCalculator.Status.NO_CLASSES, s.status);
        assertEquals("—", s.formattedPercent());
        assertEquals(0, s.classesCanSkip);
        assertEquals(0, s.classesMustAttend);
    }

    @Test
    public void safeBunkCalculationExact75Percent() {
        // 15/20 = 75% -> can skip 0 classes (15/21 = 71.4%)
        AttendanceCalculator.Summary s = AttendanceCalculator.calculate(15, 20, 75);
        assertEquals(AttendanceCalculator.Status.SAFE, s.status);
        assertEquals(75.0, s.percentage, 0.001);
        assertEquals(0, s.classesCanSkip);
        assertTrue(s.guidanceMessage().contains("On track"));
    }

    @Test
    public void safeBunkCalculationWithBuffer() {
        // 18/20 = 90% -> can skip 4 classes (18/24 = 75%, 18/25 = 72%)
        AttendanceCalculator.Summary s = AttendanceCalculator.calculate(18, 20, 75);
        assertEquals(AttendanceCalculator.Status.SAFE, s.status);
        assertEquals(4, s.classesCanSkip);
        assertTrue(s.guidanceMessage().contains("4 classes"));
    }

    @Test
    public void recoveryCalculationWarningBand() {
        // 14/19 = 73.68% -> warning (< 75 and >= 70); attend 1 -> 15/20 = 75%
        AttendanceCalculator.Summary s = AttendanceCalculator.calculate(14, 19, 75);
        assertEquals(AttendanceCalculator.Status.WARNING, s.status);
        assertEquals(1, s.classesMustAttend);
        assertTrue(s.guidanceMessage().contains("next 1 class"));
    }

    @Test
    public void recoveryCalculationDangerBand() {
        // 10/20 = 50% -> danger; need (0.75*20 - 10)/0.25 = 20 classes -> 30/40 = 75%
        AttendanceCalculator.Summary s = AttendanceCalculator.calculate(10, 20, 75);
        assertEquals(AttendanceCalculator.Status.DANGER, s.status);
        assertEquals(20, s.classesMustAttend);
        assertTrue(s.guidanceMessage().contains("next 20 classes"));
    }

    @Test
    public void attendedClampedToTotal() {
        AttendanceCalculator.Summary s = AttendanceCalculator.calculate(25, 20, 75);
        assertEquals(20, s.attended);
        assertEquals(100.0, s.percentage, 0.001);
    }

    @Test
    public void hundredPercentTargetWithMisses() {
        AttendanceCalculator.Summary s = AttendanceCalculator.calculate(9, 10, 100);
        assertEquals(AttendanceCalculator.Status.DANGER, s.status);
        assertTrue(s.guidanceMessage().contains("100%"));
    }
}
