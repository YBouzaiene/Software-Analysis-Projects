package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import java.util.*;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
/** With the Help of LLM */
/** Provides an analysis that calculates the program-dependence graph. */
public class ProgramDependenceGraph extends Graph implements Sliceable<Node> {

  private ProgramGraph pdg;
  private final ProgramGraph cdg;
  private final ProgramGraph ddg;

  public ProgramDependenceGraph(ClassNode pClassNode, MethodNode pMethodNode) {
    super(pClassNode, pMethodNode);
    pdg = null;

    if (cfg != null) {
      cdg = new ControlDependenceGraph(pClassNode, pMethodNode).computeResult();
      ddg = new DataDependenceGraph(pClassNode, pMethodNode).computeResult();
    } else {
      cdg = null;
      ddg = null;
    }
  }

  public ProgramDependenceGraph(ProgramGraph pProgramGraph) {
    super(null);
    pdg = pProgramGraph;
    cdg = null;
    ddg = null;
  }

  /**
   * Computes the program-dependence graph from a control-flow graph.
   *
   * <p>You may wish to use the {@link ControlDependenceGraph} and {@link DataDependenceGraph} you
   * have already implemented to support computing the program-dependence graph.
   *
   * @return A program-dependence graph.
   */
  @Override
  public ProgramGraph computeResult() {
    // If already computed, return it
    if (pdg != null) return pdg;

    // Combine control and data dependence graphs
    pdg = new ProgramGraph();

    // Add all nodes from CDG and DDG (they should be the same set)
    if (cdg != null) {
        for (var node : cdg.getNodes()) {
            pdg.addNode(node);
        }
    }

    // Add all edges from CDG
    if (cdg != null) {
        for (var node : cdg.getNodes()) {
            for (var succ : cdg.getSuccessors(node)) {
                pdg.addEdge(node, succ);
            }
        }
    }

    // Add all edges from DDG
    if (ddg != null) {
        for (var node : ddg.getNodes()) {
            for (var succ : ddg.getSuccessors(node)) {
                pdg.addEdge(node, succ);
            }
        }
    }

    return pdg;
  }

  /** {@inheritDoc} */
  @Override
  public Set<Node> backwardSlice(Node pCriterion) {
    // Compute the PDG if not already done
    ProgramGraph pdgGraph = computeResult();

    Set<Node> slice = new HashSet<>();
    // If the node is not in the graph, return a set containing only itself
    if (!pdgGraph.getNodes().contains(pCriterion)) {
        slice.add(pCriterion);
        return slice;
    }

    Deque<Node> worklist = new ArrayDeque<>();
    worklist.add(pCriterion);

    while (!worklist.isEmpty()) {
        Node current = worklist.pop();
        if (slice.add(current)) { // add returns true if current was not already in slice
            for (Node pred : pdgGraph.getPredecessors(current)) {
                worklist.add(pred);
            }
        }
    }
    return slice;
  }
}
