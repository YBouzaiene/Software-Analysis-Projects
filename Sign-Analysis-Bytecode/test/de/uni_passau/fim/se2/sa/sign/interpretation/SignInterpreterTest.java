package de.uni_passau.fim.se2.sa.sign.interpretation;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.AnalyzerException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SignInterpreterTest {

    private final String className = "TestClass";
    private final Map<String, MethodNode> methods = new HashMap<>();
    private final SignInterpreter interpreter = new SignInterpreter(className, methods);

    @Test
    void testNewValue() {
        assertNull(interpreter.newValue(null));
        assertNull(interpreter.newValue(Type.VOID_TYPE));
        assertEquals(SignValue.UNINITIALIZED_VALUE, interpreter.newValue(Type.INT_TYPE));
        assertEquals(SignValue.UNINITIALIZED_VALUE, interpreter.newValue(Type.getType("[I")));
        assertNull(interpreter.newValue(Type.getType("Ljava/lang/String;")));
    }

    @Test
    void testNewOperationConstants() throws AnalyzerException {
        assertEquals(SignValue.MINUS, interpreter.newOperation(new InsnNode(Opcodes.ICONST_M1)));
        assertEquals(SignValue.ZERO, interpreter.newOperation(new InsnNode(Opcodes.ICONST_0)));
        assertEquals(SignValue.PLUS, interpreter.newOperation(new InsnNode(Opcodes.ICONST_1)));
        assertEquals(SignValue.PLUS, interpreter.newOperation(new InsnNode(Opcodes.ICONST_2)));
        assertEquals(SignValue.PLUS, interpreter.newOperation(new InsnNode(Opcodes.ICONST_3)));
        assertEquals(SignValue.PLUS, interpreter.newOperation(new InsnNode(Opcodes.ICONST_4)));
        assertEquals(SignValue.PLUS, interpreter.newOperation(new InsnNode(Opcodes.ICONST_5)));

        IntInsnNode bipush = new IntInsnNode(Opcodes.BIPUSH, -5);
        assertEquals(SignValue.MINUS, interpreter.newOperation(bipush));

        IntInsnNode sipush = new IntInsnNode(Opcodes.SIPUSH, 0);
        assertEquals(SignValue.ZERO, interpreter.newOperation(sipush));

        LdcInsnNode ldc = new LdcInsnNode(42);
        assertEquals(SignValue.PLUS, interpreter.newOperation(ldc));

        LdcInsnNode ldcNeg = new LdcInsnNode(-1);
        assertEquals(SignValue.MINUS, interpreter.newOperation(ldcNeg));

        LdcInsnNode ldcZero = new LdcInsnNode(0);
        assertEquals(SignValue.ZERO, interpreter.newOperation(ldcZero));

        LdcInsnNode ldcNonInt = new LdcInsnNode("not an int");
        assertEquals(SignValue.TOP, interpreter.newOperation(ldcNonInt));
    }

    @Test
    void testCopyOperation() {
        assertEquals(SignValue.PLUS, interpreter.copyOperation(new InsnNode(Opcodes.NOP), SignValue.PLUS));
        assertEquals(SignValue.TOP, interpreter.copyOperation(new InsnNode(Opcodes.NOP), null));
    }

    @Test
    void testUnaryOperation() throws AnalyzerException {
        assertEquals(SignValue.MINUS, interpreter.unaryOperation(new InsnNode(Opcodes.INEG), SignValue.PLUS));
        assertEquals(SignValue.PLUS, interpreter.unaryOperation(new InsnNode(Opcodes.INEG), SignValue.MINUS));
        assertEquals(SignValue.ZERO, interpreter.unaryOperation(new InsnNode(Opcodes.INEG), SignValue.ZERO));
        assertEquals(SignValue.TOP, interpreter.unaryOperation(new InsnNode(Opcodes.INEG), null));

        // IINC is treated as SUB: value - 1
        assertEquals(SignValue.TOP, interpreter.unaryOperation(new IincInsnNode(0, 1), SignValue.PLUS));
        // I2L, I2F, I2D, I2B, I2C, I2S just return the value
        int[] opcodes = {Opcodes.I2L, Opcodes.I2F, Opcodes.I2D, Opcodes.I2B, Opcodes.I2C, Opcodes.I2S};
        for (int opcode : opcodes) {
            assertEquals(SignValue.PLUS, interpreter.unaryOperation(new InsnNode(opcode), SignValue.PLUS));
        }
    }

    @Test
    void testBinaryOperation() {
        // Nulls always return TOP
        assertEquals(SignValue.TOP, interpreter.binaryOperation(new InsnNode(Opcodes.IADD), null, SignValue.PLUS));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(new InsnNode(Opcodes.IADD), SignValue.PLUS, null));

        // IADD, ISUB, IMUL, IDIV, IREM
        assertEquals(SignValue.PLUS, interpreter.binaryOperation(new InsnNode(Opcodes.IADD), SignValue.PLUS, SignValue.ZERO));
        assertEquals(SignValue.TOP, interpreter.binaryOperation(new InsnNode(Opcodes.ISUB), SignValue.PLUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO, interpreter.binaryOperation(new InsnNode(Opcodes.IMUL), SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(new InsnNode(Opcodes.IDIV), SignValue.PLUS, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, interpreter.binaryOperation(new InsnNode(Opcodes.IREM), SignValue.PLUS, SignValue.ZERO));
    }

    @Test
    void testTernaryOperation() {
        assertEquals(SignValue.TOP, interpreter.ternaryOperation(new InsnNode(Opcodes.NOP), SignValue.PLUS, SignValue.ZERO, SignValue.MINUS));
    }

    @Test
    void testNaryOperationConstantReturn() {
        // Simulate a method that returns ICONST_0
        MethodNode method = new MethodNode();
        InsnList insns = new InsnList();
        insns.add(new InsnNode(Opcodes.ICONST_0));
        insns.add(new InsnNode(Opcodes.IRETURN));
        method.instructions = insns;
        methods.put("constZero:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "constZero", "()I", false);
        assertEquals(SignValue.ZERO, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testNaryOperationIndirectConstantReturn() {
        // Simulate getZero:()I returns ICONST_0
        MethodNode getZero = new MethodNode();
        InsnList insnsZero = new InsnList();
        insnsZero.add(new InsnNode(Opcodes.ICONST_0));
        insnsZero.add(new InsnNode(Opcodes.IRETURN));
        getZero.instructions = insnsZero;
        methods.put("getZero:()I", getZero);

        // Simulate getValueIndirect:()I returns getZero()
        MethodNode getValueIndirect = new MethodNode();
        InsnList insnsIndirect = new InsnList();
        insnsIndirect.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "getZero", "()I", false));
        insnsIndirect.add(new InsnNode(Opcodes.IRETURN));
        getValueIndirect.instructions = insnsIndirect;
        methods.put("getValueIndirect:()I", getValueIndirect);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "getValueIndirect", "()I", false);
        assertEquals(SignValue.ZERO, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testNaryOperationDoubleIndirectConstantReturn() {
        // getZero:()I returns ICONST_0
        MethodNode getZero = new MethodNode();
        InsnList insnsZero = new InsnList();
        insnsZero.add(new InsnNode(Opcodes.ICONST_0));
        insnsZero.add(new InsnNode(Opcodes.IRETURN));
        getZero.instructions = insnsZero;
        methods.put("getZero:()I", getZero);

        // getValueIndirect2:()I returns getZero()
        MethodNode getValueIndirect2 = new MethodNode();
        InsnList insnsIndirect2 = new InsnList();
        insnsIndirect2.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "getZero", "()I", false));
        insnsIndirect2.add(new InsnNode(Opcodes.IRETURN));
        getValueIndirect2.instructions = insnsIndirect2;
        methods.put("getValueIndirect2:()I", getValueIndirect2);

        // getValueIndirect1:()I returns getValueIndirect2()
        MethodNode getValueIndirect1 = new MethodNode();
        InsnList insnsIndirect1 = new InsnList();
        insnsIndirect1.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "getValueIndirect2", "()I", false));
        insnsIndirect1.add(new InsnNode(Opcodes.IRETURN));
        getValueIndirect1.instructions = insnsIndirect1;
        methods.put("getValueIndirect1:()I", getValueIndirect1);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "getValueIndirect1", "()I", false);
        assertEquals(SignValue.ZERO, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testNaryOperationUnknownMethod() {
        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "unknown", "()I", false);
        assertEquals(SignValue.TOP, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testMerge() {
        assertEquals(SignValue.TOP, interpreter.merge(null, null));
        assertEquals(SignValue.PLUS, interpreter.merge(null, SignValue.PLUS));
        assertEquals(SignValue.MINUS, interpreter.merge(SignValue.MINUS, null));
        assertEquals(SignValue.PLUS_MINUS, interpreter.merge(SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.PLUS, interpreter.merge(SignValue.PLUS, SignValue.PLUS));
    }

    @Test
    void testNaryOperationLdcNonInteger() {
        // Simulate a method that returns a non-integer LDC
        MethodNode method = new MethodNode();
        InsnList insns = new InsnList();
        insns.add(new LdcInsnNode("string"));
        insns.add(new InsnNode(Opcodes.IRETURN));
        method.instructions = insns;
        methods.put("ldcString:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "ldcString", "()I", false);
        assertEquals(SignValue.TOP, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testNaryOperationIreturnNoPrev() {
        // Simulate a method with IRETURN as first instruction (no previous)
        MethodNode method = new MethodNode();
        InsnList insns = new InsnList();
        insns.add(new InsnNode(Opcodes.IRETURN));
        method.instructions = insns;
        methods.put("noPrev:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "noPrev", "()I", false);
        assertEquals(SignValue.TOP, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testNaryOperationUnrecognizedPrevOpcode() {
        // Simulate a method that returns a value from an unrecognized opcode
        MethodNode method = new MethodNode();
        InsnList insns = new InsnList();
        insns.add(new InsnNode(Opcodes.NOP));
        insns.add(new InsnNode(Opcodes.IRETURN));
        method.instructions = insns;
        methods.put("nopReturn:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "nopReturn", "()I", false);
        assertEquals(SignValue.TOP, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testNaryOperationRecursiveIndirectCall() {
        // Simulate a method that calls itself (should not infinitely recurse)
        MethodNode method = new MethodNode();
        InsnList insns = new InsnList();
        insns.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "recursive", "()I", false));
        insns.add(new InsnNode(Opcodes.IRETURN));
        method.instructions = insns;
        methods.put("recursive:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "recursive", "()I", false);
        assertEquals(SignValue.TOP, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testNaryOperationMethodNoInstructions() {
        // Simulate a method with null instructions
        MethodNode method = new MethodNode();
        method.instructions = null;
        methods.put("noInstructions:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "noInstructions", "()I", false);
        assertEquals(SignValue.TOP, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testNaryOperationMethodNotFound() {
        // Method not in map
        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "notInMap", "()I", false);
        assertEquals(SignValue.TOP, interpreter.naryOperation(call, Collections.emptyList()));
    }

    @Test
    void testNaryOperationReturnsZeroIsZero() {
        // Method returns ICONST_0
        MethodNode method = new MethodNode();
        InsnList insns = new InsnList();
        insns.add(new InsnNode(Opcodes.ICONST_0));
        insns.add(new InsnNode(Opcodes.IRETURN));
        method.instructions = insns;
        methods.put("zero:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "zero", "()I", false);
        SignValue result = interpreter.naryOperation(call, Collections.emptyList());
        assertTrue(result == SignValue.ZERO, "Should be ZERO");
        assertFalse(result == SignValue.PLUS, "Should not be PLUS");
    }

    @Test
    void testNaryOperationReturnsPlusIsPlus() {
        // Method returns ICONST_1
        MethodNode method = new MethodNode();
        InsnList insns = new InsnList();
        insns.add(new InsnNode(Opcodes.ICONST_1));
        insns.add(new InsnNode(Opcodes.IRETURN));
        method.instructions = insns;
        methods.put("plus:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "plus", "()I", false);
        SignValue result = interpreter.naryOperation(call, Collections.emptyList());
        assertTrue(result == SignValue.PLUS, "Should be PLUS");
        assertFalse(result == SignValue.ZERO, "Should not be ZERO");
    }

    @Test
    void testNaryOperationReturnsMinusIsMinus() {
        // Method returns ICONST_M1
        MethodNode method = new MethodNode();
        InsnList insns = new InsnList();
        insns.add(new InsnNode(Opcodes.ICONST_M1));
        insns.add(new InsnNode(Opcodes.IRETURN));
        method.instructions = insns;
        methods.put("minus:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "minus", "()I", false);
        SignValue result = interpreter.naryOperation(call, Collections.emptyList());
        assertTrue(result == SignValue.MINUS, "Should be MINUS");
        assertFalse(result == SignValue.PLUS, "Should not be PLUS");
    }

    @Test
    void testNaryOperationReturnsTopIsNotZeroOrPlusOrMinus() {
        // Method not found, should return TOP
        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "notFound", "()I", false);
        SignValue result = interpreter.naryOperation(call, Collections.emptyList());
        assertTrue(result == SignValue.TOP, "Should be TOP");
        assertFalse(result == SignValue.ZERO, "Should not be ZERO");
        assertFalse(result == SignValue.PLUS, "Should not be PLUS");
        assertFalse(result == SignValue.MINUS, "Should not be MINUS");
    }

    @Test
    void testNaryOperationRecursiveIndirectCallIsTop() {
        // Simulate a method that calls itself (should not infinitely recurse)
        MethodNode method = new MethodNode();
        InsnList insns = new InsnList();
        insns.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "recursive", "()I", false));
        insns.add(new InsnNode(Opcodes.IRETURN));
        method.instructions = insns;
        methods.put("recursive:()I", method);

        MethodInsnNode call = new MethodInsnNode(Opcodes.INVOKESTATIC, "TestClass", "recursive", "()I", false);
        SignValue result = interpreter.naryOperation(call, Collections.emptyList());
        assertTrue(result == SignValue.TOP, "Recursive call should return TOP");
    }
}
