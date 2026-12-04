package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.FeatureMetric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class PreprocessTest {

    @TempDir
    Path tempDir;
    
    private StringBuilder csv;
    private List<FeatureMetric> metrics;

    @BeforeEach
    void setUp() {
        // Force English locale for consistent decimal formatting
        Locale.setDefault(Locale.ENGLISH);
        
        csv = new StringBuilder();
        metrics = Arrays.asList(
            new TestFeatureMetric("Lines", 10.0),
            new TestFeatureMetric("Complexity", 5.5)
        );
    }

    private static class TestFeatureMetric extends FeatureMetric {
        private final String id;
        private final double value;
        private boolean shouldThrowException = false;

        public TestFeatureMetric(String id, double value) {
            this.id = id;
            this.value = value;
        }

        public void setShouldThrowException(boolean shouldThrow) {
            this.shouldThrowException = shouldThrow;
        }

        @Override
        public double computeMetric(String codeSnippet) {
            if (shouldThrowException) {
                throw new IndexOutOfBoundsException("Test exception");
            }
            return value;
        }

        @Override
        public String getIdentifier() {
            return id;
        }
    }

    private File createTruthFile(String content) throws IOException {
        File file = new File(tempDir.toFile(), "truth.csv");
        Files.writeString(file.toPath(), content);
        return file;
    }

    private void createSnippet(String name, String content) throws IOException {
        File snippetFile = new File(tempDir.toFile(), name);
        Files.writeString(snippetFile.toPath(), content);
    }

    @Test
    void testBasicFunctionality() throws IOException {
        // Create truth file
        File truth = createTruthFile("Rater,Snippet1,Snippet2\nEval1,4.0,2.0\nMean,4.0,2.0\n");
        
        // Create snippets
        createSnippet("1.jsnp", "public void test1() {}");
        createSnippet("2.jsnp", "public void test2() {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        String output = csv.toString();
        String[] lines = output.split("\n");
        assertEquals(2, lines.length);
        
        // Fix: Use dots as decimal separators (matching actual output)
        assertEquals("1.jsnp,10.00,5.50,Y", lines[0]);
        assertEquals("2.jsnp,10.00,5.50,N", lines[1]);
    }

    @Test
    void testThresholdBoundary() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,3.6\n");
        createSnippet("1.jsnp", "public void test() {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        assertTrue(csv.toString().contains(",Y\n"));
    }

    @Test
    void testBelowThreshold() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,3.59\n");
        createSnippet("1.jsnp", "public void test() {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        assertTrue(csv.toString().contains(",N\n"));
    }

    @Test
    void testAboveThreshold() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,3.61\n");
        createSnippet("1.jsnp", "public void test() {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        assertTrue(csv.toString().contains(",Y\n"));
    }

    @Test
    void testNullSnippetFiles() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,4.0\n");
        Path nonExistentDir = tempDir.resolve("nonexistent");
        
        assertDoesNotThrow(() -> Preprocess.collectCSVBody(nonExistentDir, truth, csv, metrics));
        assertEquals("", csv.toString());
    }

    @Test
    void testEmptyMetricsList() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,4.0\n");
        createSnippet("1.jsnp", "public void test() {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, Collections.emptyList());
        
        assertEquals("1.jsnp,Y\n", csv.toString());
    }

    @Test
    void testMetricThrowsIndexOutOfBoundsException() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,4.0\n");
        createSnippet("1.jsnp", "public void test() {}");
        
        TestFeatureMetric faultyMetric = new TestFeatureMetric("Faulty", 0.0);
        faultyMetric.setShouldThrowException(true);
        List<FeatureMetric> faultyMetrics = Arrays.asList(faultyMetric);
        
        Preprocess.collectCSVBody(tempDir, truth, csv, faultyMetrics);
        
        // Fix: Use dots as decimal separators
        assertEquals("1.jsnp,0.00,Y\n", csv.toString());
    }

    @Test
    void testMissingSnippetInTruthFile() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,4.0\n");
        createSnippet("1.jsnp", "public void test1() {}");
        createSnippet("999.jsnp", "public void testMissing() {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        String output = csv.toString();
        // Fix: Use dots as decimal separators
        assertTrue(output.contains("1.jsnp,10.00,5.50,Y"));
        assertTrue(output.contains("999.jsnp,10.00,5.50,N"));
    }

    @Test
    void testNumericalSorting() throws IOException {
        File truth = createTruthFile("Rater,Snippet1,Snippet2,Snippet10\nMean,4.0,3.0,4.5\n");
        
        createSnippet("10.jsnp", "class Test10 {}");
        createSnippet("2.jsnp", "class Test2 {}");
        createSnippet("1.jsnp", "class Test1 {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        String[] lines = csv.toString().split("\n");
        assertTrue(lines[0].startsWith("1.jsnp"));
        assertTrue(lines[1].startsWith("2.jsnp"));
        assertTrue(lines[2].startsWith("10.jsnp"));
    }

    @Test
    void testNonNumericFilenames() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,4.0\n");
        
        createSnippet("1.jsnp", "class Test1 {}");
        createSnippet("abc.jsnp", "class TestAbc {}");
        createSnippet("xyz.jsnp", "class TestXyz {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        String[] lines = csv.toString().split("\n");
        assertTrue(lines[0].startsWith("1.jsnp"));
        assertEquals(3, lines.length);
    }

    @Test
    void testTruthFileWithoutMeanRow() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nEval1,4.0\nEval2,3.0\n");
        createSnippet("1.jsnp", "public void test() {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        assertTrue(csv.toString().contains(",N\n"));
    }

    @Test
    void testTruthFileOnlyHeader() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\n");
        createSnippet("1.jsnp", "public void test() {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        assertTrue(csv.toString().contains(",N\n"));
    }

    @Test
    void testMultipleMetricsWithException() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,4.0\n");
        createSnippet("1.jsnp", "public void test() {}");
        
        TestFeatureMetric goodMetric = new TestFeatureMetric("Good", 15.5);
        TestFeatureMetric badMetric = new TestFeatureMetric("Bad", 0.0);
        badMetric.setShouldThrowException(true);
        TestFeatureMetric anotherGoodMetric = new TestFeatureMetric("AnotherGood", 7.3);
        
        List<FeatureMetric> mixedMetrics = Arrays.asList(goodMetric, badMetric, anotherGoodMetric);
        
        Preprocess.collectCSVBody(tempDir, truth, csv, mixedMetrics);
        
        // Fix: Use dots as decimal separators
        assertEquals("1.jsnp,15.50,0.00,7.30,Y\n", csv.toString());
    }

    @Test
    void testPrecisionFormatting() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,4.0\n");
        createSnippet("1.jsnp", "public void test() {}");
        
        TestFeatureMetric precisionMetric = new TestFeatureMetric("Precise", 123.456789);
        
        Preprocess.collectCSVBody(tempDir, truth, csv, Arrays.asList(precisionMetric));
        
        // Fix: Use dots as decimal separators
        assertTrue(csv.toString().contains("123.46"));
    }

    @Test
    void testComplexTruthFileStructure() throws IOException {
        File truth = createTruthFile(
            "Rater,Snippet1,Snippet2,Snippet3\n" +
            "Eval1,4,3,5\n" +
            "Eval2,3,4,4\n" +
            "Mean,3.5,3.5,4.5\n" +
            "StdDev,0.5,0.5,0.5\n"
        );
        
        createSnippet("1.jsnp", "class Test1 {}");
        createSnippet("2.jsnp", "class Test2 {}");
        createSnippet("3.jsnp", "class Test3 {}");
        
        Preprocess.collectCSVBody(tempDir, truth, csv, metrics);
        
        String output = csv.toString();
        // Fix: Use dots as decimal separators
        assertTrue(output.contains("1.jsnp,10.00,5.50,N"));
        assertTrue(output.contains("2.jsnp,10.00,5.50,N"));
        assertTrue(output.contains("3.jsnp,10.00,5.50,Y"));
    }

    @Test
    void testRegularFileInsteadOfDirectory() throws IOException {
        File truth = createTruthFile("Rater,Snippet1\nMean,4.0\n");
        
        File regularFile = new File(tempDir.toFile(), "notadirectory.txt");
        Files.writeString(regularFile.toPath(), "this is a file");
        
        Preprocess.collectCSVBody(regularFile.toPath(), truth, csv, metrics);
        
        assertEquals("", csv.toString());
    }
}
