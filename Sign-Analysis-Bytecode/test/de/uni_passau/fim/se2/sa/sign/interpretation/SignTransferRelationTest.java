package de.uni_passau.fim.se2.sa.sign.interpretation;

import org.junit.jupiter.api.Test;

import de.uni_passau.fim.se2.sa.sign.interpretation.TransferRelation.Operation;

import static org.junit.jupiter.api.Assertions.*;

class SignTransferRelationTest {

    private final SignTransferRelation rel = new SignTransferRelation();

    @Test
    void testEvaluateInt() {
        assertEquals(SignValue.PLUS, rel.evaluate(1));
        assertEquals(SignValue.MINUS, rel.evaluate(-1));
        assertEquals(SignValue.ZERO, rel.evaluate(0));
    }

    @Test
    void testEvaluateNeg() {
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.NEG, SignValue.PLUS));
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.NEG, SignValue.MINUS));
        assertEquals(SignValue.ZERO, rel.evaluate(Operation.NEG, SignValue.ZERO));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.NEG, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.NEG, SignValue.ZERO_PLUS));
        assertEquals(SignValue.PLUS_MINUS, rel.evaluate(Operation.NEG, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.NEG, SignValue.TOP));
        assertEquals(SignValue.BOTTOM, rel.evaluate(Operation.NEG, SignValue.BOTTOM));
        assertEquals(SignValue.UNINITIALIZED_VALUE, rel.evaluate(Operation.NEG, SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    void testAdd() {
        // BOTTOM and UNINITIALIZED
        assertEquals(SignValue.BOTTOM, rel.evaluate(Operation.ADD, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.ADD, SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.ADD, SignValue.PLUS, SignValue.UNINITIALIZED_VALUE));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.ADD, SignValue.TOP, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.ADD, SignValue.PLUS, SignValue.TOP));
        // Zero identity
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.ADD, SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.ADD, SignValue.MINUS, SignValue.ZERO));
        // Compound zero sign
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.ADD, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.ADD, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS));
        // Same atomic
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.ADD, SignValue.PLUS, SignValue.PLUS));
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.ADD, SignValue.MINUS, SignValue.MINUS));
        // PLUS_MINUS + PLUS_MINUS
        assertEquals(SignValue.TOP, rel.evaluate(Operation.ADD, SignValue.PLUS_MINUS, SignValue.PLUS_MINUS));
        // MINUS + ZERO_MINUS
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.ADD, SignValue.MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.ADD, SignValue.ZERO_MINUS, SignValue.MINUS));
        // PLUS + ZERO_PLUS
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.ADD, SignValue.PLUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.ADD, SignValue.ZERO_PLUS, SignValue.PLUS));
        // Compound + atomic
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.ADD, SignValue.ZERO_MINUS, SignValue.MINUS));
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.ADD, SignValue.ZERO_PLUS, SignValue.PLUS));
        // All other cases: overapproximate to TOP
        assertEquals(SignValue.TOP, rel.evaluate(Operation.ADD, SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.ADD, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.ADD, SignValue.PLUS_MINUS, SignValue.ZERO_PLUS));
    }

    @Test
    void testSub() {
        // BOTTOM and UNINITIALIZED
        assertEquals(SignValue.BOTTOM, rel.evaluate(Operation.SUB, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.SUB, SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.SUB, SignValue.PLUS, SignValue.UNINITIALIZED_VALUE));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.SUB, SignValue.TOP, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.SUB, SignValue.PLUS, SignValue.TOP));
        // Subtraction is addition with negated right
        assertEquals(SignValue.TOP, rel.evaluate(Operation.SUB, SignValue.PLUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.SUB, SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.SUB, SignValue.PLUS, SignValue.PLUS));
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.SUB, SignValue.PLUS, SignValue.ZERO));
    }

    @Test
    void testMul() {
        // BOTTOM, ZERO, UNINITIALIZED, TOP
        assertEquals(SignValue.BOTTOM, rel.evaluate(Operation.MUL, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.ZERO, rel.evaluate(Operation.MUL, SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.ZERO, rel.evaluate(Operation.MUL, SignValue.PLUS, SignValue.ZERO));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.MUL, SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.MUL, SignValue.PLUS, SignValue.UNINITIALIZED_VALUE));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.MUL, SignValue.TOP, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.MUL, SignValue.PLUS, SignValue.TOP));
        // Atomic * atomic
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.MUL, SignValue.PLUS, SignValue.PLUS));
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.MUL, SignValue.MINUS, SignValue.MINUS));
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.MUL, SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.MUL, SignValue.MINUS, SignValue.PLUS));
        // PLUS * X = X, X * PLUS = X
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.MUL, SignValue.PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.MUL, SignValue.ZERO_MINUS, SignValue.PLUS));
        // MINUS * X = -X
        assertEquals(SignValue.PLUS_MINUS, rel.evaluate(Operation.MUL, SignValue.MINUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.MUL, SignValue.MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.MUL, SignValue.MINUS, SignValue.ZERO_PLUS));
        // X * MINUS = -X
        assertEquals(SignValue.PLUS_MINUS, rel.evaluate(Operation.MUL, SignValue.PLUS_MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.MUL, SignValue.ZERO_MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.MUL, SignValue.ZERO_PLUS, SignValue.MINUS));
        // Compound cases
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.MUL, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.MUL, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.MUL, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.MUL, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.PLUS_MINUS, rel.evaluate(Operation.MUL, SignValue.PLUS_MINUS, SignValue.PLUS_MINUS));
        // Overapproximate for other compound
        assertEquals(SignValue.TOP, rel.evaluate(Operation.MUL, SignValue.ZERO_MINUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.MUL, SignValue.PLUS_MINUS, SignValue.ZERO_PLUS));
    }

    @Test
    void testDiv() {
        // BOTTOM, UNINITIALIZED, ZERO, TOP
        assertEquals(SignValue.BOTTOM, rel.evaluate(Operation.DIV, SignValue.BOTTOM, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.UNINITIALIZED_VALUE, SignValue.PLUS));
        assertEquals(SignValue.BOTTOM, rel.evaluate(Operation.DIV, SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
        assertEquals(SignValue.BOTTOM, rel.evaluate(Operation.DIV, SignValue.PLUS, SignValue.ZERO));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.TOP, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.PLUS, SignValue.TOP));
        // Division by PLUS
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.PLUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.MINUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO, rel.evaluate(Operation.DIV, SignValue.ZERO, SignValue.PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.PLUS_MINUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.ZERO_MINUS, SignValue.PLUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.ZERO_PLUS, SignValue.PLUS));
        // Division by MINUS
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO, rel.evaluate(Operation.DIV, SignValue.ZERO, SignValue.MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.PLUS_MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.ZERO_MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.ZERO_PLUS, SignValue.MINUS));
        // Division by PLUS_MINUS
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.PLUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.MINUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.ZERO, rel.evaluate(Operation.DIV, SignValue.ZERO, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.PLUS_MINUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.ZERO_MINUS, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.ZERO_PLUS, SignValue.PLUS_MINUS));
        // Division by ZERO_MINUS
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO, rel.evaluate(Operation.DIV, SignValue.ZERO, SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.PLUS_MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS));
        // Division by ZERO_PLUS
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.PLUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO, rel.evaluate(Operation.DIV, SignValue.ZERO, SignValue.ZERO_PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.PLUS_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS));
        // Special cases
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.DIV, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.ZERO_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.DIV, SignValue.ZERO_PLUS, SignValue.ZERO_MINUS));
        // All other cases: overapproximate to TOP
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.PLUS_MINUS, SignValue.ZERO_PLUS));
        assertEquals(SignValue.TOP, rel.evaluate(Operation.DIV, SignValue.ZERO_MINUS, SignValue.PLUS_MINUS));
    }

    @Test
    void testAddZeroMinusZeroMinus() {
        assertEquals(SignValue.ZERO_MINUS, rel.evaluate(Operation.ADD, SignValue.ZERO_MINUS, SignValue.ZERO_MINUS));
    }

    @Test
    void testAddZeroPlusZeroPlus() {
        assertEquals(SignValue.ZERO_PLUS, rel.evaluate(Operation.ADD, SignValue.ZERO_PLUS, SignValue.ZERO_PLUS));
    }

    @Test
    void testAddZeroMinusMinus() {
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.ADD, SignValue.ZERO_MINUS, SignValue.MINUS));
        assertEquals(SignValue.MINUS, rel.evaluate(Operation.ADD, SignValue.MINUS, SignValue.ZERO_MINUS));
    }

    @Test
    void testAddZeroPlusPlus() {
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.ADD, SignValue.ZERO_PLUS, SignValue.PLUS));
        assertEquals(SignValue.PLUS, rel.evaluate(Operation.ADD, SignValue.PLUS, SignValue.ZERO_PLUS));
    }
}
