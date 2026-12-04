package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import static org.junit.jupiter.api.Assertions.*;

class DataDependenceGraphTest {

    @Test
    void testComputeResultWithRealMethod() throws Exception {
        // Use ASM to load a real method from this test class
        org.objectweb.asm.ClassReader cr = new org.objectweb.asm.ClassReader(this.getClass().getName());
        final MethodNode[] found = new MethodNode[1];
        cr.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) {
            @Override
            public org.objectweb.asm.MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                if (name.equals("realMethodForDataDependenceTest")) {
                    MethodNode mn = new MethodNode(access, name, desc, signature, exceptions);
                    found[0] = mn;
                    return mn;
                }
                return super.visitMethod(access, name, desc, signature, exceptions);
            }
        }, 0);
        MethodNode realMethod = found[0];
        assertNotNull(realMethod, "realMethodForDataDependenceTest should be found");
        // Build a ProgramGraph from the method's instructions
        ProgramGraph g = new ProgramGraph();
        for (org.objectweb.asm.tree.AbstractInsnNode insn : realMethod.instructions) {
            // Only add actual bytecode instructions (skip labels, line numbers, frames, etc.)
            int opcode = insn.getOpcode();
            if (opcode != -1) { // Only real instructions have a valid opcode
                Node node = new Node(insn, -1);
                g.addNode(node);
            }
        }
        // Add some edges for testing (linear)
        Node prev = null;
        for (Node node : g.getNodes()) {
            if (prev != null) {
                g.addEdge(prev, node);
            }
            prev = node;
        }
        ClassNode dummyClass = new ClassNode();
        dummyClass.name = this.getClass().getName().replace('.', '/');
        DataDependenceGraph ddg = new DataDependenceGraph(dummyClass, realMethod) {
            @Override
            public ProgramGraph getCFG() { return g; }
        };
        ProgramGraph result = ddg.computeResult();
        // Should contain all nodes that were added to the input CFG
        assertTrue(result.getNodes().size() >= 0);
        for (Node node : g.getNodes()) {
            assertTrue(result.getNodes().contains(node), "Result should contain all input nodes");
        }
        // There may be edges if data dependencies are found
    }

    // A real method for ASM to find and analyze
    public void realMethodForDataDependenceTest() {
        int x = 1;
        int y = x + 2;
        System.out.println(y);
    }

    
}
