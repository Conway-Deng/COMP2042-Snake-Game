package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the holder and timer shared by Arena pickups. */
class PickupEffectTest {
    @Test
    void effectReturnsToNoOwnerAtExpiry() {
        PickupEffect effect = new PickupEffect();
        assertEquals(-1, effect.owner());
        assertFalse(effect.heldBy(-1));
        effect.activate(0, 2);
        assertTrue(effect.heldBy(0));
        assertEquals(-1, effect.endTurn());
        assertTrue(effect.heldBy(0));
        assertEquals(0, effect.endTurn());
        assertEquals(-1, effect.owner());
        assertEquals(-1, effect.endTurn());
    }

    @Test
    void clearingOneHolderDoesNotClearAnotherEffect() {
        PickupEffect magnet = new PickupEffect();
        PickupEffect helmet = new PickupEffect();
        magnet.activate(0, 18);
        helmet.activate(2, 12);
        assertFalse(helmet.clearFor(0));
        assertTrue(magnet.clearFor(0));
        assertEquals(-1, magnet.owner());
        assertEquals(2, helmet.owner());
    }
}
