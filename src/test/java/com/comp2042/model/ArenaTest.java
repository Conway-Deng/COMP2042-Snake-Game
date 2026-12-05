package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Checks the same collision and pickup rules for the player and robots. */
class ArenaTest {

    @Test
    void fiveSnakesAndEightCoinsStartOnDifferentCells() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD);
        assertEquals(5, arena.getSurvivors());
        List<Point> occupied = new java.util.ArrayList<>();
        for (int i = 0; i < arena.getParticipantCount(); i++) {
            for (Point cell : arena.getCells(i)) {
                assertFalse(occupied.contains(cell));
                occupied.add(cell);
            }
        }
        assertEquals(8, arena.getCoins().size());
        for (Point coin : arena.getCoins()) {
            assertFalse(occupied.contains(coin));
        }
    }

    @Test
    void headsAimingAtTheSameCoinBothCrash() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(3, 5), new Point(5, 5)), new char[]{'R', 'L'},
                List.of(new Point(4, 5), new Point(16, 16)), new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        assertEquals(Arena.Result.DRAW, arena.getResult());
        assertEquals(0, arena.getSurvivors());
        assertTrue(arena.getCoins().contains(new Point(4, 5)));
    }

    @Test
    void hittingAnOpponentsBodyLosesEvenIfTheyHaveMovedInTheSameTick() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(5, 6), new Point(6, 5)), new char[]{'U', 'R'},
                List.of(new Point(10, 10), new Point(12, 12)), new Random(1));
        arena.resolveMoves(new char[]{'U', 'R'});
        assertEquals(Arena.Result.LOST, arena.getResult());
        assertEquals(1, arena.getSurvivors());
    }

    @Test
    void playerWinsWhenTheFinalRobotHitsTheWall() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(10, 10), new Point(Arena.SIZE - 1, 5)), new char[]{'U', 'R'},
                List.of(new Point(0, 0), new Point(2, 2)), new Random(1));
        arena.resolveMoves(new char[]{'U', 'R'});
        assertEquals(Arena.Result.WON, arena.getResult());
    }

    @Test
    void aRobotAndPlayerCanGrowFromDifferentCoinsOnTheSameTick() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(3, 5), new Point(15, 5)), new char[]{'R', 'L'},
                List.of(new Point(4, 5), new Point(14, 5)), new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        assertEquals(3, arena.getCells(0).size());
        assertEquals(3, arena.getCells(1).size());
        assertEquals(2, arena.getCoins().size());
        assertFalse(arena.getCoins().contains(new Point(4, 5)));
        assertFalse(arena.getCoins().contains(new Point(14, 5)));
    }

    @Test
    void robotFavorsTheNearestCoinWhenItsRouteIsClear() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(15, 15), new Point(5, 5)), new char[]{'D', 'R'},
                List.of(new Point(5, 4), new Point(10, 5)), new Random(1));
        assertEquals('U', arena.chooseRobotTurn(1));
        arena.step('D');
        assertEquals(3, arena.getCells(1).size());
    }

    @Test
    void robotTurnsAwayFromTheWallEvenWhenTheCoinIsBehindIt() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(15, 15), new Point(3, 0)), new char[]{'D', 'U'},
                List.of(new Point(3, 2), new Point(2, 0)), new Random(1));
        assertEquals('L', arena.chooseRobotTurn(1));
    }
    @Test
    void bothMapsOfferSafeStartsAndTheIslandsHaveWalls() {
        Arena field = new Arena(ArenaMap.OPEN_FIELD);
        Arena islands = new Arena(ArenaMap.FOUR_ISLANDS);
        assertTrue(field.getWalls().isEmpty());
        assertEquals(24, islands.getWalls().size());
        for (int i = 0; i < islands.getParticipantCount(); i++) {
            for (Point cell : islands.getCells(i)) {
                assertFalse(islands.getWalls().contains(cell));
            }
        }
        for (Point coin : islands.getCoins()) {
            assertFalse(islands.getWalls().contains(coin));
        }
    }

    @Test
    void theRobotAvoidsAWallInTheMiddleOfTheBoard() {
        Arena arena = new Arena(ArenaMap.FOUR_ISLANDS,
                List.of(new Point(24, 25), new Point(8, 10)), new char[]{'U', 'R'},
                List.of(new Point(11, 10), new Point(2, 5)), new Random(1));
        assertNotEquals('R', arena.chooseRobotTurn(1));
        arena.step('U');
        assertEquals(2, arena.getSurvivors());
    }
    @Test
    void robotCrossesAheadOfAnOpponentInsteadOfTakingTheNearestCoin() {
        Arena arena = attackSetup();
        assertEquals('D', arena.chooseRobotTurn(1));
        arena.step('R');
        assertEquals(new Point(4, 4), arena.getCells(1).getLast());

        arena.step('R');
        assertEquals(Arena.Result.LOST, arena.getResult());
    }

    @Test
    void playerCanSeeTheBlockAndTurnAway() {
        Arena arena = attackSetup();
        arena.step('R');
        arena.step('U');
        assertEquals(Arena.Result.PLAYING, arena.getResult());
        assertEquals(new Point(3, 3), arena.getCells(0).getLast());
    }

    @Test
    void robotGivesUpAContestedCoinToAvoidAHeadOnCrash() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(2, 5), new Point(4, 5)), new char[]{'R', 'L'},
                List.of(new Point(3, 5), new Point(4, 3)), new Random(1));
        assertEquals('U', arena.chooseRobotTurn(1));
        arena.step('R');
        assertEquals(2, arena.getSurvivors());
        assertEquals(3, arena.getCells(0).size());
    }

    private Arena attackSetup() {
        return new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(2, 4), new Point(4, 3)), new char[]{'R', 'D'},
                List.of(new Point(5, 3), new Point(10, 10)), new Random(1));
    }
}
