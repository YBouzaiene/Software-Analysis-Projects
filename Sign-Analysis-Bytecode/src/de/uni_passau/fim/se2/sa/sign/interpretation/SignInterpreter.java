package de.uni_passau.fim.se2.sa.sign.interpretation;

import java.util.List;
import java.util.Map;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.Interpreter;

import de.uni_passau.fim.se2.sa.sign.interpretation.TransferRelation.Operation;
// This code was implemented with the help of LLM .
public class SignInterpreter extends Interpreter<SignValue> implements Opcodes {

  private final String pClassName;
  private final Map<String, MethodNode> methods;
  private final SignTransferRelation transfer = new SignTransferRelation();

  public SignInterpreter(final String pClassName, final Map<String, MethodNode> methods) {
    this(ASM9, pClassName, methods);
  }

  /**
   * Constructs a new {@link Interpreter}.
   *
   * @param pAPI The ASM API version supported by this interpreter. Must be one of {@link #ASM4},
   *     {@link #ASM5}, {@link #ASM6}, {@link #ASM7}, {@link #ASM8}, or {@link #ASM9}
   * @param pClassName The name of the class that contains the method to be analyzed.
   * @param methods All methods of the class that contains the method to be analyzed.
   */
  protected SignInterpreter(final int pAPI, final String pClassName, final Map<String, MethodNode> methods) {
    super(pAPI);
    if (getClass() != SignInterpreter.class) {
      throw new IllegalStateException();
    }
    this.pClassName = pClassName;
    this.methods = methods;
  }

  /** {@inheritDoc} */
  @Override
  public SignValue newValue(final Type type) {
    if (type == null) {
        return null;
    }
    if (type.getSort() == Type.VOID) {
        return null; // ASM expects null for void
    }
    if (type.getSort() == Type.INT) {
        return SignValue.UNINITIALIZED_VALUE;
    }
    if (type.getSort() == Type.ARRAY && type.getElementType().getSort() == Type.INT) {
        return SignValue.UNINITIALIZED_VALUE;
    }
    // For all other types, return null (not SignValue.TOP!)
    return null;
}

  /** {@inheritDoc} */
  @Override
  public SignValue newOperation(final AbstractInsnNode pInstruction) throws AnalyzerException {
    switch (pInstruction.getOpcode()) {
      case ICONST_M1:
        return transfer.evaluate(-1);
      case ICONST_0:
        return transfer.evaluate(0);
      case ICONST_1:
        return transfer.evaluate(1);
      case ICONST_2:
        return transfer.evaluate(2);
      case ICONST_3:
        return transfer.evaluate(3);
      case ICONST_4:
        return transfer.evaluate(4);
      case ICONST_5:
        return transfer.evaluate(5);
      case BIPUSH:
      case SIPUSH:
        return transfer.evaluate(((org.objectweb.asm.tree.IntInsnNode) pInstruction).operand);
      case LDC:
        Object cst = ((org.objectweb.asm.tree.LdcInsnNode) pInstruction).cst;
        if (cst instanceof Integer) {
          return transfer.evaluate((Integer) cst);
        }
        break;
    }
    return SignValue.TOP;
  }

  /** {@inheritDoc} */
  @Override
  public SignValue copyOperation(final AbstractInsnNode pInstruction, final SignValue pValue) {
    return pValue != null ? pValue : SignValue.TOP;
  }

  /** {@inheritDoc} */
  @Override
  public SignValue unaryOperation(final AbstractInsnNode pInstruction, final SignValue pValue)
      throws AnalyzerException {
    if (pValue == null) return SignValue.TOP;
    switch (pInstruction.getOpcode()) {
      case INEG:
        return transfer.evaluate(Operation.NEG, pValue);
      case IINC:
        // For i--, treat as SUB: i = i - 1
        return transfer.evaluate(Operation.SUB, pValue, transfer.evaluate(1));
      case I2L:
      case I2F:
      case I2D:
      case I2B:
      case I2C:
      case I2S:
        return pValue;
      default:
        return pValue;
    }
  }

