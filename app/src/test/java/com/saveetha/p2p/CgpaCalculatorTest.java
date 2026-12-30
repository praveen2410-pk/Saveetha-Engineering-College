package com.saveetha.p2p;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class CgpaCalculatorTest {

    @Test
    public void gradePointMapping() {
        assertEquals(10.0, CgpaCalculator.getGradePoint("O"), 0.001);
        assertEquals(9.0, CgpaCalculator.getGradePoint("A+"), 0.001);
        assertEquals(8.0, CgpaCalculator.getGradePoint("A"), 0.001);
        assertEquals(7.0, CgpaCalculator.getGradePoint("B+"), 0.001);
        assertEquals(6.0, CgpaCalculator.getGradePoint("B"), 0.001);
        assertEquals(0.0, CgpaCalculator.getGradePoint("RA"), 0.001);
        assertEquals(0.0, CgpaCalculator.getGradePoint("SA"), 0.001);
        assertEquals(0.0, CgpaCalculator.getGradePoint("W"), 0.001);
        assertEquals(0.0, CgpaCalculator.getGradePoint(null), 0.001);
    }

    @Test
    public void weightedGpaCalculation() {
        // (10*4 + 9*3 + 0*3) / 10 = 6.7
        CgpaCalculator.Result res = CgpaCalculator.calculateGpa(Arrays.asList(
                new CgpaCalculator.SubjectEntry("DSA", "O", 4),
                new CgpaCalculator.SubjectEntry("DBMS", "A+", 3),
                new CgpaCalculator.SubjectEntry("OS", "RA", 3)
        ));
        assertEquals(10, res.totalCredits);
        assertEquals(6.7, res.score, 0.001);
    }

    @Test
    public void weightedCgpaCalculation() {
        // (8.0*20 + 9.0*30) / 50 = 430/50 = 8.6
        CgpaCalculator.Result res = CgpaCalculator.calculateCgpa(Arrays.asList(
                new CgpaCalculator.SemesterEntry(1, "Sem 1", 8.0, 20),
                new CgpaCalculator.SemesterEntry(2, "Sem 2", 9.0, 30)
        ));
        assertEquals(50, res.totalCredits);
        assertEquals(8.6, res.score, 0.001);
    }

    @Test
    public void emptyInputsReturnZero() {
        assertEquals(0, CgpaCalculator.calculateGpa(Collections.emptyList()).totalCredits);
        assertEquals(0.0, CgpaCalculator.calculateCgpa(Collections.emptyList()).score, 0.001);
    }

    @Test
    public void targetPlannerAchievable() {
        // current 8.0 * 40 = 320; target 8.5 * 60 = 510 -> need 190 / 20 = 9.5
        CgpaCalculator.TargetPlan plan = CgpaCalculator.planTargetCgpa(8.0, 40, 8.5, 20);
        assertEquals(CgpaCalculator.TargetStatus.ACHIEVABLE, plan.status);
        assertEquals(9.5, plan.requiredGpa, 0.001);
    }

    @Test
    public void targetPlannerUnreachable() {
        // current 6.0 * 60 = 360; target 8.5 * 80 = 680 -> need 320 / 20 = 16.0
        CgpaCalculator.TargetPlan plan = CgpaCalculator.planTargetCgpa(6.0, 60, 8.5, 20);
        assertEquals(CgpaCalculator.TargetStatus.UNREACHABLE, plan.status);
        assertTrue(plan.requiredGpa > 10.0);
    }

    @Test
    public void targetPlannerAlreadyAchieved() {
        CgpaCalculator.TargetPlan plan = CgpaCalculator.planTargetCgpa(9.5, 60, 7.0, 20);
        assertEquals(CgpaCalculator.TargetStatus.ALREADY_ACHIEVED, plan.status);
    }

    @Test
    public void targetPlannerInvalidInputs() {
        assertEquals(CgpaCalculator.TargetStatus.INVALID_INPUT,
                CgpaCalculator.planTargetCgpa(8.0, 40, 11.0, 20).status);
        assertEquals(CgpaCalculator.TargetStatus.INVALID_INPUT,
                CgpaCalculator.planTargetCgpa(8.0, 40, 8.5, 0).status);
    }
}
