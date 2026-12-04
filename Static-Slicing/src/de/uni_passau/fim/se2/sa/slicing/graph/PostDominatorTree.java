package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;

import java.util.*;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/** Provides an analysis computing a post-dominator tree for a CFG. */
public class PostDominatorTree extends Graph {

  PostDominatorTree(ClassNode pClassNode, MethodNode pMethodNode) {
    super(pClassNode, pMethodNode);
  }

  PostDominatorTree(ProgramGraph pCFG) {
    super(pCFG);
  }

  /**
   * Computes the post-dominator tree of the method.
   *
   * <p>The implementation uses the {@link #cfg} graph as the starting point.
   *
   * @return The post-dominator tree of the control-flow graph
   */
  @Override
  public ProgramGraph computeResult() {
    // Handle empty graphs or null CFG
    if (cfg == null || cfg.getNodes().isEmpty()) {
      return new ProgramGraph();
    }
    
    // 1. Reverse the CFG
    ProgramGraph rCFG = reverseGraph(cfg);
    // 2. Compute the dominator tree on the reversed CFG
    return dominatorTree(rCFG);
  }

  /**
   * Builds the dominator tree from a given CFG.
   * Each node's parent is its immediate dominator.
   */
  private ProgramGraph dominatorTree(ProgramGraph cfg) {
    // The resulting dominator tree
    ProgramGraph tree = new ProgramGraph();
    Set<Node> nodes = new HashSet<>(cfg.getNodes());
    // Add all nodes to the tree
    for (Node node : nodes) {
        tree.addNode(node);
    }

    // Handle empty graph
    if (nodes.isEmpty()) {
      return tree;
    }

    // 1. Find entry node (should be only one)
    Node entry = cfg.getEntry().orElseThrow(() -> new IllegalStateException("No entry node found"));

    // 2. Initialize dominator sets for all nodes
    //    - Entry node is only dominated by itself
    //    - All other nodes are initially dominated by every node
    Map<Node, Set<Node>> domMap = new HashMap<>();
    for (Node n : nodes) {
        if (n.equals(entry)) {
            domMap.put(n, Set.of(n));
        } else {
            domMap.put(n, new HashSet<>(nodes));
        }
    }

    // 3. Iteratively compute dominators for each node
    //    - For each node (except entry), set its dominators to the intersection of its predecessors' dominators, plus itself
    boolean changed;
    do {
        changed = false;
        for (Node n : nodes) {
            if (n.equals(entry)) continue;
            // Start with all nodes as potential dominators
            Set<Node> newDom = new HashSet<>(nodes);
            // Intersect dominator sets of all predecessors
            for (Node pred : cfg.getPredecessors(n)) {
                newDom.retainAll(domMap.get(pred));
            }
            newDom.add(n); // A node always dominates itself
            // If the dominator set changed, update and mark as changed
            if (!newDom.equals(domMap.get(n))) {
                domMap.put(n, newDom);
                changed = true;
            }
        }
    } while (changed);

    // 4. Compute strict dominators (remove self from dominator set)
    Map<Node, Set<Node>> strictDomMap = new HashMap<>();
    for (Node n : nodes) {
        Set<Node> strict = new HashSet<>(domMap.get(n));
        strict.remove(n);
        strictDomMap.put(n, strict);
    }

    // 5. For each node, find its immediate dominator and add edge in the tree
    //    - The immediate dominator is the strict dominator that does not dominate any other strict dominator of the node
    for (Node node : nodes) {
        Set<Node> dominators = new HashSet<>(strictDomMap.getOrDefault(node, Collections.emptySet()));
        Node idom = null;
        for (Node d : dominators) {
            boolean isImmediate = true;
            for (Node other : dominators) {
                if (!other.equals(d) && strictDomMap.getOrDefault(other, Collections.emptySet()).contains(d)) {
                    isImmediate = false;
                    break;
                }
            }
            if (isImmediate) {
                idom = d;
                break;
            }
        }
        // Add edge from immediate dominator to node in the dominator tree
        if (idom != null) {
            tree.addEdge(idom, node);
        }
    }
    return tree;
}
}

