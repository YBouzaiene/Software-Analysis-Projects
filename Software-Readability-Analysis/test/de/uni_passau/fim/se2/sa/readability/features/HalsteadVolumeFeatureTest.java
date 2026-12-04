package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HalsteadVolumeFeatureTest {

    private HalsteadVolumeFeature feature;

    @BeforeEach
    void setUp() {
        feature = new HalsteadVolumeFeature();
    }

    @Test
    void testEmptyMethod() {
        String code = "public void empty() {}";
        assertEquals(0.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testComplexMethod() {
        String code = 
            "public int complex(int a, int b) {" +
            "   int sum = 0;" +
            "   for(int i = 0; i < a; i++) {" +
            "       sum += b;" +
            "   }" +
            "   return sum;" +
            "}";
        assertTrue(feature.computeMetric(code) > 0.0);
    }

    @Test
    void testMethodWithOperators() {
        String code = 
            "public boolean test(int x) {" +
            "   return x > 0 && x < 10 || x == 5;" +
            "}";
        assertTrue(feature.computeMetric(code) > 0.0);
    }

    @Test
    void testInvalidCode() {
        String invalidCode = "this is not valid java";
        assertEquals(0.0, feature.computeMetric(invalidCode), 0.01);
    }

    @Test
    void testNullInput() {
        assertEquals(0.0, feature.computeMetric(null), 0.01);
    }

    @Test
    void testEmptyString() {
        assertEquals(0.0, feature.computeMetric(""), 0.01);
    }

    @Test
    void testMethodWithNoOperandsOrOperators() {
        String code = "public void noOps() { }";
        assertEquals(0.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testIdentifier() {
        assertEquals("HalsteadVolume", feature.getIdentifier());
    }

    @Test
    void testMethodWithDuplicateOperatorsAndOperands() {
        String code = 
            "public void duplicates() {" +
            "   int x = 5;" +
            "   int y = 5;" +  // duplicate literal
            "   x = x + x;" +  // duplicate variable
            "}";
        // Should count duplicates in N but not in n
        double volume = feature.computeMetric(code);
        assertTrue(volume > 0.0);
    }

    @Test
    void testComplexExpressions() {
        String code = 
            "public int math() {" +
            "   return (1 + 2) * 3 / 4 % 5;" +
            "}";
        // Multiple operators in one expression
        assertTrue(feature.computeMetric(code) > 0.0);
    }

    @Test
    void testZeroProgramLength() {
        // Only method declaration, no operators or operands in body
        String code = "public void empty() {}";
        assertEquals(0.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testZeroVocabulary() {
        // Method with no unique operators/operands
        String code = "public void noUnique() { ; ; ; }";  // Multiple semicolons but no unique tokens
        assertEquals(0.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testBothZero() {
        // Empty method body
        String code = "public void bothZero() {     }";  // Extra spaces to test whitespace handling
        assertEquals(0.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testNonZeroValues() {
        // Method with both N and n > 0
        String code = "public void nonZero() { int x = 1; }";
        assertTrue(feature.computeMetric(code) > 0.0);
    }

    @Test
    void testCommentOnlyMethod() {
        // Method with only comments
        String code = 
            "public void comments() {\n" +
            "    // This is a comment\n" +
            "    /* Another comment */\n" +
            "}";
        assertEquals(0.0, feature.computeMetric(code), 0.01);
    }
}
