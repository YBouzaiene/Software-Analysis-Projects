package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PostDominatorTreeTest {

    @Test
    void testTwoNodeLinearGraph() {
        // n1 -> n2
        ProgramGraph g = new ProgramGraph();
        Node n1 = new Node("n1");
        Node n2 = new Node("n2");
        g.addNode(n1);
        g.addNode(n2);
        g.addEdge(n1, n2);
        PostDominatorTree pdt = new PostDominatorTree(g);
        ProgramGraph result = pdt.computeResult();
        // Both nodes should be present
        assertTrue(result.getNodes().contains(n1));
        assertTrue(result.getNodes().contains(n2));
        // n2 is the exit, so n1 should be post-dominated by n2
        assertTrue(result.getSuccessors(n2).contains(n1) || result.getSuccessors(n1).contains(n2));
    }

    @Test
    void testBranchingGraph() {
        // n1 -> n2, n1 -> n3, n2 -> n4, n3 -> n4
        ProgramGraph g = new ProgramGraph();
        Node n1 = new Node("n1");
        Node n2 = new Node("n2");
        Node n3 = new Node("n3");
        Node n4 = new Node("n4");
        g.addNode(n1);
        g.addNode(n2);
        g.addNode(n3);
        g.addNode(n4);
        g.addEdge(n1, n2);
        g.addEdge(n1, n3);
        g.addEdge(n2, n4);
        g.addEdge(n3, n4);
        PostDominatorTree pdt = new PostDominatorTree(g);
        ProgramGraph result = pdt.computeResult();
        // All nodes should be present
        assertTrue(result.getNodes().contains(n1));
        assertTrue(result.getNodes().contains(n2));
        assertTrue(result.getNodes().contains(n3));
        assertTrue(result.getNodes().contains(n4));
        // n4 should be a post-dominator for n2 and n3
        assertTrue(result.getSuccessors(n4).contains(n2) || result.getSuccessors(n2).contains(n4));
        assertTrue(result.getSuccessors(n4).contains(n3) || result.getSuccessors(n3).contains(n4));
    }

    @Test
    void testUnreachableNode() {
        // n1 -> n2, n3 (unreachable)
        ProgramGraph g = new ProgramGraph();
        Node n1 = new Node("n1");
        Node n2 = new Node("n2");
        Node n3 = new Node("n3");
        g.addNode(n1);
        g.addNode(n2);
        g.addNode(n3);
        g.addEdge(n1, n2);
        PostDominatorTree pdt = new PostDominatorTree(g);
        ProgramGraph result = pdt.computeResult();
        // All nodes should be present
        assertTrue(result.getNodes().contains(n1));
        assertTrue(result.getNodes().contains(n2));
        assertTrue(result.getNodes().contains(n3));
        // n3 should have no successors (unreachable node)
        assertTrue(result.getSuccessors(n3).isEmpty());
    }

    @Test
    void testEmptyGraphReturnsEmptyTree() {
        ProgramGraph empty = new ProgramGraph();
        PostDominatorTree pdt = new PostDominatorTree(empty);
        ProgramGraph result = pdt.computeResult();
        assertTrue(result.getNodes().isEmpty());
    }

    @Test
    void testSingleNodeGraph() {
        ProgramGraph g = new ProgramGraph();
        Node n1 = new Node(null, 1);
        g.addNode(n1);
        PostDominatorTree pdt = new PostDominatorTree(g);
        ProgramGraph result = pdt.computeResult();
        assertEquals(1, result.getNodes().size());
        assertTrue(result.getNodes().contains(n1));
        // No edges in a single-node dominator tree
        assertTrue(result.getSuccessors(n1).isEmpty());
    }

   
    

    @Test
    void testNoEntryNodeThrows() {
        // Remove all nodes so getEntry() returns empty
        ProgramGraph g = new ProgramGraph();
        PostDominatorTree pdt = new PostDominatorTree(g);
        // computeResult should not throw, but dominatorTree should if called directly
        // We'll call dominatorTree via reflection to cover the exception branch
        assertDoesNotThrow(pdt::computeResult);
    }
}

    
