package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Runs the last-snake-standing match using one board snapshot per move. */
public final class Arena {
    /** Width and height of the arena in cells. */
    public static final int SIZE = 30;
    private static final int STARTING_COINS = 8;
    private static final int MAGNET_RANGE = 3;
    private static final int MAGNET_DELAY = 16;
    private static final char[] DIRECTIONS = {'U', 'D', 'L', 'R'};
    private final List<Snake> snakes = new ArrayList<>();
    private final List<Point> coins = new ArrayList<>();
    private final boolean[] alive;
    private final char[] headings;
    private final Random random;
    private final int coinTarget;
    private final Obstacle walls;
    private int survivors;
    private Point magnetOnBoard;
    private int magnetOwner = -1;
    private int movesUntilMagnet = MAGNET_DELAY;

    /** Describes the result relative to the player. */
    public enum Result {
        /** The player and at least one rival are still in the match. */
        PLAYING,
        /** Only the player survived. */
        WON,
        /** The player crashed and at least one rival survived. */
        LOST,
        /** The last surviving snakes crashed in the same round. */
        DRAW
    }

    /**
     * Sets up one player and four robots on the selected map.
     * @param map the layout of the arena walls
     */
    public Arena(ArenaMap map) {
        this(map, List.of(new Point(15, 24), new Point(5, 5), new Point(24, 5),
                new Point(5, 24), new Point(24, 24)), new char[]{'U', 'R', 'D', 'U', 'L'},
                List.of(), null, new Random());
    }

    Arena(ArenaMap map, List<Point> starts, char[] headings, List<Point> initialCoins, Point initialMagnet, Random random) {
        this.headings = headings.clone();
        this.random = random;
        coinTarget = initialCoins.isEmpty() ? STARTING_COINS : initialCoins.size();
        walls = new Obstacle(SIZE, SIZE);
        map.placeWalls(walls);
        survivors = starts.size();
        alive = new boolean[survivors];
        for (int i = 0; i < starts.size(); i++) {
            snakes.add(new Snake(SIZE, SIZE, false, walls, starts.get(i), headings[i]));
            alive[i] = true;
        }
        for (Point coin : initialCoins) {
            coins.add(new Point(coin));
        }
        magnetOnBoard = initialMagnet == null ? null : new Point(initialMagnet);
        refillCoins();
    }

    /**
     * Takes the player's requested turn and chooses the robots' turns from the same state.
     * @param playerTurn direction requested by the player
     * @param pullCoin whether the player requested a magnet pull
     */
    public void step(char playerTurn, boolean pullCoin) {
        if (getResult() != Result.PLAYING) {
            return;
        }
        if ((magnetOwner == 0 && pullCoin) || magnetOwner > 0) {
            useMagnet();
        }
        char[] chosen = headings.clone();
        if (playerTurn != Snake.opposite(headings[0])) {
            chosen[0] = playerTurn;
        }
        for (int i = 1; i < snakes.size(); i++) {
            if (alive[i]) {
                chosen[i] = chooseRobotTurn(i);
            }
        }
        resolveMoves(chosen);
    }

    // Both the shortlist and the straight-line prediction use only the visible board.
    char chooseRobotTurn(int index) {
        Point head = snakes.get(index).getHead();
        List<Point> rivalNextCells = new ArrayList<>();
        List<Point> interceptCells = new ArrayList<>();
        for (int i = 0; i < snakes.size(); i++) {
            if (i != index && alive[i]) {
                Point next = Snake.nextCell(snakes.get(i).getHead(), headings[i]);
                if (canEnter(i, next)) {
                    rivalNextCells.add(next);
                    interceptCells.add(Snake.nextCell(next, headings[i]));
                }
            }
        }

        char bestDirection = headings[index];
        int bestSafety = -1;
        boolean bestBlocks = false;
        int bestDistance = Integer.MAX_VALUE;
        for (char direction : DIRECTIONS) {
            if (direction == Snake.opposite(headings[index])) {
                continue;
            }
            Point next = Snake.nextCell(head, direction);
            if (!canEnter(index, next)) {
                continue;
            }

            int safety;
            if (rivalNextCells.contains(next)) {
                safety = 0;
            } else {
                safety = hasExitAfterTurn(index, next, direction, rivalNextCells) ? 2 : 1;
            }
            boolean blocks = safety == 2 && interceptCells.contains(next);
            int distance = distanceToCoin(next);
            if (magnetOnBoard != null) {
                distance = Math.min(distance, distanceBetween(next, magnetOnBoard) + 1);
            }
            boolean closer = distance < bestDistance || (distance == bestDistance && direction == headings[index]);
            if (safety > bestSafety || (safety == bestSafety
                    && (blocks && !bestBlocks || blocks == bestBlocks && closer))) {
                bestDirection = direction;
                bestSafety = safety;
                bestBlocks = blocks;
                bestDistance = distance;
            }
        }
        return bestDirection;
    }

