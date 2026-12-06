package com.comp2042.controller;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Checks which direction keys the game accepts. */
class GameControllerTest {
    /** Checks the four combinations that would reverse the snake. */
    @Test
    void rejectsEveryOppositeDirection() {
        assertFalse(GameController.isValidTurn(KeyCode.UP, KeyCode.DOWN));
        assertFalse(GameController.isValidTurn(KeyCode.DOWN, KeyCode.UP));
        assertFalse(GameController.isValidTurn(KeyCode.LEFT, KeyCode.RIGHT));
        assertFalse(GameController.isValidTurn(KeyCode.RIGHT, KeyCode.LEFT));
    }

    /** Checks a legal turn and a key reserved for pausing. */
    @Test
    void acceptsPerpendicularTurnsAndRejectsNonArrowKeys() {
        assertTrue(GameController.isValidTurn(KeyCode.LEFT, KeyCode.DOWN));
        assertFalse(GameController.isValidTurn(KeyCode.LEFT, KeyCode.P));
    }

    /** Holding Left may be followed by Up, but a second turn waits for the next move. */
    @Test
    void aRepeatedHeadingLeavesOneTurnForThisMove() {
        KeyCode lastMove = KeyCode.LEFT;
        KeyCode selected = GameController.directionAfterPress(lastMove, lastMove, KeyCode.LEFT);
        selected = GameController.directionAfterPress(lastMove, selected, KeyCode.UP);
        assertEquals(KeyCode.UP, selected);
        assertEquals(KeyCode.UP, GameController.directionAfterPress(lastMove, selected, KeyCode.RIGHT));

        lastMove = selected;
        assertEquals(KeyCode.RIGHT, GameController.directionAfterPress(lastMove, selected, KeyCode.RIGHT));
    }

    /** A reverse arrow cannot start or resume the timer. */
    @Test
    void aReverseArrowGivesTheControllerNoDirectionToPlay() {
        assertNull(GameController.directionAfterPress(KeyCode.LEFT, KeyCode.LEFT, KeyCode.RIGHT));
        assertNull(GameController.directionAfterPress(KeyCode.UP, KeyCode.UP, KeyCode.DOWN));
        assertEquals(KeyCode.UP, GameController.directionAfterPress(KeyCode.UP, KeyCode.UP, KeyCode.UP));
    }

    /** Checks that letter and arrow controls share the same turn rules. */
    @Test
    void wasdUsesTheSameDirectionsAndCannotReverse() {
        assertEquals(KeyCode.UP, GameController.steeringKey(KeyCode.W));
        assertEquals(KeyCode.LEFT, GameController.steeringKey(KeyCode.A));
        assertEquals(KeyCode.DOWN, GameController.steeringKey(KeyCode.S));
        assertEquals(KeyCode.RIGHT, GameController.steeringKey(KeyCode.D));
        assertEquals(KeyCode.P, GameController.steeringKey(KeyCode.P));
        assertNull(GameController.directionAfterPress(KeyCode.UP, KeyCode.UP,
                GameController.steeringKey(KeyCode.S)));
        assertEquals(KeyCode.LEFT, GameController.directionAfterPress(KeyCode.UP, KeyCode.UP,
                GameController.steeringKey(KeyCode.A)));
    }
}
