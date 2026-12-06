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
        Arena arena = new Arena();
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
        Arena arena = new Arena(List.of(new Point(3, 5), new Point(5, 5)), new char[]{'R', 'L'},
                List.of(new Point(4, 5), new Point(16, 16)), null, new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        assertEquals(Arena.Result.DRAW, arena.getResult());
        assertEquals(0, arena.getSurvivors());
        assertTrue(arena.getCoins().contains(new Point(4, 5)));
    }

    @Test
    void hittingAnOpponentsBodyLosesEvenIfTheyHaveMovedInTheSameTick() {
        Arena arena = new Arena(List.of(new Point(5, 6), new Point(6, 5)), new char[]{'U', 'R'},
                List.of(new Point(10, 10), new Point(12, 12)), null, new Random(1));
        arena.resolveMoves(new char[]{'U', 'R'});
        assertEquals(Arena.Result.LOST, arena.getResult());
        assertEquals(1, arena.getSurvivors());
    }

    @Test
    void playerWinsWhenTheFinalRobotHitsTheWall() {
        Arena arena = new Arena(List.of(new Point(10, 10), new Point(Arena.SIZE - 1, 5)), new char[]{'U', 'R'},
                List.of(new Point(0, 0), new Point(2, 2)), null, new Random(1));
        arena.resolveMoves(new char[]{'U', 'R'});
        assertEquals(Arena.Result.WON, arena.getResult());
    }

    @Test
    void aRobotAndPlayerCanGrowFromDifferentCoinsOnTheSameTick() {
        Arena arena = new Arena(List.of(new Point(3, 5), new Point(15, 5)), new char[]{'R', 'L'},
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
        Arena arena = new Arena(List.of(new Point(15, 15), new Point(5, 5)), new char[]{'D', 'R'},
                List.of(new Point(5, 4), new Point(10, 5)), null, new Random(1));
        assertEquals('U', arena.chooseRobotTurn(1));
        arena.step('D');
        assertEquals(3, arena.getCells(1).size());
    }

    @Test
    void robotTurnsAwayFromTheWallEvenWhenTheCoinIsBehindIt() {
        Arena arena = new Arena(List.of(new Point(15, 15), new Point(3, 0)), new char[]{'D', 'U'},
                List.of(new Point(3, 2), new Point(2, 0)), null, new Random(1));
        assertEquals('L', arena.chooseRobotTurn(1));
    }

    @ParameterizedTest
    @CsvSource({"0, 15, L", "39, 15, R", "15, 0, U", "15, 39, D"})
    void robotTurnsBeforeCrossingAnyOuterWall(int x, int y, char heading) {
        Point head = new Point(x, y);
        Arena arena = new Arena(List.of(new Point(28, 28), head),
                new char[]{'U', heading}, List.of(new Point(20, 20)), null, new Random(1));
        char turn = arena.chooseRobotTurn(1);
        assertNotEquals(heading, turn);
        assertNotEquals(Snake.opposite(heading), turn);

        arena.step('U');
        assertEquals(Snake.nextCell(head, turn), arena.getCells(1).getLast());
    }

    @Test
    void robotLeavesTheWallBeforeTakingACoinThatLeadsIntoADeadEnd() {
        Arena arena = new Arena(List.of(new Point(0, 1), new Point(2, 0)),
                new char[]{'L', 'L'}, List.of(new Point(1, 0)), null, new Random(1));
        char turn = arena.chooseRobotTurn(1);
        assertEquals('D', turn);

        arena.resolveMoves(new char[]{'D', turn});
        assertEquals(new Point(2, 1), arena.getCells(1).getLast());
        assertTrue(arena.getCoins().contains(new Point(1, 0)));
    }

    @Test
    void robotLeavesARepeatedRouteEvenWhenItSeemsCloserToACoin() {
        Arena arena = new Arena(List.of(new Point(29, 30), new Point(4, 3)),
                new char[]{'U', 'R'}, List.of(new Point(8, 3)), null, new Random(1));
        for (char turn : new char[]{'R', 'D', 'L', 'U', 'R', 'D', 'L', 'U'}) {
            arena.resolveMoves(new char[]{'U', turn});
        }

        arena.step('U');
        assertEquals(new Point(4, 2), arena.getCells(1).getLast());
    }

    @Test
    void aFullyBoxedInRobotDropsCoinsAndTheMatchEnds() {
        Arena arena = new Arena(List.of(new Point(0, 1), new Point(0, 0)),
                new char[]{'L', 'L'}, List.of(new Point(8, 8)), null, new Random(1));
        arena.step('D');

        assertEquals(Arena.Result.WON, arena.getResult());
        assertTrue(arena.getCells(1).isEmpty());
        assertTrue(arena.getCoins().contains(new Point(0, 0)));
    }
    @Test
    void arenaHasNoInternalBarriers() {
        Arena arena = new Arena();
        assertTrue(arena.getWalls().isEmpty());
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
        Arena arena = new Arena(List.of(new Point(2, 5), new Point(4, 5)), new char[]{'R', 'L'},
                List.of(new Point(3, 5), new Point(4, 3)), null, new Random(1));
        assertEquals('U', arena.chooseRobotTurn(1));
        arena.step('R');
        assertEquals(2, arena.getSurvivors());
        assertEquals(3, arena.getCells(0).size());
    }

    @Test
    void aRobotCanTargetAnotherRobotRatherThanTheDistantPlayer() {
        Arena arena = new Arena(List.of(new Point(30, 30), new Point(4, 3), new Point(2, 4)), new char[]{'U', 'D', 'R'},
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
    void robotsChooseIndependentlyAndCrashWhenTheyAimAtTheSameCell() {
        Arena arena = new Arena(List.of(new Point(2, 4), new Point(4, 3), new Point(30, 30), new Point(4, 5)),
                new char[]{'R', 'L', 'U', 'R'}, List.of(new Point(5, 3), new Point(6, 5)), null, new Random(1));

        assertEquals('D', arena.chooseRobotTurn(1));
        assertEquals('U', arena.chooseRobotTurn(3));
        arena.step('R');

        assertTrue(arena.getCells(1).isEmpty());
        assertTrue(arena.getCells(3).isEmpty());
    }

    @Test
    void robotApproachesTheShortestRivalRatherThanTheCloserLargerOne() {
        Arena arena = new Arena(List.of(new Point(12, 12), new Point(10, 11), new Point(7, 11)),
                new char[]{'U', 'U', 'L'}, List.of(new Point(12, 11)), null, new Random(1),
                java.util.Map.of(ArenaItem.DIAMOND, new Point(10, 10)));
        arena.resolveMoves(new char[]{'U', 'U', 0});

        assertEquals(4, arena.getCells(1).size());
        assertEquals(3, arena.getCells(0).size());
        assertEquals(2, arena.getCells(2).size());
        assertEquals('L', arena.chooseRobotTurn(1));
    }

    @Test
    void foragerTakesASafeCoinWhileHunterWouldCutOffTheRival() {
        Arena arena = new Arena(List.of(new Point(2, 4), new Point(30, 30), new Point(4, 3)), new char[]{'R', 'U', 'D'},
                List.of(new Point(5, 3), new Point(10, 10)), null, new Random(1));
        assertEquals('R', arena.chooseRobotTurn(2));
    }

    @Test
    void robotDoesNotTurnTowardAnUnseenCoin() {
        Arena arena = new Arena(List.of(new Point(30, 30), new Point(10, 10)), new char[]{'U', 'U'},
                List.of(new Point(21, 10), new Point(30, 25)), null, new Random(1));
        assertEquals('U', arena.chooseRobotTurn(1));
    }

    @Test
    void robotTakesANearbyMagnetBeforeAnAdjacentCoin() {
        Arena arena = new Arena(List.of(new Point(30, 30), new Point(10, 10)), new char[]{'U', 'R'},
                List.of(new Point(10, 9), new Point(30, 25)), new Point(12, 10), new Random(1));
        arena.step('U');
        assertEquals(new Point(11, 10), arena.getCells(1).getLast());
        assertTrue(arena.getCoins().contains(new Point(10, 9)));
        arena.step('U');
        assertEquals(1, arena.getMagnetOwner());
        assertTrue(arena.getCoins().contains(new Point(10, 9)));
    }

    @Test
    void coinSeekingRobotCutsOffASmallerRivalInsteadOfTakingACoin() {
        Arena arena = new Arena(List.of(new Point(1, 4), new Point(30, 30), new Point(5, 3)), new char[]{'R', 'U', 'L'},
                List.of(new Point(4, 3), new Point(3, 3)), null, new Random(1));
        arena.resolveMoves(new char[]{'R', 'U', 'L'});
        assertEquals(3, arena.getCells(2).size());
        assertEquals(2, arena.getCells(0).size());
        assertEquals('D', arena.chooseRobotTurn(2));
    }

    @Test
    void robotLeavesTheCoinAndMagnetWhenALongerRivalIsClose() {
        Arena arena = new Arena(List.of(new Point(1, 4), new Point(5, 3)), new char[]{'R', 'L'},
                List.of(new Point(2, 4), new Point(3, 3)), new Point(4, 4), new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        assertEquals(3, arena.getCells(0).size());
        assertEquals(2, arena.getCells(1).size());
        assertEquals('U', arena.chooseRobotTurn(1));
    }

    @Test
    void cameraCanKeepTheLastPlayerPositionAfterACrash() {
        Arena arena = new Arena(List.of(new Point(0, 5), new Point(20, 20)), new char[]{'L', 'U'},
                List.of(new Point(2, 8), new Point(18, 18)), null, new Random(1));
        arena.resolveMoves(new char[]{'L', 'U'});
        assertEquals(Arena.Result.LOST, arena.getResult());
        assertEquals(new Point(0, 5), arena.getPlayerHead());
    }

    private Arena attackSetup() {
        return new Arena(List.of(new Point(2, 4), new Point(4, 3)), new char[]{'R', 'D'},
                List.of(new Point(5, 3), new Point(10, 10)), null, new Random(1));
    }
    @ParameterizedTest
    @CsvSource({"U, 0, -1", "D, 0, 1", "L, -1, 0", "R, 1, 0"})
    void magnetCollectsTheFullForwardAreaInEveryDirection(char heading, int dx, int dy) {
        Point head = new Point(12, 12);
        Point forwardLeft = new Point(head.x + 3 * dx - 3 * dy, head.y + 3 * dy + 3 * dx);
        Point forwardRight = new Point(head.x + 3 * dx + 3 * dy, head.y + 3 * dy - 3 * dx);
        Point directlySideways = new Point(head.x - 3 * dy, head.y + 3 * dx);
        Point behind = new Point(head.x - dx - dy, head.y - dy + dx);
        Point tooFarForward = new Point(head.x + 4 * dx, head.y + 4 * dy);
        Point tooFarSideways = new Point(head.x + dx - 4 * dy, head.y + dy + 4 * dx);
        Arena arena = new Arena(List.of(new Point(head.x - dx, head.y - dy), new Point(33, 33)),
                new char[]{heading, 'L'}, List.of(forwardLeft, forwardRight, directlySideways,
                behind, tooFarForward, tooFarSideways), head, new Random(1));
        arena.resolveMoves(new char[]{heading, 'L'});

        assertEquals(0, arena.getMagnetOwner());
        assertEquals(5, arena.getCells(0).size());
        assertFalse(arena.getCoins().contains(forwardLeft));
        assertFalse(arena.getCoins().contains(forwardRight));
        assertFalse(arena.getCoins().contains(directlySideways));
        assertTrue(arena.getCoins().containsAll(List.of(behind, tooFarForward, tooFarSideways)));
    }

    @Test
    void turningRotatesTheMagnetWhileItIsActive() {
        Point aroundCorner = new Point(8, 8);
        Point onTurn = new Point(10, 9);
        Arena arena = new Arena(List.of(new Point(9, 10), new Point(30, 30)), new char[]{'R', 'L'},
                List.of(aroundCorner, onTurn), new Point(10, 10), new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        // A coin directly to the left of the head is already in range.
        assertEquals(3, arena.getCells(0).size());
        assertTrue(arena.getCoins().contains(aroundCorner));
        assertFalse(arena.getCoins().contains(onTurn));

        arena.resolveMoves(new char[]{'U', 'L'});
        assertEquals(4, arena.getCells(0).size());
        assertFalse(arena.getCoins().contains(aroundCorner));
        assertEquals(0, arena.getMagnetOwner());
    }

    @Test
    void robotMagnetCollectsAnAdjacentCoinOnThePickupTurn() {
        Arena arena = new Arena(List.of(new Point(20, 12), new Point(3, 5)), new char[]{'L', 'R'},
                List.of(new Point(5, 5), new Point(16, 16)), new Point(4, 5), new Random(1));
        arena.resolveMoves(new char[]{'L', 'R'});

        assertEquals(1, arena.getMagnetOwner());
        assertEquals(3, arena.getCells(1).size());
        assertFalse(arena.getCoins().contains(new Point(5, 5)));
    }

    @Test
    void magnetTimesOutEvenWhenNoCoinEverComesInRange() {
        Point farCoin = new Point(12, 10);
        Arena arena = new Arena(List.of(new Point(3, 5), new Point(38, 30)), new char[]{'R', 'L'},
                List.of(farCoin, new Point(16, 16)), new Point(4, 5), new Random(1));
        arena.resolveMoves(new char[]{'R', 'L'});
        for (int i = 0; i < 16; i++) {
            arena.resolveMoves(new char[]{'R', 'L'});
        }
        assertEquals(0, arena.getMagnetOwner());
        arena.resolveMoves(new char[]{'R', 'L'});
        assertEquals(-1, arena.getMagnetOwner());
        assertTrue(arena.getCoins().contains(farCoin));
        assertNull(arena.getMagnet());
    }

    @Test
    void eliminatedRobotReleasesTheMagnet() {
        Arena arena = new Arena(List.of(new Point(10, 10), new Point(38, 4), new Point(20, 20)),
                new char[]{'R', 'R', 'L'}, List.of(new Point(22, 29)), new Point(39, 4), new Random(1));
        arena.resolveMoves(new char[]{'R', 'R', 'L'});
        assertEquals(1, arena.getMagnetOwner());
        arena.resolveMoves(new char[]{'R', 'R', 'L'});
        assertTrue(arena.getCells(1).isEmpty());
        assertEquals(-1, arena.getMagnetOwner());
        assertEquals(Arena.Result.PLAYING, arena.getResult());
    }

    @Test
    void aRobotDiesOnThePlayersTailAndItsCoinsCanBeCollected() {
        Arena arena = new Arena(List.of(new Point(6, 6), new Point(5, 5), new Point(20, 20)),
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
