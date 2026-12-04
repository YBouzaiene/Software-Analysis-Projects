package de.uni_passau.fim.se2.sa.sign.interpretation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SignValueTest {

    @Test
    void testToString() {
        assertEquals("⊥", SignValue.BOTTOM.toString());
        assertEquals("{–}", SignValue.MINUS.toString());
        assertEquals("{0}", SignValue.ZERO.toString());
        assertEquals("{0,–}", SignValue.ZERO_MINUS.toString());
        assertEquals("{+}", SignValue.PLUS.toString());
        assertEquals("{+,–}", SignValue.PLUS_MINUS.toString());
        assertEquals("{0,+}", SignValue.ZERO_PLUS.toString());
        assertEquals("⊤", SignValue.TOP.toString());
        assertEquals("∅", SignValue.UNINITIALIZED_VALUE.toString());
    }

    @Test
    void testGetSize() {
        for (SignValue v : SignValue.values()) {
            assertEquals(1, v.getSize());
        }
    }

    @Test
    void testJoin() {
        assertEquals(SignValue.MINUS, SignValue.MINUS.join(SignValue.MINUS));
        assertEquals(SignValue.ZERO_MINUS, SignValue.ZERO.join(SignValue.MINUS));
        assertEquals(SignValue.ZERO_MINUS, SignValue.MINUS.join(SignValue.ZERO));
        assertEquals(SignValue.PLUS_MINUS, SignValue.PLUS.join(SignValue.MINUS));
        assertEquals(SignValue.TOP, SignValue.PLUS_MINUS.join(SignValue.ZERO));
        assertEquals(SignValue.TOP, SignValue.ZERO_MINUS.join(SignValue.PLUS));
        assertEquals(SignValue.TOP, SignValue.PLUS.join(SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, SignValue.TOP.join(SignValue.MINUS));
        assertEquals(SignValue.TOP, SignValue.TOP.join(SignValue.ZERO));
        assertEquals(SignValue.TOP, SignValue.TOP.join(SignValue.PLUS));
        assertEquals(SignValue.TOP, SignValue.TOP.join(SignValue.ZERO_MINUS));
        assertEquals(SignValue.TOP, SignValue.TOP.join(SignValue.PLUS_MINUS));
        assertEquals(SignValue.TOP, SignValue.TOP.join(SignValue.ZERO_PLUS));
        assertEquals(SignValue.TOP, SignValue.TOP.join(SignValue.TOP));
    }

    @Test
    void testJoinThrowsOnUninitialized() {
        assertThrows(IllegalStateException.class, () -> SignValue.UNINITIALIZED_VALUE.join(SignValue.ZERO));
        assertThrows(IllegalStateException.class, () -> SignValue.ZERO.join(SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    void testIsLessOrEqual() {
        assertTrue(SignValue.MINUS.isLessOrEqual(SignValue.MINUS));
        assertTrue(SignValue.ZERO.isLessOrEqual(SignValue.ZERO_MINUS));
        assertTrue(SignValue.MINUS.isLessOrEqual(SignValue.ZERO_MINUS));
        assertTrue(SignValue.ZERO_MINUS.isLessOrEqual(SignValue.TOP));
        assertTrue(SignValue.PLUS.isLessOrEqual(SignValue.PLUS_MINUS));
        assertTrue(SignValue.PLUS_MINUS.isLessOrEqual(SignValue.TOP));
        assertTrue(SignValue.ZERO_PLUS.isLessOrEqual(SignValue.TOP));
        assertTrue(SignValue.TOP.isLessOrEqual(SignValue.TOP));
        assertFalse(SignValue.PLUS.isLessOrEqual(SignValue.MINUS));
        assertFalse(SignValue.ZERO.isLessOrEqual(SignValue.MINUS));
    }

    @Test
    void testIsLessOrEqualThrowsOnUninitialized() {
        assertThrows(IllegalStateException.class, () -> SignValue.UNINITIALIZED_VALUE.isLessOrEqual(SignValue.ZERO));
        assertThrows(IllegalStateException.class, () -> SignValue.ZERO.isLessOrEqual(SignValue.UNINITIALIZED_VALUE));
    }

    @Test
    void testIsZero() {
        assertTrue(SignValue.isZero(SignValue.ZERO));
        assertTrue(SignValue.isZero(SignValue.ZERO_MINUS));
        assertTrue(SignValue.isZero(SignValue.ZERO_PLUS));
        assertTrue(SignValue.isZero(SignValue.TOP));
        assertFalse(SignValue.isZero(SignValue.MINUS));
        assertFalse(SignValue.isZero(SignValue.PLUS));
        assertFalse(SignValue.isZero(SignValue.PLUS_MINUS));
    }

    @Test
    void testIsMaybeZero() {
        assertTrue(SignValue.isMaybeZero(SignValue.ZERO));
        assertTrue(SignValue.isMaybeZero(SignValue.ZERO_MINUS));
        assertTrue(SignValue.isMaybeZero(SignValue.ZERO_PLUS));
        assertTrue(SignValue.isMaybeZero(SignValue.TOP));
        assertFalse(SignValue.isMaybeZero(SignValue.MINUS));
        assertFalse(SignValue.isMaybeZero(SignValue.PLUS));
        assertFalse(SignValue.isMaybeZero(SignValue.PLUS_MINUS));
    }

    @Test
    void testIsNegative() {
        assertTrue(SignValue.isNegative(SignValue.MINUS));
        assertTrue(SignValue.isNegative(SignValue.ZERO_MINUS));
        assertTrue(SignValue.isNegative(SignValue.PLUS_MINUS));
        assertTrue(SignValue.isNegative(SignValue.TOP));
        assertFalse(SignValue.isNegative(SignValue.ZERO));
        assertFalse(SignValue.isNegative(SignValue.PLUS));
        assertFalse(SignValue.isNegative(SignValue.ZERO_PLUS));
    }

    @Test
    void testIsMaybeNegative() {
        assertTrue(SignValue.isMaybeNegative(SignValue.MINUS));
        assertTrue(SignValue.isMaybeNegative(SignValue.ZERO_MINUS));
        assertTrue(SignValue.isMaybeNegative(SignValue.PLUS_MINUS));
        assertTrue(SignValue.isMaybeNegative(SignValue.TOP));
        assertFalse(SignValue.isMaybeNegative(SignValue.ZERO));
        assertFalse(SignValue.isMaybeNegative(SignValue.PLUS));
        assertFalse(SignValue.isMaybeNegative(SignValue.ZERO_PLUS));
    }

    @Test
    void testNullChecks() {
        assertThrows(NullPointerException.class, () -> SignValue.isZero(null));
        assertThrows(NullPointerException.class, () -> SignValue.isMaybeZero(null));
        assertThrows(NullPointerException.class, () -> SignValue.isNegative(null));
        assertThrows(NullPointerException.class, () -> SignValue.isMaybeNegative(null));
    }
}
