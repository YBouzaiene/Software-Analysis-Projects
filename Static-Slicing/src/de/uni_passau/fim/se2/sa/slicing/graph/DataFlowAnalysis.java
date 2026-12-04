package de.uni_passau.fim.se2.sa.slicing.graph;

import br.usp.each.saeg.asm.defuse.DefUseAnalyzer;
import br.usp.each.saeg.asm.defuse.DefUseFrame;
import br.usp.each.saeg.asm.defuse.Variable;
import java.util.Collection;
import java.util.Collections;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.AnalyzerException;

/** Provides a simple data-flow analysis. */
/** With the Help of LLM */
class DataFlowAnalysis {

  private DataFlowAnalysis() {}

  /**
   * Provides the collection of {@link Variable}s that are used by the given instruction.
   *
   * @param pOwningClass The class that owns the method
   * @param pMethodNode The method that contains the instruction
   * @param pInstruction The instruction
   * @return The collection of {@link Variable}s that are used by the given instruction
   * @throws AnalyzerException In case an error occurs during the analysis
   */
  static Collection<Variable> usedBy(
      String pOwningClass, MethodNode pMethodNode, AbstractInsnNode pInstruction)
      throws AnalyzerException {
    try {
      DefUseAnalyzer analyzer = new DefUseAnalyzer();
      analyzer.analyze(pOwningClass, pMethodNode);
      
      DefUseFrame[] frames = analyzer.getDefUseFrames();
      
      // Find the instruction index in the method's instruction list
      int index = -1;
      for (int i = 0; i < pMethodNode.instructions.size(); i++) {
        if (pMethodNode.instructions.get(i) == pInstruction) {
          index = i;
          break;
        }
      }
      
      if (index >= 0 && index < frames.length && frames[index] != null) {
        return frames[index].getUses();
      }
      
      return Collections.emptyList();
    } catch (Exception e) {
      return Collections.emptyList();
    }
  }

  /**
   * Provides the collection of {@link Variable}s that are defined by the given instruction.
   *
   * @param pOwningClass The class that owns the method
   * @param pMethodNode The method that contains the instruction
   * @param pInstruction The instruction
   * @return The collection of {@link Variable}s that are defined by the given instruction
   * @throws AnalyzerException In case an error occurs during the analysis
   */
  static Collection<Variable> definedBy(
      String pOwningClass, MethodNode pMethodNode, AbstractInsnNode pInstruction)
      throws AnalyzerException {
    try {
      DefUseAnalyzer analyzer = new DefUseAnalyzer();
      analyzer.analyze(pOwningClass, pMethodNode);
      
      DefUseFrame[] frames = analyzer.getDefUseFrames();
      
      // Find the instruction index in the method's instruction list
      int index = -1;
      for (int i = 0; i < pMethodNode.instructions.size(); i++) {
        if (pMethodNode.instructions.get(i) == pInstruction) {
          index = i;
          break;
        }
      }
      
      if (index >= 0 && index < frames.length && frames[index] != null) {
        return frames[index].getDefinitions();
      }
      
      return Collections.emptyList();
    } catch (Exception e) {
      return Collections.emptyList();
    }
  }
}