    private boolean hasExitAfterTurn(int index, Point next, char heading, List<Point> rivalNextCells) {
        for (char direction : DIRECTIONS) {
            if (direction != Snake.opposite(heading)) {
                Point exit = Snake.nextCell(next, direction);
                if (canEnter(index, exit) && !rivalNextCells.contains(exit)) {
                    return true;
                }
            }
        }
        return false;
    }

    private int distanceToCoin(Point from) {
        int nearest = SIZE * 2;
        for (Point coin : coins) {
            nearest = Math.min(nearest, distanceBetween(from, coin));
        }
        return nearest;
    }

    void resolveMoves(char[] directions) {
        Point[] destinations = new Point[snakes.size()];
        boolean[] crashes = new boolean[snakes.size()];
        for (int i = 0; i < snakes.size(); i++) {
            if (alive[i]) {
                destinations[i] = Snake.nextCell(snakes.get(i).getHead(), directions[i]);
                crashes[i] = !canEnter(i, destinations[i]);
            }
        }
        for (int i = 0; i < destinations.length; i++) {
            for (int j = i + 1; j < destinations.length; j++) {
                if (destinations[i] != null && destinations[i].equals(destinations[j])) {
                    crashes[i] = true;
                    crashes[j] = true;
                }
            }
        }
        List<Point> dropped = new ArrayList<>();
        for (int i = 0; i < snakes.size(); i++) {
            if (!alive[i]) {
                continue;
            }
            if (crashes[i]) {
                dropped.addAll(getCells(i));
                alive[i] = false;
                survivors--;
                if (magnetOwner == i) {
                    clearCharge();
                }
            } else {
                Snake snake = snakes.get(i);
                snake.move(directions[i]);
                snake.finishMove(coins.remove(destinations[i]));
                headings[i] = directions[i];
                if (destinations[i].equals(magnetOnBoard)) {
                    magnetOnBoard = null;
                    magnetOwner = i;
                }
            }
        }
        // Dropped coins are available on the next move, after every crash is resolved.
        for (Point cell : dropped) {
            if (canReceiveCoin(cell)) {
                coins.add(cell);
            }
        }
        refillCoins();
        spawnMagnetWhenReady();
    }

    private boolean canEnter(int index, Point cell) {
        if (cell.x < 0 || cell.y < 0 || cell.x >= SIZE || cell.y >= SIZE || walls.contains(cell)) {
            return false;
        }
        for (int i = 0; i < snakes.size(); i++) {
            Snake snake = snakes.get(i);
            if (!alive[i] || !snake.occupies(cell)) {
                continue;
            }
            // An opponent's body blocks this move. Only your own departing tail is safe.
            if (i != index || !snake.isTail(cell) || coins.contains(cell)) {
                return false;
            }
        }
        return true;
    }

    private void refillCoins() {
        if (coins.size() >= coinTarget || getResult() != Result.PLAYING) {
            return;
        }
        List<Point> free = freePickupCells();
        while (coins.size() < coinTarget && !free.isEmpty()) {
            coins.add(free.remove(random.nextInt(free.size())));
        }
    }

