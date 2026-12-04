package de.uni_passau.fim.se2.sa.slicing;

import de.uni_passau.fim.se2.sa.slicing.graph.ProgramDependenceGraph;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SlicerUtilTest {

    @Test
    void testExecuteTestWithValidParameters() {
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("Calculator", "CalculatorTest");
        });
    }

    @Test
    void testExecuteTestWithNullClassName() {
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest(null, "CalculatorTest");
        });
    }

    @Test
    void testExecuteTestWithNullTestCase() {
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("Calculator", null);
        });
    }

    @Test
    void testExecuteTestWithBothNullParameters() {
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest(null, null);
        });
    }

    @Test
    void testExecuteTestWithEmptyStrings() {
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("", "");
        });
    }

    @Test
    void testSimplifyWithNullPDG() {
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.simplify(null);
        });
    }

    @Test
    void testExecuteTestExceptionConsistency() {
        // Test that same parameters produce same exception type
        Exception e1 = assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("TestClass", "TestMethod");
        });
        Exception e2 = assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("TestClass", "TestMethod");
        });
        assertEquals(e1.getClass(), e2.getClass());
        assertEquals(e1.getMessage(), e2.getMessage());
    }

    @Test
    void testSimplifyExceptionConsistency() {
        // Test that same parameters produce same exception type
        Exception e1 = assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.simplify(null);
        });
        Exception e2 = assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.simplify(null);
        });
        assertEquals(e1.getClass(), e2.getClass());
        assertEquals(e1.getMessage(), e2.getMessage());
    }

    @Test
    void testParameterValidation() {
        // Test various parameter combinations
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("   ", "test");
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("test", "   ");
        });
    }

    @Test
    void testMethodSignatures() {
        // Verify the expected method signatures exist
        assertDoesNotThrow(() -> {
            SlicerUtil.class.getDeclaredMethod("executeTest", String.class, String.class);
            SlicerUtil.class.getDeclaredMethod("simplify", ProgramDependenceGraph.class);
        });
    }

    @Test
    void testExecuteTestExceptionMessage() {
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("Calculator", "CalculatorTest");
        });
        assertEquals("Execution of test method missing", exception.getMessage());
    }

    @Test
    void testSimplifyExceptionMessage() {
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.simplify(null);
        });
        assertEquals("Simplification of PDG not implemented", exception.getMessage());
    }

    @Test
    void testExecuteTestWithSpecialCharacters() {
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("Class$Inner", "test$method");
        });
    }

    @Test
    void testExecuteTestWithUnicodeCharacters() {
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest("Test🚀Class", "test🔥method");
        });
    }

    @Test
    void testExecuteTestWithVeryLongStrings() {
        String longClassName = "a".repeat(10000);
        String longTestName = "b".repeat(10000);
        assertThrows(UnsupportedOperationException.class, () -> {
            SlicerUtil.executeTest(longClassName, longTestName);
        });
    }
}
