package com.comp2042.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.Point;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Checks the same collision and pickup rules for the player and robots. */
class ArenaTest {

    @Test
    void fiveSnakesAndFourteenCoinsStartOnDifferentCells() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD);
        assertEquals(5, arena.getSurvivors());
        List<Point> occupied = new java.util.ArrayList<>();
        for (int i = 0; i < arena.getParticipantCount(); i++) {
            for (Point cell : arena.getCells(i)) {
                assertFalse(occupied.contains(cell));
                occupied.add(cell);
            }
        }
        assertEquals(14, arena.getCoins().size());
        for (Point coin : arena.getCoins()) {
            assertFalse(occupied.contains(coin));
        }
    }

    @Test
    void headsAimingAtTheSameCoinBothCrash() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(3, 5), new Point(5, 5)), new char[]{'R', 'L'},
                List.of(new Point(4, 5), new Point(16, 16)), null, new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        assertEquals(Arena.Result.DRAW, arena.getResult());
        assertEquals(0, arena.getSurvivors());
        assertTrue(arena.getCoins().contains(new Point(4, 5)));
    }

    @Test
    void hittingAnOpponentsBodyLosesEvenIfTheyHaveMovedInTheSameTick() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(5, 6), new Point(6, 5)), new char[]{'U', 'R'},
                List.of(new Point(10, 10), new Point(12, 12)), null, new Random(1));
        arena.resolveMoves(new char[]{'U', 'R'});
        assertEquals(Arena.Result.LOST, arena.getResult());
        assertEquals(1, arena.getSurvivors());
    }

    @Test
    void playerWinsWhenTheFinalRobotHitsTheWall() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(10, 10), new Point(Arena.SIZE - 1, 5)), new char[]{'U', 'R'},
                List.of(new Point(0, 0), new Point(2, 2)), null, new Random(1));
        arena.resolveMoves(new char[]{'U', 'R'});
        assertEquals(Arena.Result.WON, arena.getResult());
    }

    @Test
    void aRobotAndPlayerCanGrowFromDifferentCoinsOnTheSameTick() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(3, 5), new Point(15, 5)), new char[]{'R', 'L'},
                List.of(new Point(4, 5), new Point(14, 5)), null, new Random(1));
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
                List.of(new Point(5, 4), new Point(10, 5)), null, new Random(1));
        assertEquals('U', arena.chooseRobotTurn(1));
        arena.step('D', false);
        assertEquals(3, arena.getCells(1).size());
    }

    @Test
    void robotTurnsAwayFromTheWallEvenWhenTheCoinIsBehindIt() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(15, 15), new Point(3, 0)), new char[]{'D', 'U'},
                List.of(new Point(3, 2), new Point(2, 0)), null, new Random(1));
        assertEquals('L', arena.chooseRobotTurn(1));
    }

    @ParameterizedTest
    @CsvSource({"0, 15, L", "39, 15, R", "15, 0, U", "15, 39, D"})
    void robotTurnsBeforeCrossingAnyOuterWall(int x, int y, char heading) {
        Point head = new Point(x, y);
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(28, 28), head),
                new char[]{'U', heading}, List.of(new Point(20, 20)), null, new Random(1));
        char turn = arena.chooseRobotTurn(1);
        assertNotEquals(heading, turn);
        assertNotEquals(Snake.opposite(heading), turn);

        arena.step('U', false);
        assertEquals(Snake.nextCell(head, turn), arena.getCells(1).getLast());
    }

    @Test
    void robotLeavesTheWallBeforeTakingACoinThatLeadsIntoADeadEnd() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(0, 1), new Point(2, 0)),
                new char[]{'L', 'L'}, List.of(new Point(1, 0)), null, new Random(1));
        char turn = arena.chooseRobotTurn(1);
        assertEquals('D', turn);

        arena.resolveMoves(new char[]{'D', turn});
        assertEquals(new Point(2, 1), arena.getCells(1).getLast());
        assertTrue(arena.getCoins().contains(new Point(1, 0)));
    }

    @Test
    void robotLeavesARepeatedRouteEvenWhenItSeemsCloserToACoin() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(29, 30), new Point(4, 3)),
                new char[]{'U', 'R'}, List.of(new Point(8, 3)), null, new Random(1));
        for (char turn : new char[]{'R', 'D', 'L', 'U', 'R', 'D', 'L', 'U'}) {
            arena.resolveMoves(new char[]{'U', turn});
        }

        arena.step('U', false);
        assertEquals(new Point(4, 2), arena.getCells(1).getLast());
    }

    @Test
    void aFullyBoxedInRobotDropsCoinsAndTheMatchEnds() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(0, 1), new Point(0, 0)),
                new char[]{'L', 'L'}, List.of(new Point(8, 8)), null, new Random(1));
        arena.step('D', false);

        assertEquals(Arena.Result.WON, arena.getResult());
        assertTrue(arena.getCells(1).isEmpty());
        assertTrue(arena.getCoins().contains(new Point(0, 0)));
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
                List.of(new Point(24, 25), new Point(11, 12)), new char[]{'U', 'R'},
                List.of(new Point(14, 12), new Point(2, 5)), null, new Random(1));
        assertNotEquals('R', arena.chooseRobotTurn(1));
        arena.step('U', false);
        assertEquals(2, arena.getSurvivors());
    }
    @Test
    void robotCrossesAheadOfAnOpponentInsteadOfTakingTheNearestCoin() {
        Arena arena = attackSetup();
        assertEquals('D', arena.chooseRobotTurn(1));
        arena.step('R', false);
        assertEquals(new Point(4, 4), arena.getCells(1).getLast());

        arena.step('R', false);
        assertEquals(Arena.Result.LOST, arena.getResult());
    }

    @Test
    void playerCanSeeTheBlockAndTurnAway() {
        Arena arena = attackSetup();
        arena.step('R', false);
        arena.step('U', false);
        assertEquals(Arena.Result.PLAYING, arena.getResult());
        assertEquals(new Point(3, 3), arena.getCells(0).getLast());
    }

    @Test
    void robotGivesUpAContestedCoinToAvoidAHeadOnCrash() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(2, 5), new Point(4, 5)), new char[]{'R', 'L'},
                List.of(new Point(3, 5), new Point(4, 3)), null, new Random(1));
        assertEquals('U', arena.chooseRobotTurn(1));
        arena.step('R', false);
        assertEquals(2, arena.getSurvivors());
        assertEquals(3, arena.getCells(0).size());
    }

    @Test
    void aRobotCanTargetAnotherRobotRatherThanTheDistantPlayer() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD,
                List.of(new Point(30, 30), new Point(4, 3), new Point(2, 4)), new char[]{'U', 'D', 'R'},
                List.of(new Point(5, 3), new Point(10, 10)), null, new Random(1));
        char interception = arena.chooseRobotTurn(1);
        assertEquals('D', interception);
        arena.resolveMoves(new char[]{'U', interception, 'R'});
        arena.resolveMoves(new char[]{'U', 'D', 'R'});

        assertTrue(arena.getCells(2).isEmpty());
        assertEquals(new Point(30, 28), arena.getPlayerHead());
        assertEquals(2, arena.getSurvivors());
        assertEquals(Arena.Result.PLAYING, arena.getResult());
        assertTrue(arena.getCoins().contains(new Point(3, 4)));
    }

    @Test
    void foragerTakesASafeCoinWhileHunterWouldCutOffTheRival() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD,
                List.of(new Point(2, 4), new Point(30, 30), new Point(4, 3)), new char[]{'R', 'U', 'D'},
                List.of(new Point(5, 3), new Point(10, 10)), null, new Random(1));
        assertEquals('R', arena.chooseRobotTurn(2));
    }

    @Test
    void robotDoesNotTurnTowardAnUnseenCoin() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD,
                List.of(new Point(30, 30), new Point(10, 10)), new char[]{'U', 'U'},
                List.of(new Point(21, 10), new Point(30, 25)), null, new Random(1));
        assertEquals('U', arena.chooseRobotTurn(1));
    }

    @Test
    void robotTakesANearbyMagnetBeforeAnAdjacentCoin() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD,
                List.of(new Point(30, 30), new Point(10, 10)), new char[]{'U', 'R'},
                List.of(new Point(10, 9), new Point(30, 25)), new Point(12, 10), new Random(1));
        arena.step('U', false);
        assertEquals(new Point(11, 10), arena.getCells(1).getLast());
        arena.step('U', false);
        assertEquals(1, arena.getMagnetOwner());
        assertTrue(arena.getCoins().contains(new Point(10, 9)));
    }

    @Test
    void coinSeekingRobotCutsOffASmallerRivalInsteadOfTakingACoin() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD,
                List.of(new Point(1, 4), new Point(30, 30), new Point(5, 3)), new char[]{'R', 'U', 'L'},
                List.of(new Point(4, 3), new Point(3, 3)), null, new Random(1));
        arena.resolveMoves(new char[]{'R', 'U', 'L'});
        assertEquals(3, arena.getCells(2).size());
        assertEquals(2, arena.getCells(0).size());
        assertEquals('D', arena.chooseRobotTurn(2));
    }

    @Test
    void robotLeavesTheCoinAndMagnetWhenALongerRivalIsClose() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD,
                List.of(new Point(1, 4), new Point(5, 3)), new char[]{'R', 'L'},
                List.of(new Point(2, 4), new Point(3, 3)), new Point(4, 4), new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        assertEquals(3, arena.getCells(0).size());
        assertEquals(2, arena.getCells(1).size());
        assertEquals('U', arena.chooseRobotTurn(1));
    }

    @Test
    void cameraCanKeepTheLastPlayerPositionAfterACrash() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD,
                List.of(new Point(0, 5), new Point(20, 20)), new char[]{'L', 'U'},
                List.of(new Point(2, 8), new Point(18, 18)), null, new Random(1));
        arena.resolveMoves(new char[]{'L', 'U'});
        assertEquals(Arena.Result.LOST, arena.getResult());
        assertEquals(new Point(0, 5), arena.getPlayerHead());
    }

    private Arena attackSetup() {
        return new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(2, 4), new Point(4, 3)), new char[]{'R', 'D'},
                List.of(new Point(5, 3), new Point(10, 10)), null, new Random(1));
    }
    @Test
    void playerCanPullACoinAwayFromARobotBeforeItMoves() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(3, 5), new Point(8, 5)), new char[]{'R', 'L'},
                List.of(new Point(6, 5), new Point(16, 16)), new Point(4, 5), new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        assertEquals(0, arena.getMagnetOwner());
        arena.step('R', true);
        assertEquals(-1, arena.getMagnetOwner());
        assertEquals(3, arena.getCells(0).size());
        assertEquals(2, arena.getCells(1).size());
    }

    @Test
    void robotCanPickUpAndPullTheSamePowerUpOnThePlayer() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(8, 5), new Point(3, 5)), new char[]{'L', 'R'},
                List.of(new Point(6, 5), new Point(16, 16)), new Point(4, 5), new Random(1));
        arena.resolveMoves(new char[]{'L', 'R'});
        assertEquals(1, arena.getMagnetOwner());
        arena.step('L', false);
        assertEquals(-1, arena.getMagnetOwner());
        assertEquals(2, arena.getCells(0).size());
        assertEquals(3, arena.getCells(1).size());
    }

    @Test
    void aPullWithNoCoinInRangeKeepsTheCharge() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD, List.of(new Point(3, 5), new Point(18, 5)), new char[]{'R', 'L'},
                List.of(new Point(12, 10), new Point(16, 16)), new Point(4, 5), new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        arena.step('R', true);
        assertEquals(0, arena.getMagnetOwner());
        assertTrue(arena.getCoins().contains(new Point(12, 10)));
    }

    @Test
    void aRobotDiesOnThePlayersTailAndItsCoinsCanBeCollected() {
        Arena arena = new Arena(ArenaMap.OPEN_FIELD,
                List.of(new Point(6, 6), new Point(5, 5), new Point(20, 20)),
                new char[]{'R', 'D', 'U'}, List.of(new Point(16, 16), new Point(17, 17)),
                null, new Random(1));

        arena.resolveMoves(new char[]{'R', 'D', 'U'});

        assertTrue(arena.getCells(1).isEmpty());
        assertEquals(2, arena.getSurvivors());
        assertTrue(arena.getCoins().contains(new Point(5, 4)));
        assertTrue(arena.getCoins().contains(new Point(5, 5)));
        arena.resolveMoves(new char[]{'U', 'D', 'U'});
        arena.resolveMoves(new char[]{'L', 'D', 'U'});
        arena.resolveMoves(new char[]{'L', 'D', 'U'});

        assertEquals(3, arena.getCells(0).size());
        assertFalse(arena.getCoins().contains(new Point(5, 5)));
        assertTrue(arena.getCoins().contains(new Point(5, 4)));
    }
}
