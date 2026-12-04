package de.uni_passau.fim.se2.sa.slicing.coverage;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

class CoverageTrackerTest {

    @BeforeEach
    void setUp() {
        // Reset the tracker before each test
        CoverageTracker.reset();
    }

    @Test
    void testTrackLineVisit() {
        CoverageTracker.trackLineVisit(10);
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertEquals(1, visitedLines.size(), "Should have one visited line");
        assertTrue(visitedLines.contains(10), "Should contain line 10");
    }

    @Test
    void testTrackMultipleLineVisits() {
        CoverageTracker.trackLineVisit(5);
        CoverageTracker.trackLineVisit(10);
        CoverageTracker.trackLineVisit(15);
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertEquals(3, visitedLines.size(), "Should have three visited lines");
        assertTrue(visitedLines.contains(5), "Should contain line 5");
        assertTrue(visitedLines.contains(10), "Should contain line 10");
        assertTrue(visitedLines.contains(15), "Should contain line 15");
    }

    @Test
    void testTrackSameLineTwice() {
        CoverageTracker.trackLineVisit(20);
        CoverageTracker.trackLineVisit(20);
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertEquals(1, visitedLines.size(), "Should have only one unique line");
        assertTrue(visitedLines.contains(20), "Should contain line 20");
    }

    @Test
    void testTrackNegativeLineNumber() {
        CoverageTracker.trackLineVisit(-1);
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertEquals(1, visitedLines.size(), "Should track negative line numbers");
        assertTrue(visitedLines.contains(-1), "Should contain line -1");
    }

    @Test
    void testTrackZeroLineNumber() {
        CoverageTracker.trackLineVisit(0);
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertEquals(1, visitedLines.size(), "Should track zero line number");
        assertTrue(visitedLines.contains(0), "Should contain line 0");
    }

    @Test
    void testTrackLargeLineNumber() {
        int largeLine = Integer.MAX_VALUE;
        CoverageTracker.trackLineVisit(largeLine);
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertEquals(1, visitedLines.size(), "Should track large line numbers");
        assertTrue(visitedLines.contains(largeLine), "Should contain large line number");
    }

    @Test
    void testReset() {
        // Track some lines first
        CoverageTracker.trackLineVisit(1);
        CoverageTracker.trackLineVisit(2);
        CoverageTracker.trackLineVisit(3);
        
        assertEquals(3, CoverageTracker.getVisitedLines().size(), "Should have 3 lines before reset");
        
        // Reset and verify
        CoverageTracker.reset();
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertTrue(visitedLines.isEmpty(), "Should be empty after reset");
        assertEquals(0, visitedLines.size(), "Size should be 0 after reset");
    }

    @Test
    void testResetMultipleTimes() {
        CoverageTracker.trackLineVisit(100);
        CoverageTracker.reset();
        CoverageTracker.reset();
        CoverageTracker.reset();
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertTrue(visitedLines.isEmpty(), "Should remain empty after multiple resets");
    }

    @Test
    void testGetVisitedLinesImmutable() {
        CoverageTracker.trackLineVisit(5);
        CoverageTracker.trackLineVisit(10);
        
        Set<Integer> visitedLines1 = CoverageTracker.getVisitedLines();
        Set<Integer> visitedLines2 = CoverageTracker.getVisitedLines();
        
        assertEquals(visitedLines1, visitedLines2, "Multiple calls should return equal sets");
        assertEquals(2, visitedLines1.size(), "Both sets should have same size");
        
        // Verify they contain the same elements
        assertTrue(visitedLines1.contains(5), "First set should contain line 5");
        assertTrue(visitedLines1.contains(10), "First set should contain line 10");
        assertTrue(visitedLines2.contains(5), "Second set should contain line 5");
        assertTrue(visitedLines2.contains(10), "Second set should contain line 10");
    }

    @Test
    void testTrackingAfterReset() {
        // Track some lines
        CoverageTracker.trackLineVisit(1);
        CoverageTracker.trackLineVisit(2);
        
        // Reset
        CoverageTracker.reset();
        
        // Track new lines
        CoverageTracker.trackLineVisit(10);
        CoverageTracker.trackLineVisit(20);
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertEquals(2, visitedLines.size(), "Should have 2 new lines after reset");
        assertTrue(visitedLines.contains(10), "Should contain line 10");
        assertTrue(visitedLines.contains(20), "Should contain line 20");
        assertFalse(visitedLines.contains(1), "Should not contain old line 1");
        assertFalse(visitedLines.contains(2), "Should not contain old line 2");
    }

    @Test
    void testConcurrentTracking() {
        // Test tracking multiple lines in quick succession
        for (int i = 1; i <= 100; i++) {
            CoverageTracker.trackLineVisit(i);
        }
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertEquals(100, visitedLines.size(), "Should have tracked all 100 lines");
        
        for (int i = 1; i <= 100; i++) {
            assertTrue(visitedLines.contains(i), "Should contain line " + i);
        }
    }

    @Test
    void testEmptyInitialState() {
        // Don't track any lines, just verify initial state
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        
        assertNotNull(visitedLines, "Visited lines should not be null");
        assertTrue(visitedLines.isEmpty(), "Should be empty initially");
        assertEquals(0, visitedLines.size(), "Size should be 0 initially");
    }

    @Test
    void testTrackingOrder() {
        // Track lines in non-sequential order
        CoverageTracker.trackLineVisit(50);
        CoverageTracker.trackLineVisit(10);
        CoverageTracker.trackLineVisit(30);
        CoverageTracker.trackLineVisit(20);
        CoverageTracker.trackLineVisit(40);
        
        Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
        assertEquals(5, visitedLines.size(), "Should have 5 unique lines");
        
        // Verify all lines are present regardless of tracking order
        assertTrue(visitedLines.contains(10), "Should contain line 10");
        assertTrue(visitedLines.contains(20), "Should contain line 20");
        assertTrue(visitedLines.contains(30), "Should contain line 30");
        assertTrue(visitedLines.contains(40), "Should contain line 40");
        assertTrue(visitedLines.contains(50), "Should contain line 50");
    }

    @Test
    void testStaticBehavior() {
        // Verify that the tracker behaves consistently across multiple test calls
        CoverageTracker.trackLineVisit(123);
        
        Set<Integer> lines1 = CoverageTracker.getVisitedLines();
        Set<Integer> lines2 = CoverageTracker.getVisitedLines();
        
        assertEquals(lines1.size(), lines2.size(), "Multiple static calls should return consistent results");
        assertTrue(lines1.contains(123), "First call should contain tracked line");
        assertTrue(lines2.contains(123), "Second call should contain tracked line");
    }
}
