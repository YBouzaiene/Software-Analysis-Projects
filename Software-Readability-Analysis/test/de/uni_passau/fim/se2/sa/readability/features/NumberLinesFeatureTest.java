package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NumberLinesFeatureTest {

    private NumberLinesFeature feature;

    @BeforeEach
    void setUp() {
        feature = new NumberLinesFeature();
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
    void testSingleLine() {
        String code = "public class Test {}";
        assertEquals(1.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testMultipleLines() {
        String code = "public class Test {\n" +
                     "    private int x;\n" +
                     "    public void method() {}\n" +
                     "}";
        assertEquals(4.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testWithComments() {
        String code = "// This is a comment\n" +
                     "public class Test {\n" +
                     "    /* Multi-line\n" +
                     "       comment */\n" +
                     "    private int x;\n" +
                     "}";
        assertEquals(6.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testWithBlankLines() {
        String code = "public class Test {\n" +
                     "\n" +
                     "    private int x;\n" +
                     "\n" +
                     "}";
        assertEquals(5.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testDifferentLineEndings() {
        String code = "line1\r\nline2\rline3\nline4";
        assertEquals(4.0, feature.computeMetric(code), 0.01);
    }

    @Test
    void testGetIdentifier() {
        assertEquals("NumberLines", feature.getIdentifier());
    }
}
