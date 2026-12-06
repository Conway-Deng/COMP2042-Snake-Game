package com.comp2042.model;

import java.awt.Point;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArenaItemTest {
    private Arena match(Point player, Point robot, Map<ArenaItem, Point> items) {
        return new Arena(List.of(player, robot), new char[]{'R', 'R'},
                List.of(new Point(34, 32)), null, new Random(7), items);
    }

    @Test
    void diamondAddsTwoSegmentsAndTheTailUnrollsOnTheNextMove() {
        Arena arena = match(new Point(4, 4), new Point(18, 20),
                Map.of(ArenaItem.DIAMOND, new Point(5, 4)));
        arena.resolveMoves(new char[]{'R', 'R'});
        assertEquals(4, arena.getCells(0).size());
        assertNull(arena.getItemPosition(ArenaItem.DIAMOND));
        arena.resolveMoves(new char[]{'D', 'R'});
        assertEquals(4, arena.getCells(0).stream().distinct().count());
    }

    @Test
    void arenaTreatsThePlayersOwnTailAsOccupiedAtTheStartOfTheMove() {
        Arena arena = match(new Point(4, 4), new Point(18, 20),
                Map.of(ArenaItem.DIAMOND, new Point(5, 4)));
        for (char direction : new char[]{'R', 'D', 'L'}) {
            arena.resolveMoves(new char[]{direction, 'R'});
        }
        assertEquals(new Point(4, 4), arena.getCells(0).getFirst());
        arena.resolveMoves(new char[]{'U', 'R'});
        assertEquals(Arena.Result.LOST, arena.getResult());
    }

    @Test
    void aProtectedRobotCanCrossThePlayersTail() {
        Arena arena = new Arena(List.of(new Point(6, 6), new Point(5, 4)), new char[]{'R', 'D'},
                List.of(new Point(34, 32)), null, new Random(7),
                Map.of(ArenaItem.HELMET, new Point(5, 5)));
        arena.resolveMoves(new char[]{0, 'D'});
        assertTrue(arena.helmetActive(1));
        arena.resolveMoves(new char[]{'R', 'D'});
        assertEquals(new Point(5, 6), arena.getCells(1).getLast());
        assertEquals(2, arena.getSurvivors());
    }

    @Test
    void helmetBlocksRepeatedWallHitsAndAllowsASideTurn() {
        Arena arena = match(new Point(38, 5), new Point(5, 20),
                Map.of(ArenaItem.HELMET, new Point(39, 5)));
        arena.resolveMoves(new char[]{'R', 'R'});
        assertTrue(arena.helmetActive(0));
        arena.resolveMoves(new char[]{'R', 'R'});
        assertEquals(new Point(39, 5), arena.getPlayerHead());
        assertTrue(arena.helmetActive(0));
        arena.resolveMoves(new char[]{'R', 'R'});
        assertEquals(new Point(39, 5), arena.getPlayerHead());
        assertTrue(arena.helmetActive(0));
        arena.resolveMoves(new char[]{'D', 'R'});
        assertEquals(new Point(39, 6), arena.getPlayerHead());
    }

    @Test
    void helmetCrossesMultipleRivalSegmentsAndSurvivesExpiryInFreeSpace() {
        Arena arena = crossRivalWithHelmet();
        arena.resolveMoves(new char[]{'D', 0});
        for (int i = 0; i < 9; i++) {
            arena.resolveMoves(new char[]{'D', 0});
        }
        assertFalse(arena.helmetActive(0));
        assertEquals(new Point(6, 15), arena.getPlayerHead());
        assertEquals(Arena.Result.PLAYING, arena.getResult());
    }

    @Test
    void expiryEliminatesASnakeStillOverlappingARival() {
        Arena arena = crossRivalWithHelmet();
        for (int i = 0; i < 9; i++) {
            arena.resolveMoves(new char[]{0, 0});
            assertTrue(arena.helmetActive(0));
        }
        arena.resolveMoves(new char[]{0, 0});
        assertEquals(Arena.Result.LOST, arena.getResult());
        assertFalse(arena.helmetActive(0));
        assertFalse(arena.getCoins().contains(new Point(6, 5)));
    }

    /** Creates a shielded player inside a rival's longer body. */
    private Arena crossRivalWithHelmet() {
        Arena arena = match(new Point(4, 4), new Point(6, 5),
                Map.of(ArenaItem.HELMET, new Point(4, 5), ArenaItem.DIAMOND, new Point(7, 5)));
        arena.resolveMoves(new char[]{'D', 'R'});
        assertTrue(arena.helmetActive(0));
        for (int x = 5; x <= 6; x++) {
            arena.resolveMoves(new char[]{'R', 0});
            assertEquals(new Point(x, 5), arena.getPlayerHead());
            assertTrue(arena.getCells(1).contains(arena.getPlayerHead()));
            assertTrue(arena.helmetActive(0));
        }
        return arena;
    }

    @Test
    void helmetDoesNotStopAHeadOnCollision() {
        Arena duel = new Arena(List.of(new Point(4, 4), new Point(8, 4)), new char[]{'R', 'L'},
                List.of(new Point(34, 32)), null, new Random(7),
                Map.of(ArenaItem.HELMET, new Point(5, 4)));
        duel.resolveMoves(new char[]{'R', 'L'});
        duel.resolveMoves(new char[]{'R', 'L'});
        assertEquals(Arena.Result.DRAW, duel.getResult());
    }

    @Test
    void unusedProtectionExpiresAfterTwelveTicks() {
        Arena arena = match(new Point(4, 4), new Point(4, 20),
                Map.of(ArenaItem.HELMET, new Point(5, 4)));
        arena.resolveMoves(new char[]{'R', 'R'});
        for (int i = 0; i < 11; i++) {
            arena.resolveMoves(new char[]{'R', 'R'});
        }
        assertTrue(arena.helmetActive(0));
        arena.resolveMoves(new char[]{'R', 'R'});
        assertFalse(arena.helmetActive(0));
    }


    @Test
    void bootsMoveOneCellAtATimeWhileOtherSnakesKeepTheirPace() {
        Arena arena = new Arena(List.of(new Point(4, 4), new Point(20, 20)), new char[]{'R', 'R'},
                List.of(new Point(6, 4)), null, new Random(6), Map.of(ArenaItem.BOOTS, new Point(5, 4)));
        runClock(arena, 'R', 120);
        assertTrue(arena.playerSpeedBoostActive());
        Point rival = arena.getCells(1).getLast();
        runClock(arena, 'R', 70);
        assertEquals(new Point(5, 4), arena.getPlayerHead());
        runClock(arena, 'R', 10);
        assertEquals(new Point(6, 4), arena.getPlayerHead());
        assertEquals(rival, arena.getCells(1).getLast());
        assertEquals(3, arena.getCells(0).size());
        runClock(arena, 'R', 40);
        assertEquals(1, Arena.scoutDistance(rival, arena.getCells(1).getLast()));
    }

    @Test
    void bootsLeaveTimeToTurnAfterReachingTheWall() {
        Arena arena = match(new Point(37, 4), new Point(20, 20),
                Map.of(ArenaItem.BOOTS, new Point(38, 4)));
        runClock(arena, 'R', 200);
        assertEquals(new Point(39, 4), arena.getPlayerHead());
        assertEquals(Arena.Result.PLAYING, arena.getResult());
        runClock(arena, 'D', 80);
        assertEquals(new Point(39, 5), arena.getPlayerHead());
        assertEquals(Arena.Result.PLAYING, arena.getResult());
    }

    @Test
    void robotsGetTheSameFasterSingleCellMovement() {
        Arena arena = match(new Point(26, 30), new Point(4, 4), Map.of(ArenaItem.BOOTS, new Point(5, 4)));
        arena.resolveMoves(new char[]{'R', 'R'});
        runClock(arena, 'R', 120);
        Point before = arena.getCells(1).getLast();
        runClock(arena, 'R', 80);
        assertEquals(1, Arena.scoutDistance(before, arena.getCells(1).getLast()));
        assertEquals(new Point(28, 30), arena.getPlayerHead());
    }

    @Test
    void bootsExpireAfterFifteenFastMovesAndRestoreTheOriginalInterval() {
        Arena arena = match(new Point(4, 4), new Point(20, 20),
                Map.of(ArenaItem.BOOTS, new Point(5, 4)));
        runClock(arena, 'R', 120 + 14 * 80);
        assertEquals(new Point(19, 4), arena.getPlayerHead());
        assertTrue(arena.playerSpeedBoostActive());
        runClock(arena, 'R', 80);
        assertEquals(new Point(20, 4), arena.getPlayerHead());
        assertFalse(arena.playerSpeedBoostActive());
        runClock(arena, 'R', 110);
        assertEquals(new Point(20, 4), arena.getPlayerHead());
        runClock(arena, 'R', 10);
        assertEquals(new Point(21, 4), arena.getPlayerHead());
    }

    /** Advances a fixed amount of game time without starting JavaFX. */
    private void runClock(Arena arena, char direction, int milliseconds) {
        for (int elapsed = 0; elapsed < milliseconds; elapsed += Arena.CLOCK_PULSE_MS) {
            arena.advanceClock(direction);
        }
    }


    @Test
    void scoutRevealsAllFourOffscreenHeadsImmediatelyAndTracksTheirLatestPositions() {
        Arena arena = new Arena(List.of(new Point(4, 4), new Point(27, 20), new Point(24, 2),
                new Point(5, 27), new Point(35, 35)), new char[]{'R', 'R', 'D', 'R', 'U'},
                List.of(new Point(16, 16)), null, new Random(7),
                Map.of(ArenaItem.SCOUT_STONE, new Point(5, 4)));
        assertTrue(arena.scoutRivals(0).isEmpty());
        arena.resolveMoves(new char[]{'R', 'R', 'D', 'R', 'U'});
        assertEquals(Map.of(1, new Point(28, 20), 2, new Point(24, 3),
                3, new Point(6, 27), 4, new Point(35, 34)), arena.scoutRivals(0));
        assertTrue(arena.scoutRivals(1).isEmpty());

        arena.resolveMoves(new char[]{'D', 'U', 'D', 'R', 'U'});
        assertEquals(Map.of(1, new Point(28, 19), 2, new Point(24, 4),
                3, new Point(7, 27), 4, new Point(35, 33)), arena.scoutRivals(0));
    }

    @Test
    void scanExpiresAfterEighteenTurnsEvenWithARivalStillOffscreen() {
        Arena arena = match(new Point(4, 4), new Point(27, 20),
                Map.of(ArenaItem.SCOUT_STONE, new Point(5, 4)));
        arena.resolveMoves(new char[]{'R', 'R'});
        for (int i = 0; i < 17; i++) {
            arena.resolveMoves(new char[]{'D', 'U'});
            assertTrue(arena.isScanning(0));
        }
        arena.resolveMoves(new char[]{'D', 'U'});
        assertFalse(arena.isScanning(0));
        assertTrue(arena.scoutRivals(0).isEmpty());
    }

    @Test
    void oneArrowDisappearsOnEnteringViewAndReturnsIfTheRivalLeaves() {
        Arena arena = match(new Point(4, 9), new Point(16, 9),
                Map.of(ArenaItem.SCOUT_STONE, new Point(5, 9), ArenaItem.DIAMOND, new Point(38, 38),
                        ArenaItem.HELMET, new Point(38, 37), ArenaItem.BOOTS, new Point(38, 36)));
        arena.resolveMoves(new char[]{'R', 'D'});
        assertEquals(Map.of(1, new Point(16, 10)), arena.scoutRivals(0));

        arena.resolveMoves(new char[]{'R', 'L'});
        assertTrue(arena.scoutRivals(0).isEmpty());
        assertTrue(arena.isScanning(0));

        arena.resolveMoves(new char[]{'U', 'D'});
        arena.resolveMoves(new char[]{'U', 'R'});
        assertTrue(arena.scoutRivals(0).isEmpty());
        arena.resolveMoves(new char[]{'U', 'R'});
        assertEquals(Map.of(1, new Point(17, 11)), arena.scoutRivals(0));
    }

    @Test
    void scoutSkipsAnOnscreenRivalAndRemovesOnlyTheRivalThatDies() {
        Arena arena = new Arena(List.of(new Point(4, 5), new Point(10, 5), new Point(38, 3), new Point(39, 35)),
                new char[]{'R', 'R', 'R', 'U'}, List.of(new Point(16, 16)), null, new Random(3),
                Map.of(ArenaItem.SCOUT_STONE, new Point(5, 5)));
        arena.resolveMoves(new char[]{'R', 'R', 'R', 'U'});
        assertEquals(Map.of(2, new Point(39, 3), 3, new Point(39, 34)), arena.scoutRivals(0));

        arena.resolveMoves(new char[]{'R', 'R', 'R', 'U'});
        assertEquals(Arena.Result.PLAYING, arena.getResult());
        assertEquals(Map.of(3, new Point(39, 33)), arena.scoutRivals(0));
    }

    @Test
    void scoutDistanceUsesTheLargerAxisGapForADiagonal() {
        assertEquals(8, Arena.scoutDistance(new Point(3, 12), new Point(11, 6)));
        assertEquals(9, Arena.scoutDistance(new Point(12, 2), new Point(8, 11)));
    }

    @Test
    void specialItemsSpawnOnSeparateFreeCellsAndDiamondReturnsAfterItsDelay() {
        Arena arena = new Arena();
        var occupied = new java.util.HashSet<>(arena.getCoins());
        for (int i = 0; i < arena.getParticipantCount(); i++) {
            occupied.addAll(arena.getCells(i));
        }
        for (ArenaItem type : ArenaItem.values()) {
            Point position = arena.getItemPosition(type);
            assertNotNull(position);
            assertTrue(occupied.add(position));
        }
        ArenaItems items = new ArenaItems();
        items.place(ArenaItem.DIAMOND, new Point(3, 4));
        items.take(new Point(3, 4));
        for (int i = 0; i < 24; i++) {
            assertFalse(items.readyToSpawn().contains(ArenaItem.DIAMOND));
        }
        assertTrue(items.readyToSpawn().contains(ArenaItem.DIAMOND));
    }


    @Test
    void anExpiringRobotHelmetEliminatesARobotStillPushingIntoTheWall() {
        Arena arena = match(new Point(6, 6), new Point(38, 4),
                Map.of(ArenaItem.HELMET, new Point(39, 4)));
        arena.resolveMoves(new char[]{'D', 'R'});
        for (int tick = 0; tick < 11; tick++) {
            arena.resolveMoves(new char[]{'D', 'R'});
            assertEquals(Arena.Result.PLAYING, arena.getResult());
            assertEquals(new Point(39, 4), arena.getCells(1).getLast());
            assertTrue(arena.helmetActive(1));
        }
        arena.resolveMoves(new char[]{'D', 'R'});
        assertEquals(Arena.Result.WON, arena.getResult());
    }

    @Test
    void robotCanFollowAScoutReadingOutsideItsNormalSight() {
        Arena arena = match(new Point(24, 20), new Point(4, 4),
                Map.of(ArenaItem.SCOUT_STONE, new Point(5, 4),
                       ArenaItem.DIAMOND, new Point(38, 38), ArenaItem.HELMET, new Point(38, 37),
                       ArenaItem.BOOTS, new Point(38, 36)));
        arena.resolveMoves(new char[]{'R', 'R'});
        arena.resolveMoves(new char[]{'R', 'U'});
        assertEquals(Map.of(0, new Point(26, 20)), arena.scoutRivals(1));
        assertTrue(arena.scoutRivals(0).isEmpty());
        assertNotEquals('U', arena.chooseRobotTurn(1));
    }

    @Test
    void normalRobotSightStaysCentredNearTheEdge() {
        var fixedItems = Map.of(ArenaItem.SCOUT_STONE, new Point(39, 39), ArenaItem.DIAMOND, new Point(38, 38),
                ArenaItem.HELMET, new Point(38, 37), ArenaItem.BOOTS, new Point(38, 36));
        Arena seesCoin = new Arena(List.of(new Point(30, 30), new Point(4, 5)), new char[]{'U', 'U'},
                List.of(new Point(14, 5)), null, new Random(7), fixedItems);
        Arena missesCoin = new Arena(List.of(new Point(30, 30), new Point(4, 5)), new char[]{'U', 'U'},
                List.of(new Point(15, 5)), null, new Random(7), fixedItems);
        assertEquals('R', seesCoin.chooseRobotTurn(1));
        assertEquals('U', missesCoin.chooseRobotTurn(1));
    }
}
