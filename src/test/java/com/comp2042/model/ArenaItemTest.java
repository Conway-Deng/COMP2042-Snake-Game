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
}
