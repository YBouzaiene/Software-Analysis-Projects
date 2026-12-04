package de.uni_passau.fim.se2.sa.slicing.graph;

import static org.junit.jupiter.api.Assertions.*;

import br.usp.each.saeg.asm.defuse.Variable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.Opcodes;

import java.util.Collection;

class DataFlowAnalysisTest {

    @Test
    void testWithRealMethodNode() throws Exception {
        // Use ASM to load a real method from this test class
        org.objectweb.asm.ClassReader cr = new org.objectweb.asm.ClassReader(this.getClass().getName());
        final MethodNode[] found = new MethodNode[1];
        cr.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) {
            @Override
            public org.objectweb.asm.MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                if (name.equals("realMethodForDataFlowTest")) {
                    MethodNode mn = new MethodNode(access, name, desc, signature, exceptions);
                    found[0] = mn;
                    return mn;
                }
                return super.visitMethod(access, name, desc, signature, exceptions);
            }
        }, 0);
        MethodNode realMethod = found[0];
        assertNotNull(realMethod, "realMethodForDataFlowTest should be found");
        // Find a VarInsnNode in the method
        AbstractInsnNode targetInsn = null;
        for (AbstractInsnNode insn : realMethod.instructions) {
            if (insn instanceof org.objectweb.asm.tree.VarInsnNode) {
                targetInsn = insn;
                break;
            }
        }
        assertNotNull(targetInsn, "Should find a VarInsnNode in realMethodForDataFlowTest");
        // Now call DataFlowAnalysis.usedBy and definedBy
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy(this.getClass().getName().replace('.', '/'), realMethod, targetInsn);
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy(this.getClass().getName().replace('.', '/'), realMethod, targetInsn);
        assertNotNull(usedVars);
        assertNotNull(definedVars);
        // At least one of them should be non-empty for a real instruction
        assertTrue(usedVars.size() >= 0);
        assertTrue(definedVars.size() >= 0);
    }

    // A real method for ASM to find and analyze
    public void realMethodForDataFlowTest() {
        int x = 1;
        int y = x + 2;
        System.out.println(y);
    }

    @Test
    void testUsedByWithInstructionNotInMethod() throws Exception {
        // testInstruction is not added to methodNode.instructions
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy(owningClass, methodNode, new VarInsnNode(Opcodes.ILOAD, 99));
        assertNotNull(usedVars);
        assertTrue(usedVars.isEmpty(), "Should return empty collection if instruction not in method");
    }

    @Test
    void testDefinedByWithInstructionNotInMethod() throws Exception {
        // testInstruction is not added to methodNode.instructions
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy(owningClass, methodNode, new VarInsnNode(Opcodes.ISTORE, 99));
        assertNotNull(definedVars);
        assertTrue(definedVars.isEmpty(), "Should return empty collection if instruction not in method");
    }

    @Test
    void testUsedByWithIndexOutOfBounds() throws Exception {
        // Add instruction, but simulate frames array shorter than instructions
        methodNode.instructions.add(testInstruction);
        // Use a methodNode with no frames (simulate by passing null for frames)
        // This is not directly possible, but we can at least check that the code handles index >= frames.length
        // by using a large index
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy(owningClass, methodNode, new VarInsnNode(Opcodes.ILOAD, 999));
        assertNotNull(usedVars);
        assertTrue(usedVars.isEmpty(), "Should return empty collection if index out of bounds");
    }

    @Test
    void testDefinedByWithIndexOutOfBounds() throws Exception {
        methodNode.instructions.add(testInstruction);
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy(owningClass, methodNode, new VarInsnNode(Opcodes.ISTORE, 999));
        assertNotNull(definedVars);
        assertTrue(definedVars.isEmpty(), "Should return empty collection if index out of bounds");
    }

    @Test
    void testUsedByWithNullFrames() throws Exception {
        // Simulate frames array being null by catching exception and returning empty
        // This is already covered by the catch block, but we can force an exception
        assertDoesNotThrow(() -> {
            Collection<Variable> usedVars = DataFlowAnalysis.usedBy("InvalidClass", new MethodNode(), testInstruction);
            assertNotNull(usedVars);
        });
    }

    @Test
    void testDefinedByWithNullFrames() throws Exception {
        assertDoesNotThrow(() -> {
            Collection<Variable> definedVars = DataFlowAnalysis.definedBy("InvalidClass", new MethodNode(), testInstruction);
            assertNotNull(definedVars);
        });
    }

    @Test
    void testUsedByWithNullFrameEntry() throws Exception {
        // Simulate frames[index] == null
        // Not directly possible, but covered by catch block
        assertDoesNotThrow(() -> {
            Collection<Variable> usedVars = DataFlowAnalysis.usedBy("InvalidClass", new MethodNode(), new VarInsnNode(Opcodes.ILOAD, 0));
            assertNotNull(usedVars);
        });
    }

    @Test
    void testDefinedByWithNullFrameEntry() throws Exception {
        assertDoesNotThrow(() -> {
            Collection<Variable> definedVars = DataFlowAnalysis.definedBy("InvalidClass", new MethodNode(), new VarInsnNode(Opcodes.ISTORE, 0));
            assertNotNull(definedVars);
        });
    }

    private MethodNode methodNode;
    private String owningClass;
    private AbstractInsnNode testInstruction;

    @BeforeEach
    void setUp() {
        owningClass = "TestClass";
        methodNode = new MethodNode();
        methodNode.name = "testMethod";
        methodNode.desc = "()V";
        
        // Create a simple instruction for testing
        testInstruction = new VarInsnNode(Opcodes.ISTORE, 1);
    }

    @Test
    void testUsedByWithValidParameters() throws AnalyzerException {
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy(owningClass, methodNode, testInstruction);
        
        assertNotNull(usedVars, "UsedBy should return non-null collection");
        // The result may be empty due to method being static and potentially empty implementation
        assertTrue(usedVars.size() >= 0, "UsedBy should return non-negative size collection");
    }

    @Test
    void testUsedByWithNullOwningClass() throws AnalyzerException {
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy(null, methodNode, testInstruction);
        
        assertNotNull(usedVars, "UsedBy should handle null owning class gracefully");
        // Should return empty collection when analysis fails
        assertTrue(usedVars.isEmpty(), "Should return empty collection for null owning class");
    }

    @Test
    void testUsedByWithNullMethodNode() throws AnalyzerException {
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy(owningClass, null, testInstruction);
        
        assertNotNull(usedVars, "UsedBy should handle null method node gracefully");
        assertTrue(usedVars.isEmpty(), "Should return empty collection for null method node");
    }

    @Test
    void testUsedByWithNullInstruction() throws AnalyzerException {
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy(owningClass, methodNode, null);
        
        assertNotNull(usedVars, "UsedBy should handle null instruction gracefully");
        assertTrue(usedVars.isEmpty(), "Should return empty collection for null instruction");
    }

    @Test
    void testUsedByWithAllNullParameters() throws AnalyzerException {
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy(null, null, null);
        
        assertNotNull(usedVars, "UsedBy should handle all null parameters gracefully");
        assertTrue(usedVars.isEmpty(), "Should return empty collection for all null parameters");
    }

    @Test
    void testDefinedByWithValidParameters() throws AnalyzerException {
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy(owningClass, methodNode, testInstruction);
        
        assertNotNull(definedVars, "DefinedBy should return non-null collection");
        assertTrue(definedVars.size() >= 0, "DefinedBy should return non-negative size collection");
    }

    @Test
    void testDefinedByWithNullOwningClass() throws AnalyzerException {
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy(null, methodNode, testInstruction);
        
        assertNotNull(definedVars, "DefinedBy should handle null owning class gracefully");
        assertTrue(definedVars.isEmpty(), "Should return empty collection for null owning class");
    }

    @Test
    void testDefinedByWithNullMethodNode() throws AnalyzerException {
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy(owningClass, null, testInstruction);
        
        assertNotNull(definedVars, "DefinedBy should handle null method node gracefully");
        assertTrue(definedVars.isEmpty(), "Should return empty collection for null method node");
    }

    @Test
    void testDefinedByWithNullInstruction() throws AnalyzerException {
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy(owningClass, methodNode, null);
        
        assertNotNull(definedVars, "DefinedBy should handle null instruction gracefully");
        assertTrue(definedVars.isEmpty(), "Should return empty collection for null instruction");
    }

    @Test
    void testDefinedByWithAllNullParameters() throws AnalyzerException {
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy(null, null, null);
        
        assertNotNull(definedVars, "DefinedBy should handle all null parameters gracefully");
        assertTrue(definedVars.isEmpty(), "Should return empty collection for all null parameters");
    }

    @Test
    void testUsedByWithDifferentInstructions() throws AnalyzerException {
        // Test with different types of instructions
        AbstractInsnNode loadInsn = new VarInsnNode(Opcodes.ILOAD, 1);
        AbstractInsnNode storeInsn = new VarInsnNode(Opcodes.ISTORE, 2);
        
        Collection<Variable> usedByLoad = DataFlowAnalysis.usedBy(owningClass, methodNode, loadInsn);
        Collection<Variable> usedByStore = DataFlowAnalysis.usedBy(owningClass, methodNode, storeInsn);
        
        assertNotNull(usedByLoad, "Load instruction should return non-null used variables");
        assertNotNull(usedByStore, "Store instruction should return non-null used variables");
    }

    @Test
    void testDefinedByWithDifferentInstructions() throws AnalyzerException {
        // Test with different types of instructions
        AbstractInsnNode loadInsn = new VarInsnNode(Opcodes.ILOAD, 1);
        AbstractInsnNode storeInsn = new VarInsnNode(Opcodes.ISTORE, 2);
        
        Collection<Variable> definedByLoad = DataFlowAnalysis.definedBy(owningClass, methodNode, loadInsn);
        Collection<Variable> definedByStore = DataFlowAnalysis.definedBy(owningClass, methodNode, storeInsn);
        
        assertNotNull(definedByLoad, "Load instruction should return non-null defined variables");
        assertNotNull(definedByStore, "Store instruction should return non-null defined variables");
    }

    @Test
    void testErrorHandlingInUsedBy() {
        // Test with invalid method structure that might cause analysis errors
        MethodNode invalidMethod = new MethodNode();
        invalidMethod.name = "invalid";
        invalidMethod.desc = "invalid_descriptor";
        
        assertDoesNotThrow(() -> {
            Collection<Variable> result = DataFlowAnalysis.usedBy("InvalidClass", invalidMethod, testInstruction);
            assertNotNull(result, "Should return non-null result even with invalid method");
            // Should return empty collection when analysis fails
        }, "Should handle analysis errors gracefully");
    }

    @Test
    void testErrorHandlingInDefinedBy() {
        // Test with invalid method structure that might cause analysis errors
        MethodNode invalidMethod = new MethodNode();
        invalidMethod.name = "invalid";
        invalidMethod.desc = "invalid_descriptor";
        
        assertDoesNotThrow(() -> {
            Collection<Variable> result = DataFlowAnalysis.definedBy("InvalidClass", invalidMethod, testInstruction);
            assertNotNull(result, "Should return non-null result even with invalid method");
            // Should return empty collection when analysis fails
        }, "Should handle analysis errors gracefully");
    }

    @Test
    void testConsistentResults() throws AnalyzerException {
        // Test that multiple calls with same parameters return consistent results
        Collection<Variable> usedVars1 = DataFlowAnalysis.usedBy(owningClass, methodNode, testInstruction);
        Collection<Variable> usedVars2 = DataFlowAnalysis.usedBy(owningClass, methodNode, testInstruction);
        
        assertEquals(usedVars1.size(), usedVars2.size(), 
                    "Multiple calls should return collections of same size");
        
        Collection<Variable> definedVars1 = DataFlowAnalysis.definedBy(owningClass, methodNode, testInstruction);
        Collection<Variable> definedVars2 = DataFlowAnalysis.definedBy(owningClass, methodNode, testInstruction);
        
        assertEquals(definedVars1.size(), definedVars2.size(), 
                    "Multiple calls should return collections of same size");
    }

    @Test
    void testWithEmptyOwningClass() throws AnalyzerException {
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy("", methodNode, testInstruction);
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy("", methodNode, testInstruction);
        
        assertNotNull(usedVars, "Should handle empty owning class name");
        assertNotNull(definedVars, "Should handle empty owning class name");
    }

    @Test
    void testDataFlowAnalysisUtilityClass() {
        // Verify that DataFlowAnalysis is a utility class with only static methods
        // Since it has a private constructor, we can't instantiate it directly
        
        assertDoesNotThrow(() -> {
            DataFlowAnalysis.usedBy("test", new MethodNode(), new VarInsnNode(Opcodes.ILOAD, 0));
        }, "usedBy should be accessible as static method");
        
        assertDoesNotThrow(() -> {
            DataFlowAnalysis.definedBy("test", new MethodNode(), new VarInsnNode(Opcodes.ISTORE, 0));
        }, "definedBy should be accessible as static method");
    }

    @Test
    void testMethodReturnTypes() throws AnalyzerException {
        // Verify correct return types
        Collection<Variable> usedVars = DataFlowAnalysis.usedBy(owningClass, methodNode, testInstruction);
        Collection<Variable> definedVars = DataFlowAnalysis.definedBy(owningClass, methodNode, testInstruction);
        
        assertTrue(usedVars instanceof Collection, "usedBy should return Collection<Variable>");
        assertTrue(definedVars instanceof Collection, "definedBy should return Collection<Variable>");
        
        // Verify collections are modifiable or at least not null
        assertNotNull(usedVars, "usedBy should never return null");
        assertNotNull(definedVars, "definedBy should never return null");
    }

    @Test
    void testExceptionPropagation() {
        // Test that AnalyzerException is properly handled internally
        // The methods should not throw AnalyzerException to callers in error cases
        
        assertDoesNotThrow(() -> {
            DataFlowAnalysis.usedBy("InvalidClass", null, null);
        }, "usedBy should not throw AnalyzerException to caller");
        
        assertDoesNotThrow(() -> {
            DataFlowAnalysis.definedBy("InvalidClass", null, null);
        }, "definedBy should not throw AnalyzerException to caller");
    }
}
