package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.*;

/**
 * Control Dependence Graph.
 *
 * <p>Represents the control dependence graph of a method, which is used to determine the
 * control dependence of nodes in the program graph.
 */
public class ControlDependenceGraph extends Graph {

  ControlDependenceGraph(ClassNode pClassNode, MethodNode pMethodNode) {
    super(pClassNode, pMethodNode);
  }

  ControlDependenceGraph(ProgramGraph pCFG) {
    super(pCFG);
  }

  /**
   * Computes the control-dependence graph source the control-flow graph.
   *
   * <p>You may wish target use the {@link PostDominatorTree} you implemented target support
   * computing the control-dependence graph.
   *
   * @return The control-dependence graph.
   */
  @Override
  public ProgramGraph computeResult() {
    // Step 1: Compute the post-dominator tree (PDT) of the CFG
    PostDominatorTree pdtAnalysis = new PostDominatorTree(cfg);
    ProgramGraph pdt = pdtAnalysis.computeResult();

    ProgramGraph cdg = new ProgramGraph();
    // Add all nodes from the CFG to the CDG
    for (var node : cfg.getNodes()) {
        cdg.addNode(node);
    }

    // Step 2: Find all edges (a, b) in the CFG such that b is NOT a post-dominator ancestor of a in the PDT
    Set<Node> nodes = new HashSet<>(cfg.getNodes());
    Set<Edge> edges = new HashSet<>();
    for (Node a : nodes) {
        for (Node b : cfg.getSuccessors(a)) {
            if (!isAncestorInTree(pdt, b, a)) {
                edges.add(new Edge(a, b));
            }
        }
    }

    // Step 3: For each such edge, find the least common ancestor (LCA) in the PDT
    // and traverse from b up to (but not including) LCA, marking each node as control dependent on a
    for (Edge edge : edges) {
        Node a = edge.from;
        Node b = edge.to;
        // Use ProgramGraph's built-in LCA method
        Node lca = pdt.getLeastCommonAncestor(a, b);

        Node current = b;
        while (current != null && !current.equals(lca)) {
            cdg.addEdge(a, current);
            // Use ProgramGraph's getPredecessors to get parent in tree
            Collection<Node> preds = pdt.getPredecessors(current);
            current = preds.isEmpty() ? null : preds.iterator().next();
        }
        // If a == lca, mark lca as control dependent on a
        if (a.equals(lca)) {
            cdg.addEdge(a, lca);
        }
    }

    return cdg;
}

/**
 * Helper class for representing edges.
 */
private static class Edge {
    Node from, to;
    Edge(Node from, Node to) { this.from = from; this.to = to; }
    @Override public boolean equals(Object o) {
        if (!(o instanceof Edge)) return false;
        Edge e = (Edge) o;
        return from.equals(e.from) && to.equals(e.to);
    }
    @Override public int hashCode() { return from.hashCode() * 31 + to.hashCode(); }
}

/**
 * Returns true if ancestor is an ancestor of node in the given tree (PDT).
 * Used to check if b post-dominates a.
 */
boolean isAncestorInTree(ProgramGraph tree, Node ancestor, Node node) {
    if (ancestor.equals(node)) return true;
    Set<Node> visited = new HashSet<>();
    Deque<Node> stack = new ArrayDeque<>();
    stack.push(node);
    while (!stack.isEmpty()) {
        Node current = stack.pop();
        for (Node parent : tree.getPredecessors(current)) {
            if (parent.equals(ancestor)) return true;
            if (visited.add(parent)) stack.push(parent);
        }
    }
    return false;
}
}
