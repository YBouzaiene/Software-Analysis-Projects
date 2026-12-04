package de.uni_passau.fim.se2.sa.sign;

import com.google.common.collect.SortedSetMultimap;
import com.google.common.collect.TreeMultimap;
import de.uni_passau.fim.se2.sa.sign.interpretation.SignInterpreter;
import de.uni_passau.fim.se2.sa.sign.interpretation.SignValue;
import java.io.IOException;
import java.util.*;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.Frame;
// This code was implemented with the help of LLM .
public class SignAnalysisImpl implements SignAnalysis {

  @Override
  public SortedSetMultimap<Integer, AnalysisResult> analyse(
      final String pClassName, final String pMethodName) throws AnalyzerException, IOException {

    // Load class
    String classResource = pClassName.replace('.', '/').concat(".class");
    ClassReader reader = new ClassReader(
        Objects.requireNonNull(Thread.currentThread().getContextClassLoader().getResourceAsStream(classResource),
            "Class not found: " + classResource));
    ClassNode classNode = new ClassNode();
    reader.accept(classNode, 0);

    // Collect all methods
    Map<String, MethodNode> methodMap = new HashMap<>();
    for (MethodNode mn : classNode.methods) {
      String key = mn.name + ":" + mn.desc;
      methodMap.put(key, mn);
    }

    // Find the method to analyze
    MethodNode method = methodMap.get(pMethodName);
    if (method == null) {
      throw new IllegalArgumentException("Method not found: " + pMethodName);
    }

    // Run sign analysis using ASM's Analyzer and your SignInterpreter
    SignInterpreter interpreter = new SignInterpreter(pClassName, methodMap);
    Analyzer<SignValue> analyzer = new Analyzer<>(interpreter);
    Frame<SignValue>[] frames = analyzer.analyze(pClassName, method);

    // Pair instructions with frames
    List<Pair<AbstractInsnNode, Frame<SignValue>>> pairs = new ArrayList<>();
    int insnCount = method.instructions.size();
    for (int i = 0; i < insnCount; i++) {
      pairs.add(new Pair<>(method.instructions.get(i), frames[i]));
    }

    // Extract and return analysis results
    return extractAnalysisResults(pairs);
  }
  /**
   * Extracts the analysis results from the given pairs of instructions and frames.
   *
   * <p>The result is a {@link SortedSetMultimap} that maps line numbers to the analysis results.
   * For each line number, there can be multiple analysis results.  The method expects a list of
   * pairs of instructions and frames.  The instructions are expected to be in the same order as
   * they are in the method.  The frames are expected to be the frames that are computed for the
   * instructions.  The method will extract the analysis results from the frames and map them to
   * the line numbers of the instructions.
   *
   * @param pPairs The pairs of instructions and frames.
   * @return The analysis results.
   */

  private SortedSetMultimap<Integer, AnalysisResult> extractAnalysisResults(
      final List<Pair<AbstractInsnNode, Frame<SignValue>>> pPairs) {
    final SortedSetMultimap<Integer, AnalysisResult> result = TreeMultimap.create();
    int lineNumber = -1;

    for (final Pair<AbstractInsnNode, Frame<SignValue>> pair : pPairs) {
      final AbstractInsnNode instruction = pair.key();
      final Frame<SignValue> frame = pair.value();
      if (instruction instanceof LineNumberNode lineNumberNode) {
        lineNumber = lineNumberNode.line;
      }

      if (isDivByZero(instruction, frame)) {
        result.put(lineNumber, AnalysisResult.DIVISION_BY_ZERO);
      } else if (isMaybeDivByZero(instruction, frame)) {
        result.put(lineNumber, AnalysisResult.MAYBE_DIVISION_BY_ZERO);
      }

      if (isNegativeArrayIndex(instruction, frame)) {
        result.put(lineNumber, AnalysisResult.NEGATIVE_ARRAY_INDEX);
      } else if (isMaybeNegativeArrayIndex(instruction, frame)) {
        result.put(lineNumber, AnalysisResult.MAYBE_NEGATIVE_ARRAY_INDEX);
      }
    }

    return result;
  }

