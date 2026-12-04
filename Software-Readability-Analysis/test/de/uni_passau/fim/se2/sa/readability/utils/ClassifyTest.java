package de.uni_passau.fim.se2.sa.readability.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import weka.core.Instances;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ClassifyTest {

    @TempDir
    Path tempDir;
    
    private File csvFile;

    @BeforeEach
    void setUp() throws IOException {
        // Create a sample CSV file with proper WEKA format
        csvFile = new File(tempDir.toFile(), "test_data.csv");
        String csvContent = 
            "File,NumberLines,TokenEntropy,HalsteadVolume,CyclomaticComplexity,Truth\n" +
            "1.jsnp,10,2.5,45.2,3,Y\n" +
            "2.jsnp,5,1.8,23.1,1,N\n" +
            "3.jsnp,15,3.2,67.8,5,Y\n" +
            "4.jsnp,8,2.1,34.5,2,N\n" +
            "5.jsnp,12,2.8,52.3,4,Y\n" +
            "6.jsnp,6,1.5,28.7,1,N\n" +
            "7.jsnp,18,3.5,75.2,6,Y\n" +
            "8.jsnp,9,2.2,38.9,2,N\n" +
            "9.jsnp,13,2.9,58.6,4,Y\n" +
            "10.jsnp,7,1.9,31.4,2,N";
        Files.writeString(csvFile.toPath(), csvContent);
    }

     @Test
    void testLoadDatasetWithInvalidFile() {
        File nonExistentFile = new File("nonexistent.csv");
        assertThrows(IOException.class, () -> Classify.loadDataset(nonExistentFile));
    }
    @Test
    void testLoadDatasetWithUnreadableFile() throws IOException {
        File unreadableFile = new File(tempDir.toFile(), "unreadable.csv");
        Files.writeString(unreadableFile.toPath(), "File,NumberLines,TokenEntropy,HalsteadVolume,CyclomaticComplexity,Truth\n");
        boolean changed = unreadableFile.setReadable(false);
        try {
            if (changed) {
                assertThrows(IOException.class, () -> Classify.loadDataset(unreadableFile));
            }
        } finally {
            unreadableFile.setReadable(true); // Restore for cleanup
        }
    }
    @Test
    void testLoadDataset() throws IOException {
        Instances dataset = Classify.loadDataset(csvFile);
        assertNotNull(dataset, "Dataset should not be null.");
        
        // Verify number of attributes based on the CSV header
        // File,NumberLines,TokenEntropy,HalsteadVolume,CyclomaticComplexity,Truth -> 6 attributes
        assertEquals(6, dataset.numAttributes(), "Dataset should have 6 attributes.");
        
        // This assertion directly verifies the result of line 33:
        // dataset.setClassIndex(dataset.numAttributes() - 1);
        // So, classIndex should be 6 - 1 = 5.
        assertEquals(5, dataset.classIndex(), "Class index should be set to the last attribute (5).");
        
        // Optionally, verify the name of the class attribute
        assertEquals("Truth", dataset.classAttribute().name(), "Class attribute name should be 'Truth'.");
    }

   

    @Test
    void testLoadDatasetWithEmptyFile() throws IOException {
        File emptyFile = new File(tempDir.toFile(), "empty.csv");
        Files.writeString(emptyFile.toPath(), "");
        assertThrows(IOException.class, () -> Classify.loadDataset(emptyFile));
    }

    @Test
    void testLoadDatasetWithHeaderOnly() throws IOException {
        File headerOnlyFile = new File(tempDir.toFile(), "header_only.csv");
        Files.writeString(headerOnlyFile.toPath(), "File,NumberLines,TokenEntropy,HalsteadVolume,CyclomaticComplexity,Truth\n");
        Instances dataset = Classify.loadDataset(headerOnlyFile);
        assertNotNull(dataset);
        assertEquals(0, dataset.numInstances());
        assertEquals(6, dataset.numAttributes());
        assertEquals(5, dataset.classIndex());
    }

    @Test
    void testLoadDatasetWithSingleRow() throws IOException {
        File singleRowFile = new File(tempDir.toFile(), "single_row.csv");
        String content = "File,NumberLines,TokenEntropy,HalsteadVolume,CyclomaticComplexity,Truth\n" +
                         "single.jsnp,1,1.0,10.0,1,Y";
        Files.writeString(singleRowFile.toPath(), content);
        Instances dataset = Classify.loadDataset(singleRowFile);
        assertNotNull(dataset);
        assertEquals(1, dataset.numInstances());
        assertEquals(6, dataset.numAttributes());
        assertEquals(5, dataset.classIndex());
        assertEquals("Truth", dataset.classAttribute().name());
    }

    @Test
    void testLoadDatasetWithNoTruthColumn() throws IOException {
        File noTruthFile = new File(tempDir.toFile(), "no_truth.csv");
        String content = "File,NumberLines,TokenEntropy,HalsteadVolume,CyclomaticComplexity\n" +
                         "a.jsnp,1,1.0,10.0,1";
        Files.writeString(noTruthFile.toPath(), content);
        Instances dataset = Classify.loadDataset(noTruthFile);
        assertNotNull(dataset);
        assertEquals(5, dataset.numAttributes());
        assertEquals(4, dataset.classIndex());
    }

    @Test
    void testTrainAndEvaluate() throws Exception {
        Instances dataset = Classify.loadDataset(csvFile);
        var evaluation = Classify.trainAndEvaluate(dataset);
        assertNotNull(evaluation);
        assertTrue(evaluation.numInstances() > 0);
    }

    @Test
    void testTrainAndEvaluateWithEmptyDataset() throws IOException {
        File emptyFile = new File(tempDir.toFile(), "empty.csv");
        Files.writeString(emptyFile.toPath(), "File,NumberLines,TokenEntropy,HalsteadVolume,CyclomaticComplexity,Truth\n");
        Instances dataset = Classify.loadDataset(emptyFile);
        assertNotNull(dataset);
        assertEquals(0, dataset.numInstances());
        assertThrows(Exception.class, () -> Classify.trainAndEvaluate(dataset));
    }

    @Test
    void testTrainAndEvaluateWithSingleInstance() throws IOException {
        File singleRowFile = new File(tempDir.toFile(), "single_instance.csv");
        String content = "File,NumberLines,TokenEntropy,HalsteadVolume,CyclomaticComplexity,Truth\n" +
                         "single.jsnp,1,1.0,10.0,1,Y";
        Files.writeString(singleRowFile.toPath(), content);
        Instances dataset = Classify.loadDataset(singleRowFile);
        assertNotNull(dataset);
        assertEquals(1, dataset.numInstances());
        assertThrows(Exception.class, () -> Classify.trainAndEvaluate(dataset));
    }

    @Test
    void testTrainAndEvaluateWithNoClassAttributeSet() throws IOException {
        Instances dataset = Classify.loadDataset(csvFile);
        dataset.setClassIndex(-1); // Unset class attribute
        assertThrows(Exception.class, () -> Classify.trainAndEvaluate(dataset));
    }
}
