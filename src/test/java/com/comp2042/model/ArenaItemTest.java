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
        Arena duel = match(new Point(4, 4), new Point(8, 4),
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

}