  private boolean isDivByZero(final AbstractInsnNode pInstruction, final Frame<SignValue> pFrame) {
    if (pInstruction.getOpcode() == org.objectweb.asm.Opcodes.IDIV
        || pInstruction.getOpcode() == org.objectweb.asm.Opcodes.IREM) {
      SignValue divisor = pFrame.getStack(pFrame.getStackSize() - 1);
      return divisor == SignValue.ZERO;
    }
    return false;
  }

  private boolean isMaybeDivByZero(
      final AbstractInsnNode pInstruction, final Frame<SignValue> pFrame) {
    if (pInstruction.getOpcode() == org.objectweb.asm.Opcodes.IDIV
        || pInstruction.getOpcode() == org.objectweb.asm.Opcodes.IREM) {
      SignValue divisor = pFrame.getStack(pFrame.getStackSize() - 1);
      // If divisor may be zero but is not definitely zero
      return divisor == SignValue.ZERO_MINUS
          || divisor == SignValue.ZERO_PLUS
          || divisor == SignValue.PLUS_MINUS
          || divisor == SignValue.TOP;
    }
    return false;
  }

  private boolean isNegativeArrayIndex(
      final AbstractInsnNode pInstruction, final Frame<SignValue> pFrame) {
    switch (pInstruction.getOpcode()) {
      case org.objectweb.asm.Opcodes.IALOAD:
      case org.objectweb.asm.Opcodes.IASTORE:
      case org.objectweb.asm.Opcodes.BALOAD:
      case org.objectweb.asm.Opcodes.BASTORE:
      case org.objectweb.asm.Opcodes.CALOAD:
      case org.objectweb.asm.Opcodes.CASTORE:
      case org.objectweb.asm.Opcodes.SALOAD:
      case org.objectweb.asm.Opcodes.SASTORE:
      case org.objectweb.asm.Opcodes.LALOAD:
      case org.objectweb.asm.Opcodes.LASTORE:
      case org.objectweb.asm.Opcodes.FALOAD:
      case org.objectweb.asm.Opcodes.FASTORE:
      case org.objectweb.asm.Opcodes.DALOAD:
      case org.objectweb.asm.Opcodes.DASTORE:
        SignValue index = pFrame.getStack(pFrame.getStackSize() - 1);
        // Error if always negative
        return index == SignValue.MINUS;
    }
    return false;
  }

  private boolean isMaybeNegativeArrayIndex(
      final AbstractInsnNode pInstruction, final Frame<SignValue> pFrame) {
    switch (pInstruction.getOpcode()) {
      case org.objectweb.asm.Opcodes.IALOAD:
      case org.objectweb.asm.Opcodes.IASTORE:
      case org.objectweb.asm.Opcodes.BALOAD:
      case org.objectweb.asm.Opcodes.BASTORE:
      case org.objectweb.asm.Opcodes.CALOAD:
      case org.objectweb.asm.Opcodes.CASTORE:
      case org.objectweb.asm.Opcodes.SALOAD:
      case org.objectweb.asm.Opcodes.SASTORE:
      case org.objectweb.asm.Opcodes.LALOAD:
      case org.objectweb.asm.Opcodes.LASTORE:
      case org.objectweb.asm.Opcodes.FALOAD:
      case org.objectweb.asm.Opcodes.FASTORE:
      case org.objectweb.asm.Opcodes.DALOAD:
      case org.objectweb.asm.Opcodes.DASTORE:
        SignValue index = pFrame.getStack(pFrame.getStackSize() - 1);
        // Warning if it could be negative but not always negative
        return (index == SignValue.ZERO_MINUS
           || index == SignValue.PLUS_MINUS
           || index == SignValue.TOP);
    }
    return false;
  }

  private record Pair<K, V>(K key, V value) {
    @Override
    public String toString() {
      return "Pair{key=" + key + ", value=" + value + '}';
    }
  }
}