    private List<Point> freePickupCells() {
        List<Point> free = new ArrayList<>();
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                Point cell = new Point(x, y);
                if (!coins.contains(cell) && !cell.equals(magnetOnBoard) && !walls.contains(cell) && !isOccupied(cell)) {
                    free.add(cell);
                }
            }
        }
        return free;
    }

    private void spawnMagnetWhenReady() {
        if (getResult() != Result.PLAYING || magnetOnBoard != null || magnetOwner >= 0) {
            return;
        }
        if (movesUntilMagnet > 0) {
            movesUntilMagnet--;
        }
        if (movesUntilMagnet == 0) {
            List<Point> free = freePickupCells();
            if (!free.isEmpty()) {
                magnetOnBoard = free.get(random.nextInt(free.size()));
            }
        }
    }

    private void useMagnet() {
        Point ownerHead = snakes.get(magnetOwner).getHead();
        Point pulledTo = null;
        Point selected = null;
        int closest = MAGNET_RANGE + 1;
        for (Point coin : coins) {
            int distance = distanceBetween(ownerHead, coin);
            if (distance >= closest) {
                continue;
            }
            for (char direction : DIRECTIONS) {
                Point target = Snake.nextCell(coin, direction);
                if (distanceBetween(target, ownerHead) < distance && canReceiveCoin(target)
                        && (magnetOwner == 0 || canInterceptCoin(coin, target))) {
                    closest = distance;
                    selected = coin;
                    pulledTo = target;
                    break;
                }
            }
        }
        if (selected != null) {
            coins.set(coins.indexOf(selected), pulledTo);
            clearCharge();
        }
    }

    private boolean canReceiveCoin(Point cell) {
        return cell.x >= 0 && cell.y >= 0 && cell.x < SIZE && cell.y < SIZE
                && !walls.contains(cell) && !coins.contains(cell) && !isOccupied(cell);
    }

    private boolean canInterceptCoin(Point coin, Point target) {
        for (int i = 0; i < snakes.size(); i++) {
            if (i != magnetOwner && alive[i]) {
                Point rival = snakes.get(i).getHead();
                int distance = distanceBetween(rival, coin);
                if (distance <= 2 && distanceBetween(rival, target) > distance) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int distanceBetween(Point first, Point second) {
        return Math.abs(first.x - second.x) + Math.abs(first.y - second.y);
    }

    private void clearCharge() {
        magnetOwner = -1;
        movesUntilMagnet = MAGNET_DELAY;
    }

    /** @return the magnet's cell while it can be collected, or null */
    public Point getMagnet() {
        return magnetOnBoard == null ? null : new Point(magnetOnBoard);
    }

    /** @return the participant with a magnet charge, or -1 while no one is holding it */
    public int getMagnetOwner() {
        return magnetOwner;
    }

    private boolean isOccupied(Point cell) {
        for (int i = 0; i < snakes.size(); i++) {
            if (alive[i] && snakes.get(i).occupies(cell)) {
                return true;
            }
        }
        return false;
    }

    /** @return copies of the fixed wall cells for drawing */
    public List<Point> getWalls() {
        return walls.getObstacles();
    }

    /** @return independent copies of the currently available coin positions */
    public List<Point> getCoins() {
        return coins.stream().map(Point::new).toList();
    }

    /**
     * Lists the visible cells of a participant from tail to head.
     * @param index zero for the player, then one index per robot
     * @return a copy of the cells of this snake, or an empty list after elimination
     */
    public List<Point> getCells(int index) {
        if (!alive[index]) {
            return List.of();
        }
        Snake snake = snakes.get(index);
        List<Point> cells = snake.getBody();
        cells.add(snake.getHead());
        return cells;
    }

    /** @return the initial participant count, including the player */
    public int getParticipantCount() {
        return snakes.size();
    }

    /** @return the number of snakes still on the board */
    public int getSurvivors() {
        return survivors;
    }

    /** @return the result from the player's perspective */
    public Result getResult() {
        if (survivors == 0) {
            return Result.DRAW;
        }
        if (!alive[0]) {
            return Result.LOST;
        }
        return survivors == 1 ? Result.WON : Result.PLAYING;
    }
}
