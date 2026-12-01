package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the challenge targets, shortcut reset and map layout. */
class LevelTest {
    /** Checks both sides of the collection threshold on each map. */
    @Test
    void eachLevelEndsAtItsCoinTarget() {
        Game game = new Game(20, 20, false, 'N');

        for (Level level : Level.challengeLevels()) {
            game.resetScore(level.getCoinTarget());
            assertEquals(0, game.getCoinsCollected());
            for (int i = 0; i < level.getCoinTarget() - 1; i++) {
                game.incScore();
            }
            assertFalse(game.gameWon());
            game.incScore();
            assertTrue(game.gameWon());
        }
    }

    /** Checks both gate cells, an adjacent permanent wall and the restored map. */
    @Test
    void shortcutOpensAfterThreeCoinsAndClosesOnRetry() {
        Level shortcut = Level.challengeLevels().get(1);
        Obstacle obstacles = new Obstacle(20, 20);
        Point firstGateCell = new Point(7, 9);
        Point secondGateCell = new Point(7, 10);
        Point wall = new Point(7, 8);
        shortcut.placeWalls(obstacles);

        shortcut.openGateIfReady(obstacles, 2);
        assertTrue(obstacles.contains(firstGateCell));
        assertTrue(obstacles.contains(secondGateCell));

        shortcut.openGateIfReady(obstacles, 3);
        assertFalse(obstacles.contains(firstGateCell));
        assertFalse(obstacles.contains(secondGateCell));
        assertTrue(obstacles.contains(wall));

        obstacles.reset();
        shortcut.placeWalls(obstacles);
        assertTrue(obstacles.contains(firstGateCell));
        assertTrue(obstacles.contains(secondGateCell));
    }

    /** The same three left moves hit a closed gate and cross the open gate. */
    @Test
    void thirdPickupOpensAPassageTheSnakeCanActuallyUse() {
        Level shortcut = Level.challengeLevels().get(1);
        Obstacle walls = new Obstacle(20, 20);
        shortcut.placeWalls(walls);
        shortcut.openGateIfReady(walls, 2);
        Snake before = approachGate(walls);
        assertTrue(before.getDead());
        assertEquals(new Point(8, 10), before.getHead());

        shortcut.openGateIfReady(walls, 3);
        Snake after = approachGate(walls);
        assertFalse(after.getDead());
        assertEquals(new Point(7, 10), after.getHead());
    }

    /**
     * Walks three cells left from spawn towards the gate, updating the tail after each live move.
     * @param walls current layout of the shortcut map
     * @return snake after attempting to enter the gate cell
     */
    private Snake approachGate(Obstacle walls) {
        Snake snake = new Snake(20, 20, false, walls);
        Coin coin = new Coin(20, 20, snake, walls);
        for (int step = 0; step < 3; step++) {
            snake.move('L');
            if (!snake.getDead() && snake.ateCoin(coin)) {
                coin = new Coin(20, 20, snake, walls);
            }
        }
        return snake;
    }

    /** Checks spawn safety and static connectivity before any shortcut opens. */
    @Test
    void bothMapsKeepTheSpawnClearAndCoinsReachableWithTheGateClosed() {
        for (Level level : Level.challengeLevels()) {
            Obstacle obstacles = new Obstacle(20, 20);
            level.placeWalls(obstacles);
            Snake snake = new Snake(20, 20, false, obstacles);
            assertFalse(obstacles.contains(snake.getHead()), level.getName());
            for (Point cell : snake.getBody()) {
                assertFalse(obstacles.contains(cell), level.getName());
            }

            // A coin can appear in any free cell, so the walls must leave a route to each cell.
            Set<Point> visited = new HashSet<>();
            ArrayDeque<Point> pending = new ArrayDeque<>();
            Point start = snake.getHead();
            pending.add(start);
            visited.add(start);
            while (!pending.isEmpty()) {
                Point cell = pending.remove();
                for (Point next : new Point[] {new Point(cell.x + 1, cell.y), new Point(cell.x - 1, cell.y),
                        new Point(cell.x, cell.y + 1), new Point(cell.x, cell.y - 1)}) {
                    if (next.x >= 0 && next.x < 20 && next.y >= 0 && next.y < 20
                            && !obstacles.contains(next) && visited.add(next)) {
                        pending.add(next);
                    }
                }
            }
            assertEquals(400 - obstacles.size(), visited.size(), level.getName());
        }
    }
}
