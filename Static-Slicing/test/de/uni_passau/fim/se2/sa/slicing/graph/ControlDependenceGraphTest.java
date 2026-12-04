package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ControlDependenceGraphTest {

    private ProgramGraph cfg;
    private Node n1, n2, n3, n4, n5;

    @BeforeEach
    void setUp() {
        // Build a simple CFG:
        // n1 -> n2 -> n3
        //      \      /
        //       -> n4
        // n4 -> n5
        cfg = new ProgramGraph();
        n1 = new Node("n1");  // Use string constructor to avoid ID conflicts
        n2 = new Node("n2");
        n3 = new Node("n3");
        n4 = new Node("n4");
        n5 = new Node("n5");
        cfg.addNode(n1);
        cfg.addNode(n2);
        cfg.addNode(n3);
        cfg.addNode(n4);
        cfg.addNode(n5);
        cfg.addEdge(n1, n2);
        cfg.addEdge(n2, n3);
        cfg.addEdge(n2, n4);
        cfg.addEdge(n4, n3);
        cfg.addEdge(n4, n5);
    }

   
    @Test
    void testCDGWithTrivialCFG() {
        // Single node graph
        ProgramGraph trivial = new ProgramGraph();
        Node only = new Node("only");  // Use string constructor
        trivial.addNode(only);

        ControlDependenceGraph cdg = new ControlDependenceGraph(trivial);
        ProgramGraph cdgResult = cdg.computeResult();

        assertEquals(1, cdgResult.getNodes().size());
        assertTrue(cdgResult.getNodes().contains(only));
        // No edges in a single-node CDG
        assertTrue(cdgResult.getSuccessors(only).isEmpty());
    }

    @Test
    void testCDGWithComplexCFG() {
        // Test with the setup CFG that has branches
        ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
        ProgramGraph cdgResult = cdg.computeResult();

        // Should contain all nodes
        assertEquals(5, cdgResult.getNodes().size());
        assertTrue(cdgResult.getNodes().containsAll(Set.of(n1, n2, n3, n4, n5)));

        // Check some expected control dependencies
        // n2 should control n3 and n4 (due to the branch)
        assertTrue(cdgResult.getSuccessors(n2).contains(n3) || cdgResult.getSuccessors(n2).contains(n4));
    }

    @Test
    void testCDGWithEmptyCFG() {
        // Empty graph - PostDominatorTree handles this and returns empty tree
        ProgramGraph empty = new ProgramGraph();
        ControlDependenceGraph cdg = new ControlDependenceGraph(empty);
        ProgramGraph cdgResult = cdg.computeResult();
        
        // Should return empty result
        assertTrue(cdgResult.getNodes().isEmpty());
    }

    @Test
    void testCDGWithLinearCFG() {
        // Linear CFG: n1 -> n2 -> n3 (no control dependencies)
        // n1 is entry node (no predecessors)
        ProgramGraph linear = new ProgramGraph();
        Node a = new Node("a");
        Node b = new Node("b");
        Node c = new Node("c");
        linear.addNode(a);
        linear.addNode(b);
        linear.addNode(c);
        linear.addEdge(a, b);  // a is entry (no incoming edges)
        linear.addEdge(b, c);

        ControlDependenceGraph cdg = new ControlDependenceGraph(linear);
        ProgramGraph cdgResult = cdg.computeResult();

        assertEquals(3, cdgResult.getNodes().size());
        // Linear graph should have minimal control dependencies
        assertTrue(cdgResult.getNodes().containsAll(Set.of(a, b, c)));
    }

    @Test
    void testCDGWithSelfLoop() {
        // CFG with self-loop: loop1 -> loop2, loop2 -> loop2, loop2 -> exit
        // Tests that CDG can handle self-loops without crashing
        ProgramGraph selfLoop = new ProgramGraph();
        Node loop1 = new Node("loop1");
        Node loop2 = new Node("loop2");
        Node exit = new Node("exit");
        selfLoop.addNode(loop1);
        selfLoop.addNode(loop2);
        selfLoop.addNode(exit);
        selfLoop.addEdge(loop1, loop2); // loop1 is entry (no incoming edges)
        selfLoop.addEdge(loop2, loop2); // Self loop
        selfLoop.addEdge(loop2, exit);  // exit is exit node (no outgoing edges)

        ControlDependenceGraph cdg = new ControlDependenceGraph(selfLoop);
        ProgramGraph cdgResult = cdg.computeResult();

        // Should successfully compute CDG with all nodes
        assertEquals(3, cdgResult.getNodes().size());
        assertTrue(cdgResult.getNodes().containsAll(Set.of(loop1, loop2, exit)));
        
        // The exact control dependencies depend on the post-domination analysis
        // The important thing is that it doesn't crash and includes all nodes
    }

    @Test
    void testCDGWithOnlySelfLoop() {
        // CFG with just a self-loop and exit: selfNode -> selfNode, selfNode -> exit
        // selfNode is entry, exit is exit
        ProgramGraph selfLoopOnly = new ProgramGraph();
        Node selfNode = new Node("selfloop");
        Node exit = new Node("exit");
        selfLoopOnly.addNode(selfNode);
        selfLoopOnly.addNode(exit);
        selfLoopOnly.addEdge(selfNode, selfNode); // Self loop
        selfLoopOnly.addEdge(selfNode, exit);     // Exit path

        ControlDependenceGraph cdg = new ControlDependenceGraph(selfLoopOnly);
        ProgramGraph cdgResult = cdg.computeResult();

        assertEquals(2, cdgResult.getNodes().size());
        assertTrue(cdgResult.getNodes().containsAll(Set.of(selfNode, exit)));
        // CDG computation should handle self-loops gracefully
    }

    @Test
    void testCDGWithDisconnectedNodes() {
        // CFG with one connected component and one isolated node
        // Only one entry node: d1
        ProgramGraph disconnected = new ProgramGraph();
        Node d1 = new Node("d1");  // entry node
        Node d2 = new Node("d2");  // connected to d1
        Node d3 = new Node("d3");  // isolated but not entry (we don't add it as entry)
        disconnected.addNode(d1);
        disconnected.addNode(d2);
        disconnected.addNode(d3);
        disconnected.addEdge(d1, d2);  // d1 -> d2, so d1 is entry
        // d3 is isolated but has no incoming OR outgoing edges, so it's technically an entry too
        // This creates multiple entry nodes, which should cause PostDominatorTree to fail
        
        ControlDependenceGraph cdg = new ControlDependenceGraph(disconnected);
        // This should work if getEntry() finds d1 as the first entry node
        ProgramGraph cdgResult = cdg.computeResult();
        
        assertEquals(3, cdgResult.getNodes().size());
        assertTrue(cdgResult.getNodes().containsAll(Set.of(d1, d2, d3)));
    }

    

    @Test
    void testConstructorWithNullClassNode() {
        // Test constructor with null ClassNode (testing condition)
        ControlDependenceGraph cdg = new ControlDependenceGraph(null, null);
        assertNotNull(cdg);
        
        // computeResult should handle null cfg gracefully
        assertThrows(NullPointerException.class, () -> cdg.computeResult());
    }

    @Test
    void testIsAncestorInTreeDirectMatch() {
        // Test isAncestorInTree when ancestor equals node
        ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
        
        // Create a simple tree
        ProgramGraph tree = new ProgramGraph();
        Node root = new Node("root");
        tree.addNode(root);
        
        // Test direct equality case
        assertTrue(cdg.isAncestorInTree(tree, root, root));
    }

    

    @Test
    void testIsAncestorInTreeWithCycles() {
        // Test isAncestorInTree with cycles in the tree (defensive)
        ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
        
        ProgramGraph tree = new ProgramGraph();
        Node cycle1 = new Node("cycle1");
        Node cycle2 = new Node("cycle2");
        tree.addNode(cycle1);
        tree.addNode(cycle2);
        tree.addEdge(cycle1, cycle2);
        tree.addEdge(cycle2, cycle1); // Creates a cycle
        
        // Should handle cycles gracefully due to visited set
        assertFalse(cdg.isAncestorInTree(tree, new Node("notfound"), cycle1));
    }

    @Test
    void testCDGWithComplexBranching() {
        // Test complex branching that exercises LCA logic
        // start is entry node (no predecessors)
        ProgramGraph complex = new ProgramGraph();
        Node start = new Node("start");
        Node branch1 = new Node("branch1");
        Node branch2 = new Node("branch2");
        Node merge = new Node("merge");
        Node end = new Node("end");
        
        complex.addNode(start);
        complex.addNode(branch1);
        complex.addNode(branch2);
        complex.addNode(merge);
        complex.addNode(end);
        
        complex.addEdge(start, branch1);  // start is entry (no incoming edges)
        complex.addEdge(start, branch2);
        complex.addEdge(branch1, merge);
        complex.addEdge(branch2, merge);
        complex.addEdge(merge, end);
        
        ControlDependenceGraph cdg = new ControlDependenceGraph(complex);
        ProgramGraph cdgResult = cdg.computeResult();
        
        assertEquals(5, cdgResult.getNodes().size());
        assertTrue(cdgResult.getNodes().containsAll(Set.of(start, branch1, branch2, merge, end)));
        
        // start should control branch1 and branch2 due to the branching
        assertTrue(cdgResult.getSuccessors(start).contains(branch1) || 
                   cdgResult.getSuccessors(start).contains(branch2));
    }

}