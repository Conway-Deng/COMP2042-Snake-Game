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
}
