package de.uni_passau.fim.se2.sa.sign.interpretation;

import com.google.common.base.Preconditions;
// This code was implemented with the help of LLM .
public class SignTransferRelation implements TransferRelation {

  @Override
  public SignValue evaluate(final int pValue) {
    if (pValue > 0) {
      return SignValue.PLUS;
    } else if (pValue < 0) {
      return SignValue.MINUS;
    } else {
      return SignValue.ZERO;
    }
  }

  @Override
  public SignValue evaluate(final Operation pOperation, final SignValue pValue) {
    Preconditions.checkState(pOperation == Operation.NEG);
    Preconditions.checkNotNull(pValue);

    switch (pValue) {
      case PLUS:
        return SignValue.MINUS;
      case MINUS:
        return SignValue.PLUS;
      case ZERO:
        return SignValue.ZERO;
      case ZERO_MINUS:
        return SignValue.ZERO_PLUS;
      case ZERO_PLUS:
        return SignValue.ZERO_MINUS;
      case PLUS_MINUS:
        return SignValue.PLUS_MINUS;
      case TOP:
        return SignValue.TOP;
      case BOTTOM:
        return SignValue.BOTTOM;
      case UNINITIALIZED_VALUE:
        return SignValue.UNINITIALIZED_VALUE;
      default:
        throw new IllegalArgumentException("Unknown sign value: " + pValue);
    }
  }

