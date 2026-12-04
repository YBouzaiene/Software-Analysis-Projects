package de.uni_passau.fim.se2.sa.sign;

import de.uni_passau.fim.se2.sa.sign.interpretation.SignValue;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.analysis.Frame;

import com.google.common.collect.SortedSetMultimap;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SignAnalysisImplTest {

    private final SignAnalysisImpl impl = new SignAnalysisImpl();

    // Helper to create a frame with a given stack
    private Frame<SignValue> frameWithStack(SignValue... stack) {
        return new Frame<>(0, stack.length) {
            @Override
            public int getStackSize() {
                return stack.length;
            }
            @Override
            public SignValue getStack(int i) {
                return stack[i];
            }
        };
    }

    @Test
    void testIsDivByZero() throws Exception {
        Method m = SignAnalysisImpl.class.getDeclaredMethod("isDivByZero", AbstractInsnNode.class, Frame.class);
        m.setAccessible(true);

        AbstractInsnNode div = new InsnNode(Opcodes.IDIV);
        Frame<SignValue> frameZero = frameWithStack(SignValue.ZERO);
        Frame<SignValue> framePlus = frameWithStack(SignValue.PLUS);

        assertTrue((Boolean) m.invoke(impl, div, frameZero));
        assertFalse((Boolean) m.invoke(impl, div, framePlus));

        AbstractInsnNode notDiv = new InsnNode(Opcodes.IADD);
        assertFalse((Boolean) m.invoke(impl, notDiv, frameZero));
    }

    @Test
    void testIsMaybeDivByZero() throws Exception {
        Method m = SignAnalysisImpl.class.getDeclaredMethod("isMaybeDivByZero", AbstractInsnNode.class, Frame.class);
        m.setAccessible(true);

        AbstractInsnNode div = new InsnNode(Opcodes.IDIV);
        assertTrue((Boolean) m.invoke(impl, div, frameWithStack(SignValue.ZERO_MINUS)));
        assertTrue((Boolean) m.invoke(impl, div, frameWithStack(SignValue.ZERO_PLUS)));
        assertTrue((Boolean) m.invoke(impl, div, frameWithStack(SignValue.PLUS_MINUS)));
        assertTrue((Boolean) m.invoke(impl, div, frameWithStack(SignValue.TOP)));
        assertFalse((Boolean) m.invoke(impl, div, frameWithStack(SignValue.ZERO)));
        assertFalse((Boolean) m.invoke(impl, div, frameWithStack(SignValue.PLUS)));

        AbstractInsnNode notDiv = new InsnNode(Opcodes.IADD);
        assertFalse((Boolean) m.invoke(impl, notDiv, frameWithStack(SignValue.TOP)));
    }

    @Test
    void testIsNegativeArrayIndex() throws Exception {
        Method m = SignAnalysisImpl.class.getDeclaredMethod("isNegativeArrayIndex", AbstractInsnNode.class, Frame.class);
        m.setAccessible(true);

        int[] arrayOps = {
                Opcodes.IALOAD, Opcodes.IASTORE, Opcodes.BALOAD, Opcodes.BASTORE,
                Opcodes.CALOAD, Opcodes.CASTORE, Opcodes.SALOAD, Opcodes.SASTORE,
                Opcodes.LALOAD, Opcodes.LASTORE, Opcodes.FALOAD, Opcodes.FASTORE,
                Opcodes.DALOAD, Opcodes.DASTORE
        };
        for (int op : arrayOps) {
            AbstractInsnNode node = new InsnNode(op);
            assertTrue((Boolean) m.invoke(impl, node, frameWithStack(SignValue.MINUS)));
            assertFalse((Boolean) m.invoke(impl, node, frameWithStack(SignValue.PLUS)));
        }
        // Not an array op
        AbstractInsnNode notArray = new InsnNode(Opcodes.IADD);
        assertFalse((Boolean) m.invoke(impl, notArray, frameWithStack(SignValue.MINUS)));
    }

    @Test
    void testIsMaybeNegativeArrayIndex() throws Exception {
        Method m = SignAnalysisImpl.class.getDeclaredMethod("isMaybeNegativeArrayIndex", AbstractInsnNode.class, Frame.class);
        m.setAccessible(true);

        int[] arrayOps = {
                Opcodes.IALOAD, Opcodes.IASTORE, Opcodes.BALOAD, Opcodes.BASTORE,
                Opcodes.CALOAD, Opcodes.CASTORE, Opcodes.SALOAD, Opcodes.SASTORE,
                Opcodes.LALOAD, Opcodes.LASTORE, Opcodes.FALOAD, Opcodes.FASTORE,
                Opcodes.DALOAD, Opcodes.DASTORE
        };
        for (int op : arrayOps) {
            AbstractInsnNode node = new InsnNode(op);
            assertTrue((Boolean) m.invoke(impl, node, frameWithStack(SignValue.ZERO_MINUS)));
            assertTrue((Boolean) m.invoke(impl, node, frameWithStack(SignValue.PLUS_MINUS)));
            assertTrue((Boolean) m.invoke(impl, node, frameWithStack(SignValue.TOP)));
            assertFalse((Boolean) m.invoke(impl, node, frameWithStack(SignValue.MINUS)));
            assertFalse((Boolean) m.invoke(impl, node, frameWithStack(SignValue.PLUS)));
        }
        // Not an array op
        AbstractInsnNode notArray = new InsnNode(Opcodes.IADD);
        assertFalse((Boolean) m.invoke(impl, notArray, frameWithStack(SignValue.TOP)));
    }

    @Test
    void testAnalyseThrowsOnClassNotFound() {
        SignAnalysisImpl impl = new SignAnalysisImpl();
        assertThrows(NullPointerException.class, () ->
            impl.analyse("not.a.real.ClassName", "foo:()V")
        );
    }

    @Test
    void testAnalyseThrowsOnMethodNotFound() {
        SignAnalysisImpl impl = new SignAnalysisImpl();
        // Use a real class that exists in your test resources
        assertThrows(IllegalArgumentException.class, () ->
            impl.analyse("java.lang.String", "notAMethod:()V")
        );
    }

    @Test
    void testAnalyseNormalPath() throws Exception {
        // Dynamically generate a class with a method for testing
        String className = "TestSignAnalysisClass";
        String methodName = "simple:()V";

        // Use ASM to generate a class with a simple method
        org.objectweb.asm.ClassWriter cw = new org.objectweb.asm.ClassWriter(0);
        cw.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, className, null, "java/lang/Object", null);

        // public void simple() { }
        org.objectweb.asm.MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "simple", "()V", null, null);
        mv.visitCode();
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(0, 1);
        mv.visitEnd();

        cw.visitEnd();
        byte[] classBytes = cw.toByteArray();

        // Define the class in the current ClassLoader
        ClassLoader loader = new ClassLoader(this.getClass().getClassLoader()) {
            public Class<?> define(byte[] b) {
                return super.defineClass(className, b, 0, b.length);
            }
        };
        Class<?> testClass = (Class<?>) loader.getClass().getMethod("define", byte[].class).invoke(loader, classBytes);

        // Make the class available as a resource for ASM
        java.nio.file.Path tempDir = java.nio.file.Files.createTempDirectory("signanalysis");
        java.nio.file.Path classFile = tempDir.resolve(className + ".class");
        java.nio.file.Files.write(classFile, classBytes);
        java.net.URLClassLoader urlLoader = new java.net.URLClassLoader(new java.net.URL[]{tempDir.toUri().toURL()}, loader);
        Thread.currentThread().setContextClassLoader(urlLoader);

        // Now run the analysis
        SignAnalysisImpl impl = new SignAnalysisImpl();
        SortedSetMultimap<Integer, AnalysisResult> result = impl.analyse(className.replace('/', '.'), methodName);

        // The method is empty, so there should be no warnings or errors
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