  /** {@inheritDoc} */
  @Override
  public SignValue binaryOperation(
      final AbstractInsnNode pInstruction, final SignValue pValue1, final SignValue pValue2) {
    if (pValue1 == null || pValue2 == null) return SignValue.TOP;
    switch (pInstruction.getOpcode()) {
      case IADD:
        return transfer.evaluate(Operation.ADD, pValue1, pValue2);
      case ISUB:
        return transfer.evaluate(Operation.SUB, pValue1, pValue2);
      case IMUL:
        return transfer.evaluate(Operation.MUL, pValue1, pValue2);
      case IDIV:
        return transfer.evaluate(Operation.DIV, pValue1, pValue2);
      case IREM:
        return transfer.evaluate(Operation.DIV, pValue1, pValue2);
      default:
        return SignValue.TOP;
    }
  }

  /** {@inheritDoc} */
  @Override
  public SignValue ternaryOperation(
      final AbstractInsnNode pInstruction,
      final SignValue pValue1,
      final SignValue pValue2,
      final SignValue pValue3) {
    return SignValue.TOP;
  }

  /** {@inheritDoc} */
  @Override
  public SignValue naryOperation(
      final AbstractInsnNode pInstruction, final List<? extends SignValue> pValues) {
    if (pInstruction.getOpcode() == Opcodes.INVOKEVIRTUAL || pInstruction.getOpcode() == Opcodes.INVOKESTATIC) {
      MethodInsnNode methodInsn = (MethodInsnNode) pInstruction;
      String methodKey = methodInsn.name + ":" + methodInsn.desc;
      MethodNode callee = methods.get(methodKey);
      if (callee != null && callee.instructions != null) {
        for (AbstractInsnNode insn : callee.instructions) {
          if (insn.getOpcode() == Opcodes.IRETURN) {
            AbstractInsnNode prev = insn.getPrevious();
            if (prev != null) {
              switch (prev.getOpcode()) {
                case Opcodes.ICONST_0: return SignValue.ZERO;
                case Opcodes.ICONST_1: return SignValue.PLUS;
                case Opcodes.ICONST_M1: return SignValue.MINUS;
                case Opcodes.ICONST_2:
                case Opcodes.ICONST_3:
                case Opcodes.ICONST_4:
                case Opcodes.ICONST_5: return SignValue.PLUS;
                case Opcodes.BIPUSH:
                case Opcodes.SIPUSH:
                  int val = ((org.objectweb.asm.tree.IntInsnNode) prev).operand;
                  return transfer.evaluate(val);
                case Opcodes.LDC:
                  Object cst = ((org.objectweb.asm.tree.LdcInsnNode) prev).cst;
                  if (cst instanceof Integer) {
                    return transfer.evaluate((Integer) cst);
                  }
                  break;
                case Opcodes.INVOKEVIRTUAL:
                case Opcodes.INVOKESTATIC:
                  // Recursively analyze indirect calls
                  MethodInsnNode innerCall = (MethodInsnNode) prev;
                  String innerKey = innerCall.name + ":" + innerCall.desc;
                  // Defensive: avoid infinite recursion
                  if (!innerKey.equals(methodKey)) {
                    MethodNode innerCallee = methods.get(innerKey);
                    if (innerCallee != null) {
                      // Recursively analyze the inner call
                      return naryOperation(innerCall, pValues);
                    }
                  }
                  break;
              }
            }
          }
        }
      }
      // If not a known constant-returning method, return TOP (unknown)
      return SignValue.TOP;
    }
    return SignValue.TOP;
  }

  /** {@inheritDoc} */
  @Override
  public void returnOperation(
      final AbstractInsnNode pInstruction, final SignValue pValue, final SignValue pExpected) {
    // Nothing to do.
  }

  /** {@inheritDoc} */
  @Override
  public SignValue merge(final SignValue pValue1, final SignValue pValue2) {
    if (pValue1 == null && pValue2 == null) return SignValue.TOP;
    if (pValue1 == null) return pValue2;
    if (pValue2 == null) return pValue1;
    return pValue1.join(pValue2);
  }
}
