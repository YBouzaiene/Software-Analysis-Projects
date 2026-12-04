package de.uni_passau.fim.se2.sa.sign.lattice;

import de.uni_passau.fim.se2.sa.sign.interpretation.SignValue;

/** A lattice for {@link SignValue}. */
public class SignLattice implements Lattice<SignValue> {
// This code was implemented with the help of LLM .
  /** {@inheritDoc} */
  @Override
  public SignValue top() {
    return SignValue.TOP;
  }

  /** {@inheritDoc} */
  @Override
  public SignValue bottom() {
    return SignValue.BOTTOM;
  }

  /** {@inheritDoc} */
  @Override
  public SignValue join(final SignValue pFirst, final SignValue pSecond) {
    // Join is bitwise OR of the enum ordinals (except for UNINITIALIZED_VALUE)
    if (pFirst == SignValue.UNINITIALIZED_VALUE || pSecond == SignValue.UNINITIALIZED_VALUE) {
      throw new IllegalArgumentException("Cannot join UNINITIALIZED_VALUE");
    }
    return SignValue.values()[pFirst.ordinal() | pSecond.ordinal()];
  }

  /** {@inheritDoc} */
  @Override
  public boolean isLessOrEqual(final SignValue pFirst, final SignValue pSecond) {
    // x <= y iff (x | y) == y
    if (pFirst == SignValue.UNINITIALIZED_VALUE || pSecond == SignValue.UNINITIALIZED_VALUE) {
      throw new IllegalArgumentException("Cannot compare UNINITIALIZED_VALUE");
    }
    return (pFirst.ordinal() | pSecond.ordinal()) == pSecond.ordinal();
  }
}
