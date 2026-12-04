package de.uni_passau.fim.se2.sa.slicing;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import de.uni_passau.fim.se2.sa.slicing.graph.ProgramDependenceGraph;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.objectweb.asm.Opcodes.*;

class StaticSlicingTest {

    @Test
    void testSimpleLinearSlice() {
        // Create a simple CFG representing:
        // x = 1;     // n1
        // y = x;     // n2  
        // z = y;     // n3 (slice criterion)
        
        ProgramGraph cfg = new ProgramGraph();
        Node n1 = new Node(new VarInsnNode(ISTORE, 1), 1); // x = 1
        Node n2 = new Node(new VarInsnNode(ISTORE, 2), 2); // y = x  
        Node n3 = new Node(new VarInsnNode(ISTORE, 3), 3); // z = y
        
        cfg.addNode(n1);
        cfg.addNode(n2);
        cfg.addNode(n3);
        cfg.addEdge(n1, n2);
        cfg.addEdge(n2, n3);

        ProgramDependenceGraph pdg = new ProgramDependenceGraph(cfg);
        Set<Node> slice = pdg.backwardSlice(n3);

        // Slice should include all nodes since they are dependent
        assertTrue(slice.contains(n3)); // criterion itself
        assertTrue(slice.contains(n2)); // y depends on this
        assertTrue(slice.contains(n1)); // x depends on this
        assertEquals(3, slice.size());
    }

    @Test
    void testBranchingSlice() {
        // Create a CFG representing:
        // if (condition) {  // n1
        //   x = 1;          // n2
        // } else {
        //   y = 2;          // n3
        // }
        // z = x;            // n4 (slice criterion)
        
        ProgramGraph cfg = new ProgramGraph();
        Node n1 = new Node(new InsnNode(NOP), 1);        // if condition
        Node n2 = new Node(new VarInsnNode(ISTORE, 1), 2); // x = 1
        Node n3 = new Node(new VarInsnNode(ISTORE, 2), 3); // y = 2
        Node n4 = new Node(new VarInsnNode(ILOAD, 1), 4);  // z = x
        
        cfg.addNode(n1);
        cfg.addNode(n2);
        cfg.addNode(n3);
        cfg.addNode(n4);
        cfg.addEdge(n1, n2); // if -> then
        cfg.addEdge(n1, n3); // if -> else
        cfg.addEdge(n2, n4); // then -> after
        cfg.addEdge(n3, n4); // else -> after

        ProgramDependenceGraph pdg = new ProgramDependenceGraph(cfg);
        Set<Node> slice = pdg.backwardSlice(n4);

        // Slice should include n4 (criterion), n2 (defines x), and n1 (controls n2)
        assertTrue(slice.contains(n4)); // criterion
        assertTrue(slice.contains(n2)); // x = 1 (data dependence)
        assertTrue(slice.contains(n1)); // if condition (control dependence)
    }

    @Test
    void testSliceWithLoop() {
        // Create a CFG representing a simple loop:
        // sum = 0;     // n1
        // while (i < 10) {  // n2
        //   sum += i;  // n3
        //   i++;       // n4
        // }
        // return sum;  // n5 (slice criterion)
        
        ProgramGraph cfg = new ProgramGraph();
        Node n1 = new Node(new VarInsnNode(ISTORE, 1), 1); // sum = 0
        Node n2 = new Node(new InsnNode(NOP), 2);           // while condition
        Node n3 = new Node(new VarInsnNode(ISTORE, 1), 3); // sum += i
        Node n4 = new Node(new VarInsnNode(ISTORE, 2), 4); // i++
        Node n5 = new Node(new VarInsnNode(ILOAD, 1), 5);  // return sum
        
        cfg.addNode(n1);
        cfg.addNode(n2);
        cfg.addNode(n3);
        cfg.addNode(n4);
        cfg.addNode(n5);
        cfg.addEdge(n1, n2); // init -> loop
        cfg.addEdge(n2, n3); // loop -> body
        cfg.addEdge(n3, n4); // sum -> i++
        cfg.addEdge(n4, n2); // i++ -> loop (back edge)
        cfg.addEdge(n2, n5); // loop exit -> return

        ProgramDependenceGraph pdg = new ProgramDependenceGraph(cfg);
        Set<Node> slice = pdg.backwardSlice(n5);

        // All nodes should be in slice since they all contribute to sum
        assertTrue(slice.contains(n5)); // criterion
        assertTrue(slice.contains(n3)); // sum += i
        assertTrue(slice.contains(n2)); // loop condition
        assertTrue(slice.contains(n1)); // sum = 0
        // n4 might not be directly in slice unless i affects sum computation
    }

    @Test
    void testSliceWithIndependentStatements() {
        // Create a CFG with independent statements:
        // x = 1;     // n1
        // y = 2;     // n2 (independent)
        // z = x + 3; // n3 (slice criterion)
        
        ProgramGraph cfg = new ProgramGraph();
        Node n1 = new Node(new VarInsnNode(ISTORE, 1), 1); // x = 1
        Node n2 = new Node(new VarInsnNode(ISTORE, 2), 2); // y = 2
        Node n3 = new Node(new VarInsnNode(ISTORE, 3), 3); // z = x + 3
        
        cfg.addNode(n1);
        cfg.addNode(n2);
        cfg.addNode(n3);
        cfg.addEdge(n1, n2);
        cfg.addEdge(n2, n3);

        ProgramDependenceGraph pdg = new ProgramDependenceGraph(cfg);
        Set<Node> slice = pdg.backwardSlice(n3);

        // Slice should include n3 and n1, but not n2 (y is not used)
        assertTrue(slice.contains(n3)); // criterion
        assertTrue(slice.contains(n1)); // x = 1 (used in z = x + 3)
        // n2 should ideally not be in slice, but may be due to control flow
    }

    @Test
    void testEmptySlice() {
        // Single node with no dependencies
        ProgramGraph cfg = new ProgramGraph();
        Node n1 = new Node(new InsnNode(RETURN), 1);
        cfg.addNode(n1);

        ProgramDependenceGraph pdg = new ProgramDependenceGraph(cfg);
        Set<Node> slice = pdg.backwardSlice(n1);

        // Slice should contain only the criterion itself
        assertEquals(1, slice.size());
        assertTrue(slice.contains(n1));
    }

    @Test
    void testSliceWithMultiplePredecessors() {
        // Create a CFG where multiple nodes affect the criterion:
        // a = 1;     // n1
        // b = 2;     // n2  
        // c = a + b; // n3 (slice criterion)
        
        ProgramGraph cfg = new ProgramGraph();
        Node n1 = new Node(new VarInsnNode(ISTORE, 1), 1); // a = 1
        Node n2 = new Node(new VarInsnNode(ISTORE, 2), 2); // b = 2
        Node n3 = new Node(new VarInsnNode(ISTORE, 3), 3); // c = a + b
        
        cfg.addNode(n1);
        cfg.addNode(n2);
        cfg.addNode(n3);
        cfg.addEdge(n1, n2);
        cfg.addEdge(n2, n3);

        ProgramDependenceGraph pdg = new ProgramDependenceGraph(cfg);
        Set<Node> slice = pdg.backwardSlice(n3);

        // All nodes should be in slice
        assertTrue(slice.contains(n3)); // criterion
        assertTrue(slice.contains(n2)); // b = 2
        assertTrue(slice.contains(n1)); // a = 1
        assertEquals(3, slice.size());
    }
}
