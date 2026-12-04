package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TokenEntropyFeatureTest {

    private TokenEntropyFeature feature;

    @BeforeEach
    void setUp() {
        feature = new TokenEntropyFeature();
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
    void testSingleToken() {
        String code = "x";
        // With one token, entropy should be 0
        assertEquals(0.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testRepeatedTokens() {
        String code = "int x = x + x;";
        // 'x' appears multiple times, should have lower entropy
        double entropy = feature.computeMetric(code);
        assertTrue(entropy > 0.0);
        assertTrue(entropy < 3.0);  // Upper bound for this simple case
    }

    @Test
    void testUniqueTokens() {
        String code = "int a = b + c;";
        // All tokens are unique, should have maximum entropy
        double entropy = feature.computeMetric(code);
        assertTrue(entropy > 0.0);
    }

    @Test
    void testComplexMethod() {
        String code = 
            "public void test() {\n" +
            "    int sum = 0;\n" +
            "    for(int i = 0; i < 10; i++) {\n" +
            "        sum += i;\n" +
            "    }\n" +
            "}";
        double entropy = feature.computeMetric(code);
        assertTrue(entropy > 0.0);
    }

    @Test
    void testInvalidCode() {
        String invalidCode = "this is not valid java";
        assertEquals(0.0, feature.computeMetric(invalidCode), 0.01);
    }

    @Test
    void testWithComments() {
        String code = 
            "// This is a comment\n" +
            "int x = 5; /* another comment */";
        double entropy = feature.computeMetric(code);
        assertTrue(entropy > 0.0);
    }

    @Test
    void testWithWhitespace() {
        String code = "int   x    =    5   ;";  // Multiple spaces
        double entropy = feature.computeMetric(code);
        assertTrue(entropy > 0.0);
    }

    @Test
    void testGetIdentifier() {
        assertEquals("TokenEntropy", feature.getIdentifier());
    }
    @Test
    void testTokenEntropyMathOperations() {
    String code = "public void test() { String a = \"test\"; String b = \"another\"; }";
    TokenEntropyFeature feature = new TokenEntropyFeature();
    double result = feature.computeMetric(code);
    assertTrue(result > 0);
    }


}
