package de.uni_passau.fim.se2.sa.sign.lattice;

import de.uni_passau.fim.se2.sa.sign.interpretation.SignValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SignLatticeTest {

    private final SignLattice lattice = new SignLattice();

    @Test
    void testTopAndBottom() {
        assertEquals(SignValue.TOP, lattice.top());
        assertEquals(SignValue.BOTTOM, lattice.bottom());
    }

    @Test
    void testJoin() {
        assertEquals(SignValue.MINUS, lattice.join(SignValue.MINUS, SignValue.MINUS));
        assertEquals(SignValue.ZERO_MINUS, lattice.join(SignValue.ZERO, SignValue.MINUS));
        assertEquals(SignValue.PLUS_MINUS, lattice.join(SignValue.PLUS, SignValue.MINUS));
        assertEquals(SignValue.TOP, lattice.join(SignValue.PLUS_MINUS, SignValue.ZERO));
        assertEquals(SignValue.TOP, lattice.join(SignValue.ZERO_MINUS, SignValue.PLUS));
        assertEquals(SignValue.TOP, lattice.join(SignValue.PLUS, SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, lattice.join(SignValue.TOP, SignValue.MINUS));
        assertEquals(SignValue.TOP, lattice.join(SignValue.TOP, SignValue.ZERO));
        assertEquals(SignValue.TOP, lattice.join(SignValue.TOP, SignValue.PLUS));
        assertEquals(SignValue.TOP, lattice.join(SignValue.TOP, SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, lattice.join(SignValue.TOP, SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, lattice.join(SignValue.TOP, SignValue.ZERO_PLUS));
        assertEquals(SignValue.TOP, lattice.join(SignValue.TOP, SignValue.TOP));
    }

    @Test
    void testJoinThrowsOnUninitialized() {
        assertThrows(IllegalArgumentException.class, () -> lattice.join(SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
        assertThrows(IllegalArgumentException.class, () -> lattice.join(SignValue.ZERO, SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    void testIsLessOrEqual() {
        assertTrue(lattice.isLessOrEqual(SignValue.MINUS, SignValue.MINUS));
        assertTrue(lattice.isLessOrEqual(SignValue.ZERO, SignValue.ZERO_MINUS));
        assertTrue(lattice.isLessOrEqual(SignValue.MINUS, SignValue.ZERO_MINUS));
        assertTrue(lattice.isLessOrEqual(SignValue.ZERO_MINUS, SignValue.TOP));
        assertTrue(lattice.isLessOrEqual(SignValue.PLUS, SignValue.PLUS_MINUS));
        assertTrue(lattice.isLessOrEqual(SignValue.PLUS_MINUS, SignValue.TOP));
        assertTrue(lattice.isLessOrEqual(SignValue.ZERO_PLUS, SignValue.TOP));
        assertTrue(lattice.isLessOrEqual(SignValue.TOP, SignValue.TOP));
        assertFalse(lattice.isLessOrEqual(SignValue.PLUS, SignValue.MINUS));
        assertFalse(lattice.isLessOrEqual(SignValue.ZERO, SignValue.MINUS));
    }

    @Test
    void testIsLessOrEqualThrowsOnUninitialized() {
        assertThrows(IllegalArgumentException.class, () -> lattice.isLessOrEqual(SignValue.UNINITIALIZED_VALUE, SignValue.ZERO));
        assertThrows(IllegalArgumentException.class, () -> lattice.isLessOrEqual(SignValue.ZERO, SignValue.UNINITIALIZED_VALUE));
    }
}