  @Override
  public SignValue evaluate(
      final Operation pOperation, final SignValue pLHS, final SignValue pRHS) {
    Preconditions.checkState(
        pOperation == Operation.ADD
            || pOperation == Operation.SUB
            || pOperation == Operation.MUL
            || pOperation == Operation.DIV);
    Preconditions.checkNotNull(pLHS);
    Preconditions.checkNotNull(pRHS);

    switch (pOperation) {
      case ADD:
        // If either operand is BOTTOM, result is BOTTOM
        if (pLHS == SignValue.BOTTOM || pRHS == SignValue.BOTTOM) return SignValue.BOTTOM;
        // If either operand is UNINITIALIZED_VALUE, result is TOP (unknown)
        if (pLHS == SignValue.UNINITIALIZED_VALUE || pRHS == SignValue.UNINITIALIZED_VALUE) return SignValue.TOP;
        // If either operand is TOP, result is TOP (unknown)
        if (pLHS == SignValue.TOP || pRHS == SignValue.TOP) return SignValue.TOP;
        // Zero is the identity for addition
        if (pLHS == SignValue.ZERO) return pRHS;
        if (pRHS == SignValue.ZERO) return pLHS;
        // If both operands are the same compound zero sign, return it
        if (pLHS == pRHS && (pLHS == SignValue.ZERO_MINUS || pLHS == SignValue.ZERO_PLUS)) {
          return pLHS;
        }
        // Adding two positives or two negatives keeps the sign
        if ((pLHS == SignValue.MINUS && pRHS == SignValue.MINUS) ||
            (pLHS == SignValue.PLUS && pRHS == SignValue.PLUS)) {
          return pLHS;
        }
        // Adding two PLUS_MINUS sets is overapproximated to TOP
        if (pLHS == SignValue.PLUS_MINUS && pRHS == SignValue.PLUS_MINUS) {
          return SignValue.TOP;
        }
        // MINUS + ZERO_MINUS or vice versa is MINUS
        if ((pLHS == SignValue.MINUS && pRHS == SignValue.ZERO_MINUS) ||
            (pRHS == SignValue.MINUS && pLHS == SignValue.ZERO_MINUS)) {
          return SignValue.MINUS;
        }
        // PLUS + ZERO_PLUS or vice versa is PLUS
        if ((pLHS == SignValue.PLUS && pRHS == SignValue.ZERO_PLUS) ||
            (pRHS == SignValue.PLUS && pLHS == SignValue.ZERO_PLUS)) {
          return SignValue.PLUS;
        }
        // Adding two ZERO_MINUS or two ZERO_PLUS keeps the compound sign
        if ((pLHS == SignValue.ZERO_MINUS && pRHS == SignValue.ZERO_MINUS)) {
          return SignValue.ZERO_MINUS;
        }
        if ((pLHS == SignValue.ZERO_PLUS && pRHS == SignValue.ZERO_PLUS)) {
          return SignValue.ZERO_PLUS;
        }
        // ZERO_MINUS + MINUS or ZERO_PLUS + PLUS is the atomic sign
        if ((pLHS == SignValue.ZERO_MINUS && pRHS == SignValue.MINUS) ||
            (pRHS == SignValue.ZERO_MINUS && pLHS == SignValue.MINUS)) {
          return SignValue.MINUS;
        }
        if ((pLHS == SignValue.ZERO_PLUS && pRHS == SignValue.PLUS) ||
            (pRHS == SignValue.ZERO_PLUS && pLHS == SignValue.PLUS)) {
          return SignValue.PLUS;
        }
        // All other cases: overapproximate to TOP
        return SignValue.TOP;

      case SUB:
        // If either operand is BOTTOM, result is BOTTOM
        if (pLHS == SignValue.BOTTOM || pRHS == SignValue.BOTTOM) return SignValue.BOTTOM;
        // If either operand is UNINITIALIZED_VALUE, result is TOP (unknown)
        if (pLHS == SignValue.UNINITIALIZED_VALUE || pRHS == SignValue.UNINITIALIZED_VALUE) return SignValue.TOP;
        // If either operand is TOP, result is TOP (unknown)
        if (pLHS == SignValue.TOP || pRHS == SignValue.TOP) return SignValue.TOP;
        // Subtraction is implemented as addition with negated right-hand side
        SignValue negRHS = evaluate(Operation.NEG, pRHS);
        return evaluate(Operation.ADD, pLHS, negRHS);

      case MUL:
        // If either operand is BOTTOM, result is BOTTOM
        if (pLHS == SignValue.BOTTOM || pRHS == SignValue.BOTTOM) return SignValue.BOTTOM;
        // Zero annihilates (must be checked before TOP)
        if (pLHS == SignValue.ZERO || pRHS == SignValue.ZERO) return SignValue.ZERO;
        // If either operand is UNINITIALIZED_VALUE, result is TOP (unknown)
        if (pLHS == SignValue.UNINITIALIZED_VALUE || pRHS == SignValue.UNINITIALIZED_VALUE) return SignValue.TOP;
        // If either operand is TOP, result is TOP (unknown)
        if (pLHS == SignValue.TOP || pRHS == SignValue.TOP) return SignValue.TOP;
        // PLUS * PLUS = PLUS
        if (pLHS == SignValue.PLUS && pRHS == SignValue.PLUS) return SignValue.PLUS;
        // MINUS * MINUS = PLUS
        if (pLHS == SignValue.MINUS && pRHS == SignValue.MINUS) return SignValue.PLUS;
        // PLUS * MINUS or MINUS * PLUS = MINUS
        if ((pLHS == SignValue.PLUS && pRHS == SignValue.MINUS) ||
            (pLHS == SignValue.MINUS && pRHS == SignValue.PLUS)) return SignValue.MINUS;
        // PLUS * X = X, X * PLUS = X
        if (pLHS == SignValue.PLUS) return pRHS;
        if (pRHS == SignValue.PLUS) return pLHS;
        // MINUS * X = -X, X * MINUS = -X
        if (pLHS == SignValue.MINUS) {
          switch (pRHS) {
            case PLUS_MINUS: return SignValue.PLUS_MINUS;
            case ZERO_MINUS: return SignValue.ZERO_PLUS;
            case ZERO_PLUS: return SignValue.ZERO_MINUS;
            default: break;
          }
        }
        if (pRHS == SignValue.MINUS) {
          switch (pLHS) {
            case PLUS_MINUS: return SignValue.PLUS_MINUS;
            case ZERO_MINUS: return SignValue.ZERO_PLUS;
            case ZERO_PLUS: return SignValue.ZERO_MINUS;
            default: break;
          }
        }
        // Specific compound cases
        if (pLHS == SignValue.ZERO_MINUS && pRHS == SignValue.ZERO_MINUS) return SignValue.ZERO_PLUS;
        if (pLHS == SignValue.ZERO_PLUS && pRHS == SignValue.ZERO_PLUS) return SignValue.ZERO_PLUS;
        if ((pLHS == SignValue.ZERO_MINUS && pRHS == SignValue.ZERO_PLUS) ||
            (pLHS == SignValue.ZERO_PLUS && pRHS == SignValue.ZERO_MINUS)) return SignValue.ZERO_MINUS;
        // PLUS_MINUS * PLUS_MINUS = PLUS_MINUS
        if (pLHS == SignValue.PLUS_MINUS && pRHS == SignValue.PLUS_MINUS) return SignValue.PLUS_MINUS;
        // Overapproximate for any other compound value
        if (pLHS == SignValue.ZERO_MINUS || pLHS == SignValue.ZERO_PLUS || pLHS == SignValue.PLUS_MINUS ||
            pRHS == SignValue.ZERO_MINUS || pRHS == SignValue.ZERO_PLUS || pRHS == SignValue.PLUS_MINUS) {
          return SignValue.TOP;
        }
        return SignValue.TOP;

      case DIV:
        // If either operand is BOTTOM, result is BOTTOM
        if (pLHS == SignValue.BOTTOM || pRHS == SignValue.BOTTOM) return SignValue.BOTTOM;
        // If either operand is UNINITIALIZED_VALUE, result is TOP (unknown)
        // If either operand is UNINITIALIZED_VALUE, result is BOTTOM if dividing by zero, else TOP
        if (pLHS == SignValue.UNINITIALIZED_VALUE || pRHS == SignValue.UNINITIALIZED_VALUE) {
            if (pRHS == SignValue.ZERO) return SignValue.BOTTOM;
            return SignValue.TOP;
        }
        // Division by zero is undefined (BOTTOM)
        if (pRHS == SignValue.ZERO) return SignValue.BOTTOM;
        // If either operand is TOP, result is TOP
        if (pLHS == SignValue.TOP || pRHS == SignValue.TOP) return SignValue.TOP;

        // Division by PLUS
        if (pRHS == SignValue.PLUS) {
          switch (pLHS) {
            case PLUS: return SignValue.ZERO_PLUS;
            case MINUS: return SignValue.ZERO_MINUS;
            case ZERO: return SignValue.ZERO;
            case PLUS_MINUS: return SignValue.TOP;
            case ZERO_MINUS: return SignValue.ZERO_MINUS;
            case ZERO_PLUS: return SignValue.ZERO_PLUS;
            default: return SignValue.TOP;
          }
        }

        // Division by MINUS
        if (pRHS == SignValue.MINUS) {
          switch (pLHS) {
            case PLUS: return SignValue.ZERO_MINUS;
            case MINUS: return SignValue.ZERO_PLUS;
            case ZERO: return SignValue.ZERO;
            case PLUS_MINUS: return SignValue.TOP;
            case ZERO_MINUS: return SignValue.ZERO_PLUS;
            case ZERO_PLUS: return SignValue.ZERO_MINUS;
            default: return SignValue.TOP;
          }
        }

        // Division by PLUS_MINUS
        if (pRHS == SignValue.PLUS_MINUS) {
          switch (pLHS) {
            case PLUS: return SignValue.TOP;
            case MINUS: return SignValue.TOP;
            case ZERO: return SignValue.ZERO;
            case PLUS_MINUS: return SignValue.TOP;
            case ZERO_MINUS: return SignValue.TOP;
            case ZERO_PLUS: return SignValue.TOP;
            default: return SignValue.TOP;
          }
        }

        // Division by ZERO_MINUS
        if (pRHS == SignValue.ZERO_MINUS) {
          switch (pLHS) {
            case PLUS: return SignValue.ZERO_MINUS;
            case MINUS: return SignValue.ZERO_PLUS;
            case ZERO: return SignValue.ZERO;
            case PLUS_MINUS: return SignValue.TOP;
            case ZERO_MINUS: return SignValue.ZERO_PLUS;
            case ZERO_PLUS: return SignValue.ZERO_MINUS;
            default: return SignValue.TOP;
          }
        }

        // Division by ZERO_PLUS
        if (pRHS == SignValue.ZERO_PLUS) {
          switch (pLHS) {
            case PLUS: return SignValue.ZERO_PLUS;
            case MINUS: return SignValue.ZERO_MINUS;
            case ZERO: return SignValue.ZERO;
            case PLUS_MINUS: return SignValue.TOP;
            case ZERO_MINUS: return SignValue.ZERO_MINUS;
            case ZERO_PLUS: return SignValue.ZERO_PLUS;
            default: return SignValue.TOP;
          }
        }

        // Division by ZERO_MINUS and ZERO_MINUS (special case)
        if (pLHS == SignValue.ZERO_MINUS && pRHS == SignValue.ZERO_MINUS) return SignValue.ZERO_PLUS;
        // Division by ZERO_PLUS and ZERO_PLUS (special case)
        if (pLHS == SignValue.ZERO_PLUS && pRHS == SignValue.ZERO_PLUS) return SignValue.ZERO_PLUS;
        // Division by ZERO_MINUS and ZERO_PLUS or vice versa (special case)
        if ((pLHS == SignValue.ZERO_MINUS && pRHS == SignValue.ZERO_PLUS) ||
            (pLHS == SignValue.ZERO_PLUS && pRHS == SignValue.ZERO_MINUS)) return SignValue.ZERO_MINUS;

        // All other cases: overapproximate to TOP
        return SignValue.TOP;

      default:
        throw new IllegalArgumentException("Unknown operation: " + pOperation);
    }
  }
}
