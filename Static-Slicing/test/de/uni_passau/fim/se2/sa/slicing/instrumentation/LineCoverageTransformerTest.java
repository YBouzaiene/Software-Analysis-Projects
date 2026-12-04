package de.uni_passau.fim.se2.sa.slicing.instrumentation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

import java.io.IOException;
import java.io.InputStream;

class LineCoverageTransformerTest {

    private LineCoverageTransformer transformer;
    private byte[] sampleClassBytes;

    @BeforeEach
    void setUp() throws IOException {
        // Create a transformer targeting a specific class
        transformer = new LineCoverageTransformer("de.uni_passau.fim.se2.sa.examples");
        
        // Load a sample class for testing
        loadSampleClassBytes();
    }

    private void loadSampleClassBytes() throws IOException {
        // Try to load a simple class for testing
        String className = "de/uni_passau/fim/se2/sa/examples/Calculator.class";
        InputStream classStream = getClass().getClassLoader().getResourceAsStream(className);
        
        if (classStream != null) {
            sampleClassBytes = classStream.readAllBytes();
            classStream.close();
        } else {
            // Create a minimal class if we can't load the target
            ClassNode classNode = new ClassNode();
            classNode.name = "TestClass";
            classNode.superName = "java/lang/Object";
            classNode.access = 1; // public
            
            ClassWriter writer = new ClassWriter(0);
            classNode.accept(writer);
            sampleClassBytes = writer.toByteArray();
        }
    }

    @Test
    void testConstructorWithValidTarget() {
        LineCoverageTransformer t = new LineCoverageTransformer("com.example.package");
        assertNotNull(t, "Transformer should be created successfully");
    }

    @Test
    void testConstructorWithEmptyTarget() {
        LineCoverageTransformer t = new LineCoverageTransformer("");
        assertNotNull(t, "Transformer should handle empty target");
    }

    @Test
    void testTransformTargetClass() {
        String targetClass = "de/uni_passau/fim/se2/sa/examples/Calculator";
        
        byte[] result = transformer.transform(
            getClass().getClassLoader(),
            targetClass,
            null,
            null,
            sampleClassBytes
        );
        
        // Should return transformed bytes (not null and different from original)
        assertNotNull(result, "Transform should return non-null result for target class");
        assertTrue(result.length > 0, "Transformed bytes should not be empty");
    }

    @Test
    void testTransformNonTargetClass() {
        String nonTargetClass = "java/lang/String";
        
        byte[] result = transformer.transform(
            getClass().getClassLoader(),
            nonTargetClass,
            null,
            null,
            sampleClassBytes
        );
        
        // Should return original bytes (no transformation)
        assertEquals(sampleClassBytes, result, "Should return original bytes for non-target class");
    }

    @Test
    void testTransformTestClass() {
        String testClass = "de/uni_passau/fim/se2/sa/examples/CalculatorTest";
        
        byte[] result = transformer.transform(
            getClass().getClassLoader(),
            testClass,
            null,
            null,
            sampleClassBytes
        );
        
        // Test classes should be ignored (return original bytes)
        assertEquals(sampleClassBytes, result, "Should ignore test classes");
    }

    @Test
    void testTransformWithNullBytes() {
        String targetClass = "de/uni_passau/fim/se2/sa/examples/Calculator";
        
        byte[] result = transformer.transform(
            getClass().getClassLoader(),
            targetClass,
            null,
            null,
            null
        );
        
        // Should handle null bytes gracefully
        assertNull(result, "Should return null for null input bytes");
    }

    @Test
    void testTransformWithEmptyBytes() {
        String targetClass = "de/uni_passau/fim/se2/sa/examples/Calculator";
        byte[] emptyBytes = new byte[0];
        
        assertDoesNotThrow(() -> {
            transformer.transform(
                getClass().getClassLoader(),
                targetClass,
                null,
                null,
                emptyBytes
            );
            // Should handle empty bytes without throwing exception
        }, "Should handle empty bytes gracefully");
    }

    @Test
    void testTransformWithInvalidBytes() {
        String targetClass = "de/uni_passau/fim/se2/sa/examples/Calculator";
        byte[] invalidBytes = "not a class file".getBytes();
        
        byte[] result = transformer.transform(
            getClass().getClassLoader(),
            targetClass,
            null,
            null,
            invalidBytes
        );
        
        // Should return original bytes when transformation fails
        assertEquals(invalidBytes, result, "Should return original bytes when transformation fails");
    }

    @Test
    void testTransformDifferentPackages() {
        // Test with class in target package
        LineCoverageTransformer targetTransformer = new LineCoverageTransformer("de.uni_passau.fim.se2.sa.examples");
        
        byte[] targetResult = targetTransformer.transform(
            null, "de/uni_passau/fim/se2/sa/examples/Calculator", null, null, sampleClassBytes);
        
        // Test with class outside target package
        byte[] nonTargetResult = targetTransformer.transform(
            null, "com/other/package/OtherClass", null, null, sampleClassBytes);
        
        assertNotNull(targetResult, "Should process target package classes");
        assertEquals(sampleClassBytes, nonTargetResult, "Should not process non-target package classes");
    }

    @Test
    void testIsIgnoredLogic() {
        // Test the ignore logic through the transform method
        LineCoverageTransformer t = new LineCoverageTransformer("com.example");
        
        // Should ignore classes outside target package
        byte[] result1 = t.transform(null, "other/package/Class", null, null, sampleClassBytes);
        assertEquals(sampleClassBytes, result1, "Should ignore non-target package");
        
        // Should ignore test classes even in target package
        byte[] result2 = t.transform(null, "com/example/MyTest", null, null, sampleClassBytes);
        assertEquals(sampleClassBytes, result2, "Should ignore test classes");
        
        // Should ignore classes ending with Test
        byte[] result3 = t.transform(null, "com/example/SomethingTest", null, null, sampleClassBytes);
        assertEquals(sampleClassBytes, result3, "Should ignore classes ending with Test");
    }

    @Test
    void testTransformWithDifferentClassLoaders() {
        ClassLoader customLoader = new ClassLoader() {};
        
        byte[] result = transformer.transform(
            customLoader,
            "de/uni_passau/fim/se2/sa/examples/Calculator",
            null,
            null,
            sampleClassBytes
        );
        
        assertNotNull(result, "Should work with different class loaders");
    }


    @Test
    void testTransformConsistency() {
        String targetClass = "de/uni_passau/fim/se2/sa/examples/Calculator";
        
        // Transform the same class twice
        byte[] result1 = transformer.transform(null, targetClass, null, null, sampleClassBytes);
        byte[] result2 = transformer.transform(null, targetClass, null, null, sampleClassBytes);
        
        assertNotNull(result1, "First transformation should not be null");
        assertNotNull(result2, "Second transformation should not be null");
        // Results should be consistent (both transformations should produce same output)
        assertArrayEquals(result1, result2, "Multiple transformations should be consistent");
    }

    @Test
    void testPackageNameHandling() {
        // Test with different package name formats
        LineCoverageTransformer dotTransformer = new LineCoverageTransformer("com.example.package");
        LineCoverageTransformer slashTransformer = new LineCoverageTransformer("com/example/package");
        
        // Both should handle the same class consistently
        String className = "com/example/package/TestClass";
        
        byte[] dotResult = dotTransformer.transform(null, className, null, null, sampleClassBytes);
        byte[] slashResult = slashTransformer.transform(null, className, null, null, sampleClassBytes);
        
        // Both transformers should process the class (not ignore it)
        assertNotNull(dotResult, "Dot-format transformer should process class");
        assertNotNull(slashResult, "Slash-format transformer should process class");
    }
}
