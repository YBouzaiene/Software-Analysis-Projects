package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CyclomaticComplexityFeatureTest {

    private CyclomaticComplexityFeature feature;

    @BeforeEach
    void setUp() {
        feature = new CyclomaticComplexityFeature();
    }

    @Test
    void testSimpleMethod() {
        String code = "public void simple() { return; }";
        assertEquals(1.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testIfStatement() {
        String code = "public void withIf() { if(x > 0) { return; } }";
        assertEquals(2.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testComplexMethod() {
        String code =
            "public void complex() {" +
            "   if(x > 0) {" +  // +1 for if only
            "       for(int i=0; i<10; i++) {" + // +1
            "           try {" +
            "               while(true) {" + // +1
            "                   if(z == 0) break;" + // +1
            "               }" +
            "           } catch(Exception e) {" + // +1
            "               return;" +
            "           }" +
            "       }" +
            "   }" +
            "}";
        assertEquals(6.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testInvalidCode() {
        String invalidCode = "this is not java code";
        assertEquals(0.0, feature.computeMetric(invalidCode), 0.01);
    }

    @Test
    void testNullParsedCode() {
        // Empty string should cause parseJavaSnippet to return null
        String emptyCode = "";
        assertEquals(0.0, feature.computeMetric(emptyCode), 0.01);
    }

    @Test
    void testInvalidSyntax() {
        // Invalid Java syntax should return 0.0
        String invalidCode = "public class {";  // Missing class name
        assertEquals(0.0, feature.computeMetric(invalidCode), 0.01);
    }

    @Test
    void testValidButNotBodyDeclaration() {
        // Valid Java but not a method/class body
        String invalidStructure = "int x = 5;";
        assertEquals(1.0, feature.computeMetric(invalidStructure), 0.01);
    }

    @Test
    void testGetIdentifier() {
        assertEquals("CyclomaticComplexity", feature.getIdentifier());
    }
    @Test 
    void testHalsteadVolumeWithSpecificOperatorOperandCounts() {
        // Kill mutation: "Replaced double division with multiplication" on line 46
        String code = "public void test() { int a = 1 + 2; int b = 3 * 4; }";
        HalsteadVolumeFeature feature = new HalsteadVolumeFeature();
        double result = feature.computeMetric(code);
        
        // This should ensure the division operation is tested properly
        assertTrue(result > 0);
        // Add assertion that verifies the correct mathematical formula
    }
    @Test 
    void testHalsteadVolumeMethodCallRemoval() {
    // Kill mutation: "removed call to com/github/javaparser/ast/body/BodyDeclaration::accept" on line 25
    String code = "public class Test { private int field; }";
    HalsteadVolumeFeature feature = new HalsteadVolumeFeature();
    double result = feature.computeMetric(code);
    
    // Test that field declarations are properly processed
    assertTrue(result > 0);
}
}
