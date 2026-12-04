package de.uni_passau.fim.se2.sa.sign.interpretation;

import com.google.common.base.Preconditions;
import org.objectweb.asm.tree.analysis.Value;
// This code was implemented with the help of LLM .
/** An enum representing the possible abstract values of the sign analysis. */
public enum SignValue implements Value {
  // Important! This implementation is kind of fragile. Don't change the order of enum values!
  // Otherwise, code will break 🤡:)
  BOTTOM("⊥"), // 0
  MINUS("{–}"), // 1
  ZERO("{0}"), // 2
  ZERO_MINUS("{0,–}"), // 3 == ZERO | MINUS
  PLUS("{+}"), // 4 == 4
  PLUS_MINUS("{+,–}"), // 5 == PLUS | MINUS
  ZERO_PLUS("{0,+}"), // 6 == ZERO | PLUS
  TOP("⊤"), // 7 == MINUS | ZERO | PLUS
  UNINITIALIZED_VALUE("∅"); // 8

  private final String repr;

  SignValue(final String pRepr) {
    repr = pRepr;
  }

  @Override
  public int getSize() {
    return 1;
  }

  @Override
  public String toString() {
    return repr;
  }

  public SignValue join(final SignValue pOther) {
    Preconditions.checkState(
        this != UNINITIALIZED_VALUE && pOther != UNINITIALIZED_VALUE,
        "Dummy shall not be used as a value.");
    // Join is bitwise OR of the enum ordinals
    int joinedOrdinal = this.ordinal() | pOther.ordinal();
    for (SignValue value : SignValue.values()) {
      if (value.ordinal() == joinedOrdinal) {
        return value;
      }
    }
    throw new IllegalStateException("No matching SignValue for join result.");
  }

  public boolean isLessOrEqual(final SignValue pOther) {
    Preconditions.checkState(
        this != UNINITIALIZED_VALUE && pOther != UNINITIALIZED_VALUE,
        "Dummy shall not be used as a value.");
    // x <= y iff (x | y) == y
    return (this.ordinal() | pOther.ordinal()) == pOther.ordinal();
  }

  public static boolean isZero(final SignValue pValue) {
    Preconditions.checkNotNull(pValue);
    switch (pValue) {
      case ZERO:
      case ZERO_MINUS:
      case ZERO_PLUS:
      case TOP:
        return true;
      default:
        return false;
    }
  }

  public static boolean isMaybeZero(final SignValue pValue) {
    Preconditions.checkNotNull(pValue);
    // If the value contains ZERO in its set
    return pValue == ZERO
        || pValue == ZERO_MINUS
        || pValue == ZERO_PLUS
        || pValue == TOP;
  }

  public static boolean isNegative(final SignValue pValue) {
    Preconditions.checkNotNull(pValue);
    switch (pValue) {
      case MINUS:
      case ZERO_MINUS:
      case PLUS_MINUS:
      case TOP:
        return true;
      default:
        return false;
    }
  }

  public static boolean isMaybeNegative(final SignValue pValue) {
    Preconditions.checkNotNull(pValue);
    // If the value contains MINUS in its set
    return pValue == MINUS || pValue == ZERO_MINUS || pValue == PLUS_MINUS || pValue == TOP;
  }
}
