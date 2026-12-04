package de.uni_passau.fim.se2.sa.slicing.output;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

class ExtractorTest {

    @Test
    void testExtractorClassExists() {
        // Verify the Extractor class exists and can be referenced
        assertDoesNotThrow(() -> {
            Class<?> extractorClass = Extractor.class;
            assertNotNull(extractorClass);
        });
    }

    @Test
    void testExtractorIsInterface() {
        Class<?> extractorClass = Extractor.class;
        assertTrue(extractorClass.isInterface());
    }

    @Test
    void testByteCodeExtractorExists() {
        Collection<Node> emptyNodes = Collections.emptySet();
        assertDoesNotThrow(() -> {
            ByteCodeExtractor extractor = new ByteCodeExtractor(emptyNodes);
            assertNotNull(extractor);
        });
    }

    @Test
    void testByteCodeExtractorIsExtractor() {
        Collection<Node> emptyNodes = Collections.emptySet();
        ByteCodeExtractor extractor = new ByteCodeExtractor(emptyNodes);
        assertTrue(extractor instanceof Extractor);
    }

    @Test
    void testXMLFileExtractorExists() {
        Collection<Node> emptyNodes = Collections.emptySet();
        assertDoesNotThrow(() -> {
            XMLFileExtractor extractor = new XMLFileExtractor(emptyNodes);
            assertNotNull(extractor);
        });
    }

    @Test
    void testXMLFileExtractorIsExtractor() {
        Collection<Node> emptyNodes = Collections.emptySet();
        XMLFileExtractor extractor = new XMLFileExtractor(emptyNodes);
        assertTrue(extractor instanceof Extractor);
    }

    @Test
    void testNodeSorterClassExists() {
        // NodeSorter is a utility class, just verify it exists
        assertDoesNotThrow(() -> {
            Class<?> sorterClass = NodeSorter.class;
            assertNotNull(sorterClass);
        });
    }

    @Test
    void testBasicExtractorsCanBeInstantiated() {
        Collection<Node> emptyNodes = Collections.emptySet();
        assertDoesNotThrow(() -> {
            new ByteCodeExtractor(emptyNodes);
            new XMLFileExtractor(emptyNodes);
        });
    }

    @Test
    void testExtractorImplementations() {
        Collection<Node> emptyNodes = Collections.emptySet();
        
        ByteCodeExtractor byteCodeExtractor = new ByteCodeExtractor(emptyNodes);
        XMLFileExtractor xmlFileExtractor = new XMLFileExtractor(emptyNodes);
        
        assertNotNull(byteCodeExtractor);
        assertNotNull(xmlFileExtractor);
    }

    @Test
    void testExtractorExtractMethod() {
        Collection<Node> emptyNodes = Collections.emptySet();
        
        ByteCodeExtractor byteCodeExtractor = new ByteCodeExtractor(emptyNodes);
        XMLFileExtractor xmlFileExtractor = new XMLFileExtractor(emptyNodes);
        
        // Test that extract methods can be called
        assertDoesNotThrow(() -> {
            String result1 = byteCodeExtractor.extract();
            String result2 = xmlFileExtractor.extract();
            assertNotNull(result1);
            assertNotNull(result2);
        });
    }

    @Test
    void testByteCodeExtractorWithNullNodes() {
        // Null nodes may cause exceptions - test that behavior is consistent
        assertThrows(NullPointerException.class, () -> {
            ByteCodeExtractor extractor = new ByteCodeExtractor(null);
            extractor.extract();
        });
    }

    @Test
    void testXMLFileExtractorWithNullNodes() {
        // Null nodes may cause exceptions - test that behavior is consistent
        assertThrows(NullPointerException.class, () -> {
            XMLFileExtractor extractor = new XMLFileExtractor(null);
            extractor.extract();
        });
    }

    @Test
    void testSourceLineExtractorClassExists() {
        // Just verify the class exists without trying to instantiate it
        // due to complex constructor requirements
        assertDoesNotThrow(() -> {
            Class<?> extractorClass = SourceLineExtractor.class;
            assertNotNull(extractorClass);
            assertTrue(Extractor.class.isAssignableFrom(extractorClass));
        });
    }
}
