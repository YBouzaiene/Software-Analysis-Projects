package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

class GraphTest {


    @Test
    void testReverseGraphWithMultipleEdges() {
        ProgramGraph g = new ProgramGraph();
        Node n1 = new Node(null, 1);
        Node n2 = new Node(null, 2);
        Node n3 = new Node(null, 3);
        g.addNode(n1);
        g.addNode(n2);
        g.addNode(n3);
        g.addEdge(n1, n2);
        g.addEdge(n1, n3);
        g.addEdge(n2, n3);
        DummyGraph graph = new DummyGraph(g);
        ProgramGraph reversed = graph.callReverseGraph(g);
        // All nodes should be present
        assertTrue(reversed.getNodes().contains(n1));
        assertTrue(reversed.getNodes().contains(n2));
        assertTrue(reversed.getNodes().contains(n3));
        // Edges should be reversed
        assertTrue(reversed.getSuccessors(n2).contains(n1));
        assertTrue(reversed.getSuccessors(n3).contains(n1));
        assertTrue(reversed.getSuccessors(n3).contains(n2));
    }

    @Test
    void testGetCFGWithBothConstructors() {
        // Test getCFG with both ProgramGraph and ClassNode/MethodNode constructors
        ProgramGraph g = new ProgramGraph();
        DummyGraph graph1 = new DummyGraph(g);
        assertEquals(g, graph1.getCFG());
        DummyGraph graph2 = new DummyGraph((ClassNode) null, null);
        assertNull(graph2.getCFG());
    }

    static class DummyGraph extends Graph {
        DummyGraph(ProgramGraph pCFG) {
            super(pCFG);
        }
        DummyGraph(ClassNode c, MethodNode m) {
            super(c, m);
        }
        @Override
        public ProgramGraph computeResult() {
            return null;
        }
        public ProgramGraph callReverseGraph(ProgramGraph g) {
            return reverseGraph(g);
        }
    }

    @Test
    void testReverseGraphSimple() {
        ProgramGraph g = new ProgramGraph();
        Node n1 = new Node(null, 1);
        Node n2 = new Node(null, 2);
        Node n3 = new Node(null, 3);
        g.addNode(n1);
        g.addNode(n2);
        g.addNode(n3);
        g.addEdge(n1, n2);
        g.addEdge(n2, n3);

        DummyGraph graph = new DummyGraph(g);
        ProgramGraph reversed = graph.callReverseGraph(g);

        // All nodes should be present
        assertEquals(g.getNodes().size(), reversed.getNodes().size());
        assertTrue(reversed.getNodes().contains(n1));
        assertTrue(reversed.getNodes().contains(n2));
        assertTrue(reversed.getNodes().contains(n3));

        // Edges should be reversed
        Collection<Node> n2Pred = reversed.getPredecessors(n2);
        Collection<Node> n3Pred = reversed.getPredecessors(n3);
        assertTrue(n2Pred.contains(n1)); // originally n1->n2, now n2->n1
        assertTrue(n3Pred.contains(n2)); // originally n2->n3, now n3->n2

        // The reversed edges should exist
        assertTrue(reversed.getSuccessors(n2).contains(n1));
        assertTrue(reversed.getSuccessors(n3).contains(n2));
    }

    @Test
    void testReverseGraphWithSelfLoop() {
        ProgramGraph g = new ProgramGraph();
        Node n1 = new Node(null, 1);
        g.addNode(n1);
        g.addEdge(n1, n1);

        DummyGraph graph = new DummyGraph(g);
        ProgramGraph reversed = graph.callReverseGraph(g);

        // Self-loop should remain a self-loop
        assertTrue(reversed.getSuccessors(n1).contains(n1));
        assertTrue(reversed.getPredecessors(n1).contains(n1));
    }

    @Test
    void testReverseGraphEmpty() {
        ProgramGraph g = new ProgramGraph();
        DummyGraph graph = new DummyGraph(g);
        ProgramGraph reversed = graph.callReverseGraph(g);

        assertTrue(reversed.getNodes().isEmpty());
    }

    @Test
    void testGetCFGReturnsProgramGraph() {
        ProgramGraph g = new ProgramGraph();
        DummyGraph graph = new DummyGraph(g);
        assertEquals(g, graph.getCFG());
    }

    @Test
    void testGetCFGReturnsNullWhenClassNodeIsNull() {
        // Create a DummyGraph using the protected constructor with null ClassNode
        DummyGraph graph = new DummyGraph((ClassNode) null, null);
        assertNull(graph.getCFG());
    }
}
