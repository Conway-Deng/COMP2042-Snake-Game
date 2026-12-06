package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Runs the last-snake-standing match using one board snapshot per move. */
public final class Arena {
    /** Width and height of the arena in cells. */
    public static final int SIZE = 40;
    /** Width and height shown by the follow camera. */
    public static final int VIEW_SIZE = 21;
    /** Length of one clock pulse in milliseconds. */
    public static final int CLOCK_PULSE_MS = 10;
    private static final int NORMAL_MOVE_PULSES = 12;
    private static final int FAST_MOVE_PULSES = 8;
    private static final int FAST_MOVES = 15;
    private static final int EQUIPMENT_TURN_PULSES = 17;
    private static final int STARTING_COINS = 14;
    private static final int MAGNET_RANGE = 3;
    private static final int MAGNET_DELAY = 16;
    private static final int MAGNET_TICKS = 18;
    private static final int HELMET_TICKS = 12;
    private static final int SCOUT_TICKS = 18;
    private static final int RIVAL_RANGE = 5;
    private static final int MAGNET_PURSUIT_RANGE = 5;
    private static final int LOOKAHEAD_STEPS = 3;
    private static final int RECENT_MOVE_LIMIT = 16;
    private static final char[] DIRECTIONS = {'U', 'D', 'L', 'R'};
    private final List<Snake> snakes = new ArrayList<>();
    private final List<List<Point>> recentHeads = new ArrayList<>();
    private final List<Point> coins = new ArrayList<>();
    private final PickupEffect magnet = new PickupEffect();
    private final PickupEffect helmet = new PickupEffect();
    private final PickupEffect boots = new PickupEffect();
    private final PickupEffect scout = new PickupEffect();
    private final boolean[] alive;
    private final char[] headings;
    private final int[] nextMove;
    private final boolean[] wallBlocked;
    private int pulse;
    private final Random random;
    private final int coinTarget;
    private final Obstacle walls;
    private int survivors;
    private final ArenaItems items = new ArenaItems();
    private Point magnetOnBoard;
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
     * Sets up one player and four robots on the open field.
     */
    public Arena() {
        this(List.of(new Point(20, 31), new Point(10, 10), new Point(29, 10),
                new Point(11, 30), new Point(28, 30)), new char[]{'U', 'R', 'D', 'U', 'L'},
                List.of(), null, new Random());
    }

    /**
     * Sets up a match with chosen starting state and a controllable source of randomness.
     * @param starts starting head positions in participant order
     * @param headings initial directions in participant order
     * @param initialCoins starting coins, or an empty list to fill the board randomly
     * @param initialMagnet starting magnet cell, or null if absent
     * @param random source of random placements
     */
    Arena(List<Point> starts, char[] headings, List<Point> initialCoins, Point initialMagnet, Random random) {
        this(starts, headings, initialCoins, initialMagnet, random, Map.of());
    }

    /**
     * Sets up a match with chosen starting state and a controllable source of randomness.
     * @param starts starting head positions in participant order
     * @param headings initial directions in participant order
     * @param initialCoins starting coins, or an empty list to fill the board randomly
     * @param initialMagnet starting magnet cell, or null if absent
     * @param random source of random placements
     * @param initialItems special pickups already on the board
     */
    Arena(List<Point> starts, char[] headings, List<Point> initialCoins, Point initialMagnet,
          Random random, Map<ArenaItem, Point> initialItems) {
        initialItems.forEach(items::place);
        this.headings = headings.clone();
        this.random = random;
        coinTarget = initialCoins.isEmpty() ? STARTING_COINS : initialCoins.size();
        walls = new Obstacle(SIZE, SIZE);
        survivors = starts.size();
        alive = new boolean[survivors];
        nextMove = new int[survivors];
        Arrays.fill(nextMove, NORMAL_MOVE_PULSES);
        wallBlocked = new boolean[survivors];
        for (int i = 0; i < starts.size(); i++) {
            snakes.add(new Snake(SIZE, SIZE, false, walls, starts.get(i), headings[i]));
            recentHeads.add(new ArrayList<>(List.of(new Point(starts.get(i)))));
            alive[i] = true;
        }
        for (Point coin : initialCoins) {
            coins.add(new Point(coin));
        }
        magnetOnBoard = initialMagnet == null ? null : new Point(initialMagnet);
        refillCoins();
        spawnItems();
    }

    /**
     * Takes the player's requested turn and chooses the robots' turns from the same state.
     * @param playerTurn direction requested by the player
     */
    public void step(char playerTurn) {
        if (getResult() != Result.PLAYING) {
            return;
        }
        resolveMoves(chooseMoves(playerTurn, false));
    }

    /**
     * Advances the clock and moves each snake that is due. Snakes due together
     * still collide against the same board state.
     * @param playerTurn requested player direction
     * @return whether movement or an equipment update needs to be drawn
     */
    public boolean advanceClock(char playerTurn) {
        if (getResult() != Result.PLAYING) {
            return false;
        }
        pulse++;
        boolean normalTurn = pulse % EQUIPMENT_TURN_PULSES == 0;
        boolean movementDue = false;
        for (int i = 0; i < nextMove.length; i++) {
            movementDue |= alive[i] && nextMove[i] == pulse;
        }
        if (!normalTurn && !movementDue) {
            return false;
        }
        if (movementDue) {
            char[] chosen = chooseMoves(playerTurn, true);
            resolveTurn(chosen, normalTurn);
            for (int i = 0; i < chosen.length; i++) {
                if (chosen[i] != 0) {
                    nextMove[i] = pulse + (boots.heldBy(i) ? FAST_MOVE_PULSES : NORMAL_MOVE_PULSES);
                }
            }
        } else {
            finishArenaTurn(true, magnet.owner());
        }
        return true;
    }

    /**
     * Checks the player's schedule before the next clock pulse is applied.
     * @return whether the next pulse consumes the player's pending steering input
     */
    public boolean playerMovesOnNextPulse() {
        return alive[0] && nextMove[0] == pulse + 1;
    }

    /**
     * Chooses directions from the current board before moving any snake.
     * @param playerTurn requested player direction
     * @param scheduled whether to skip snakes that are not due on this pulse
     * @return directions in participant order, with zero for snakes that stay put
     */
    private char[] chooseMoves(char playerTurn, boolean scheduled) {
        char[] chosen = new char[snakes.size()];
        for (int i = 0; i < chosen.length; i++) {
            if (alive[i] && (!scheduled || nextMove[i] == pulse)) {
                chosen[i] = i == 0
                        ? (playerTurn == Snake.opposite(headings[0]) ? headings[0] : playerTurn)
                        : chooseRobotTurn(i);
            }
        }
        return chosen;
    }

    /**
     * Ranks legal turns using the visible board before any snake moves.
     * @param index participant whose turn is being chosen
     * @return selected direction, or the current direction if every turn is blocked
     */
    char chooseRobotTurn(int index) {
        Snake robot = snakes.get(index);
        Point head = robot.getHead();
        List<Point> rivalNextCells = new ArrayList<>();
        Point smallerTarget = null;
        Point smallerInterception = null;
        int smallestLength = robot.length();
        int smallestDistance = Integer.MAX_VALUE;
        List<Point> largerRivals = new ArrayList<>();
        List<Point> equalInterceptions = new ArrayList<>();
        for (int i = 0; i < snakes.size(); i++) {
            if (i == index || !alive[i]) {
                continue;
            }
            Snake rival = snakes.get(i);
            Point rivalHead = rival.getHead();
            if (!onScreen(head, rivalHead)) {
                continue;
            }
            Point next = Snake.nextCell(rivalHead, headings[i]);
            boolean canContinue = canEnter(i, next);
            if (canContinue) {
                rivalNextCells.add(next);
            }
            int rivalDistance = distanceBetween(head, rivalHead);
            if (rivalDistance > RIVAL_RANGE) {
                continue;
            }
            int sizeDifference = rival.length() - robot.length();
            if (sizeDifference > 0) {
                largerRivals.add(canContinue ? next : rivalHead);
                continue;
            }
            Point after = Snake.nextCell(next, headings[i]);
            boolean canIntercept = canContinue && canEnter(i, after);
            if (sizeDifference < 0 && (rival.length() < smallestLength
                    || rival.length() == smallestLength && rivalDistance < smallestDistance)) {
                smallestLength = rival.length();
                smallestDistance = rivalDistance;
                smallerTarget = canContinue ? next : rivalHead;
                smallerInterception = canIntercept ? after : null;
            } else if (sizeDifference == 0 && canIntercept) {
                equalInterceptions.add(after);
            }
        }

        char bestDirection = headings[index];
        int bestSafety = -1;
        int bestRisk = Integer.MAX_VALUE;
        boolean bestRepeats = true;
        int bestTactic = -1;
        int bestDistance = Integer.MAX_VALUE;
        int bestOpenSides = -1;
        List<Point> body = getCells(index);
        // At equal lengths, robots 2 and 4 are more willing to pick up a coin.
        boolean prefersFood = index % 2 == 0;
        Point scoutTarget = nearestScoutHead(index, head);
        for (char direction : DIRECTIONS) {
            if (direction == Snake.opposite(headings[index])) {
                continue;
            }
            Point next = Snake.nextCell(head, direction);
            if (!canEnter(index, next)) {
                continue;
            }

            int safety = rivalNextCells.contains(next) ? 0
                    : 1 + safeMovesAhead(index, afterMove(body, next), direction, rivalNextCells, LOOKAHEAD_STEPS - 1);
            int risk = largerRivalRisk(next, largerRivals);
            boolean repeats = Collections.frequency(recentHeads.get(index), next) >= 2;
            int tactic = movePriority(head, next, safety >= 2 && next.equals(smallerInterception),
                    safety >= 2 && equalInterceptions.contains(next), smallerTarget, prefersFood);
            int distance = visiblePickupDistance(head, next);
            if (scoutTarget != null && (!prefersFood || distance == SIZE * 2)) {
                distance = distanceBetween(next, scoutTarget);
            }
            int openSides = openWallSides(next);
            boolean betterSpace = openSides > bestOpenSides
                    || openSides == bestOpenSides && direction == headings[index];
            boolean betterTarget = distance < bestDistance || distance == bestDistance && betterSpace;
            boolean betterTactic = tactic > bestTactic || tactic == bestTactic && betterTarget;
            boolean betterRoute = !repeats && bestRepeats || repeats == bestRepeats && betterTactic;
            if (safety > bestSafety || safety == bestSafety
                    && (risk < bestRisk || risk == bestRisk && betterRoute)) {
                bestDirection = direction;
                bestSafety = safety;
                bestRisk = risk;
                bestRepeats = repeats;
                bestTactic = tactic;
                bestDistance = distance;
                bestOpenSides = openSides;
            }
        }
        if (bestSafety < 0 && helmetActive(index)) {
            for (char direction : DIRECTIONS) {
                Point next = Snake.nextCell(head, direction);
                if (direction != Snake.opposite(headings[index]) && !rivalNextCells.contains(next)
                        && canCrossRivalBody(index, next)) {
                    return direction;
                }
            }
        }
        return bestDirection;
    }

    /**
     * Looks for the longest safe route within the remaining search depth. It moves a copy of the snake
     * and estimates rival moves from the current board.
     * @param index participant whose route is being checked
     * @param body simulated body ordered from tail to head
     * @param heading heading at the simulated head
     * @param rivalNextCells cells that nearby rivals may enter next
     * @param remaining maximum number of further steps to try
     * @return number of consecutive safe steps found
     */
    private int safeMovesAhead(int index, List<Point> body, char heading, List<Point> rivalNextCells, int remaining) {
        if (remaining == 0) {
            return 0;
        }
        int best = 0;
        for (char direction : DIRECTIONS) {
            if (direction == Snake.opposite(heading)) {
                continue;
            }
            Point next = Snake.nextCell(body.getLast(), direction);
            if (isWall(next) || opponentOccupies(index, next) || rivalNextCells.contains(next)
                    || body.contains(next)) {
                continue;
            }
            int safe = 1 + safeMovesAhead(index, afterMove(body, next), direction, rivalNextCells, remaining - 1);
            if (safe == remaining) {
                return safe;
            }
            best = Math.max(best, safe);
        }
        return best;
    }

    /**
     * Copies the simulated body and updates its head and tail for a candidate move.
     * @param body current simulated body from tail to head
     * @param next proposed next head cell
     * @return the simulated body after the move
     */
    private List<Point> afterMove(List<Point> body, Point next) {
        List<Point> moved = new ArrayList<>(body);
        if (items.at(next) == ArenaItem.DIAMOND) {
            moved.add(0, body.getFirst());
        } else if (!coins.contains(next)) {
            moved.removeFirst();
        }
        moved.add(next);
        return moved;
    }

    /**
     * Counts neighbouring cells that the field boundary leaves open.
     * @param cell cell being evaluated
     * @return number of neighbouring cells within the field
     */
    private int openWallSides(Point cell) {
        int open = 0;
        for (char direction : DIRECTIONS) {
            if (!isWall(Snake.nextCell(cell, direction))) {
                open++;
            }
        }
        return open;
    }

    /**
     * Measures how close a candidate move would come to the nearest larger rival.
     * @param next candidate head cell
     * @param largerRivals estimated positions of nearby larger rivals
     * @return zero outside the risk range, or a larger value when the move is closer
     */
    private int largerRivalRisk(Point next, List<Point> largerRivals) {
        int risk = 0;
        for (Point rival : largerRivals) {
            risk = Math.max(risk, RIVAL_RANGE - distanceBetween(next, rival));
        }
        return risk;
    }

    /**
     * Ranks what a move can achieve once its immediate safety has been checked.
     * @param head current head cell
     * @param next candidate head cell
     * @param blocksSmaller whether the move can cut off a smaller rival
     * @param blocksEqual whether the move can cut off an equal-length rival
     * @param smallerTarget estimated position of the shortest nearby rival, or null
     * @param prefersFood whether this robot favours food when evenly matched
     * @return priority score for the candidate, with higher scores preferred
     */
    private int movePriority(Point head, Point next, boolean blocksSmaller, boolean blocksEqual,
                             Point smallerTarget, boolean prefersFood) {
        if (blocksSmaller) {
            return 7;
        }
        if (smallerTarget != null && distanceBetween(next, smallerTarget) < distanceBetween(head, smallerTarget)) {
            return 6;
        }
        if (magnetOnBoard != null && distanceBetween(head, magnetOnBoard) <= MAGNET_PURSUIT_RANGE
                && distanceBetween(next, magnetOnBoard) < distanceBetween(head, magnetOnBoard)) {
            return 5;
        }
        for (ArenaItem item : ArenaItem.values()) {
            Point cell = items.position(item);
            if (cell != null && distanceBetween(head, cell) <= MAGNET_PURSUIT_RANGE
                    && distanceBetween(next, cell) < distanceBetween(head, cell)) {
                return 4;
            }
        }
        if (blocksEqual && !prefersFood) {
            return 3;
        }
        if (coins.contains(next)) {
            return 2;
        }
        return blocksEqual ? 1 : 0;
    }

    /**
     * Measures the remaining distance to the closest coin the snake can currently see.
     * @param head current head cell, used to determine visibility
     * @param next candidate head cell, used to measure distance
     * @return fewest grid steps to a visible coin, or twice the field width if no coin is visible
     */
    private int visiblePickupDistance(Point head, Point next) {
        int nearest = SIZE * 2;
        for (Point coin : coins) {
            if (onScreen(head, coin)) {
                nearest = Math.min(nearest, distanceBetween(next, coin));
            }
        }
        return nearest;
    }

    /**
     * Checks whether the player currently has faster movement.
     * @return whether the player's speed boots are active
     */
    public boolean playerSpeedBoostActive() {
        return speedBoostActive(0);
    }

    /**
     * Reports whether a participant has active speed boots.
     * @param index participant index
     * @return whether the participant is scheduled at the faster rate
     */
    public boolean speedBoostActive(int index) {
        return boots.heldBy(index);
    }

    /**
     * Resolves one regular turn using the supplied directions.
     * @param directions chosen direction for each participant
     */
    void resolveMoves(char[] directions) {
        resolveTurn(directions, true);
    }

    /**
     * Moves due snakes by one cell and consumes one boosted move if the boots holder was due.
     * @param directions chosen directions for this update
     * @param normalTurn whether the regular equipment timer is due
     */
    private void resolveTurn(char[] directions, boolean normalTurn) {
        int speedOwner = boots.owner();
        int previousMagnetOwner = magnet.owner();
        resolveStep(directions, normalTurn);
        if (speedOwner >= 0 && directions[speedOwner] != 0 && boots.heldBy(speedOwner)) {
            boots.endTurn();
        }
        finishArenaTurn(normalTurn, previousMagnetOwner);
    }

    /**
     * Updates pickups and timers after movement or on a regular clock beat.
     * @param normalTurn whether the regular equipment timer is due
     * @param previousMagnetOwner magnet holder before this update
     */
    private void finishArenaTurn(boolean normalTurn, int previousMagnetOwner) {
        if (magnet.owner() >= 0 && getResult() == Result.PLAYING
                && (normalTurn || magnet.owner() != previousMagnetOwner)) {
            collectMagnetCoins();
            if (magnet.endTurn() >= 0) {
                movesUntilMagnet = MAGNET_DELAY;
            }
        }
        if (normalTurn) {
            finishEquipmentTurn(wallBlocked);
        }
        refillCoins();
        if (normalTurn) {
            spawnMagnetWhenReady();
            if (getResult() == Result.PLAYING) {
                spawnItems();
            }
        }
    }

    /**
     * Checks every destination against the same board before moving survivors or dropping coins from
     * crashes.
     * @param directions directions in participant order, with zero for a participant that stays in
     *   place
     * @param normalTurn whether pickup timers also count down after this step
     */
    private void resolveStep(char[] directions, boolean normalTurn) {
        Point[] destinations = new Point[snakes.size()];
        boolean[] crashes = new boolean[snakes.size()];
        for (int i = 0; i < snakes.size(); i++) {
            if (alive[i] && directions[i] != 0) {
                wallBlocked[i] = false;
                Point destination = Snake.nextCell(snakes.get(i).getHead(), directions[i]);
                if (helmetActive(i) && isWall(destination)) {
                    wallBlocked[i] = true;
                    continue;
                }
                destinations[i] = destination;
                crashes[i] = !canEnter(i, destination)
                        && !(helmetActive(i) && canCrossRivalBody(i, destination));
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
            if (destinations[i] == null) {
                continue;
            }
            if (crashes[i]) {
                eliminate(i, dropped);
            } else {
                Snake snake = snakes.get(i);
                snake.move(directions[i]);
                ArenaItem pickup = items.take(destinations[i]);
                boolean coin = coins.remove(destinations[i]);
                snake.finishMove(coin || pickup == ArenaItem.DIAMOND);
                // Helmet and scout get their full duration after the pickup turn.
                if (pickup == ArenaItem.SCOUT_STONE) {
                    scout.activate(i, SCOUT_TICKS + (normalTurn ? 1 : 0));
                }
                if (pickup == ArenaItem.BOOTS) {
                    boots.activate(i, FAST_MOVES);
                }
                if (pickup == ArenaItem.HELMET) {
                    helmet.activate(i, HELMET_TICKS + (normalTurn ? 1 : 0));
                }
                if (pickup == ArenaItem.DIAMOND) {
                    snake.growBy(1);
                }
                headings[i] = directions[i];
                List<Point> history = recentHeads.get(i);
                history.add(destinations[i]);
                if (history.size() > RECENT_MOVE_LIMIT) {
                    history.removeFirst();
                }
                if (destinations[i].equals(magnetOnBoard)) {
                    magnetOnBoard = null;
                    magnet.activate(i, MAGNET_TICKS);
                }
            }
        }
        dropCoins(dropped);
    }

    /**
     * Advances equipment timers and checks an expiring shield against the final board.
     * @param wallBlocked whether each snake was held against a wall this turn
     */
    private void finishEquipmentTurn(boolean[] wallBlocked) {
        scout.endTurn();
        int expiredHelmet = helmet.endTurn();
        if (expiredHelmet >= 0 && (wallBlocked[expiredHelmet]
                || opponentOccupies(expiredHelmet, snakes.get(expiredHelmet).getHead()))) {
            List<Point> dropped = new ArrayList<>();
            eliminate(expiredHelmet, dropped);
            dropCoins(dropped);
        }
    }

    /**
     * Removes a snake and saves its cells for coin drops after all crashes are resolved.
     * @param index eliminated participant
     * @param dropped cells to consider for coin drops
     */
    private void eliminate(int index, List<Point> dropped) {
        dropped.addAll(getCells(index));
        alive[index] = false;
        survivors--;
        if (magnet.clearFor(index)) {
            movesUntilMagnet = MAGNET_DELAY;
        }
        helmet.clearFor(index);
        boots.clearFor(index);
        scout.clearFor(index);
    }

    /**
     * Drops coins only where the remaining snakes and pickups leave space.
     * @param dropped former cells of eliminated snakes
     */
    private void dropCoins(List<Point> dropped) {
        for (Point cell : dropped) {
            if (canReceiveCoin(cell)) {
                coins.add(cell);
            }
        }
    }

    /**
     * Computes the first visible world coordinate on one axis.
     * @param centre head coordinate on that axis
     * @return the camera origin, which can lie outside the map
     */
    public static int viewportStart(int centre) {
        return centre - VIEW_SIZE / 2;
    }

    /**
     * Checks if a point lies inside the view centred on a snake.
     * @param observer head at the centre of the view
     * @param target cell to check
     * @return whether the cell is visible in that view
     */
    private static boolean onScreen(Point observer, Point target) {
        int left = viewportStart(observer.x);
        int top = viewportStart(observer.y);
        return target.x >= left && target.x < left + VIEW_SIZE && target.y >= top && target.y < top + VIEW_SIZE;
    }

    /**
     * Selects the closest rival head revealed outside the normal view.
     * @param index participant using the scout stone
     * @param head current head cell of that participant
     * @return the revealed head position, or null if no rival is revealed
     */
    private Point nearestScoutHead(int index, Point head) {
        Point nearest = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Point other : scoutRivals(index).values()) {
            int distance = scoutDistance(head, other);
            if (distance < bestDistance) {
                nearest = other;
                bestDistance = distance;
            }
        }
        return nearest;
    }

    /**
     * Checks whether a living participant can use scout information during the match.
     * @param index observer index, with zero for the player
     * @return whether the observer has active scout information
     */
    public boolean isScanning(int index) {
        return getResult() == Result.PLAYING && scout.heldBy(index);
    }

    /**
     * Finds the opponents revealed by the active scout stone.
     * @param index observer index, with zero for the player
     * @return copies of every living off-screen rival's head, in participant order, during a scan
     */
    public Map<Integer, Point> scoutRivals(int index) {
        if (!isScanning(index)) {
            return Map.of();
        }
        Map<Integer, Point> rivals = new LinkedHashMap<>();
        Point observer = snakes.get(index).getHead();
        for (int i = 0; i < snakes.size(); i++) {
            if (i != index && alive[i]) {
                Point head = snakes.get(i).getHead();
                if (!onScreen(observer, head)) {
                    rivals.put(i, head);
                }
            }
        }
        return rivals;
    }

    /**
     * Uses the larger axis difference as the range of a square on the grid.
     * @param observer current head of the observer
     * @param rival current head of the rival
     * @return distance shown by the scout stone in cells
     */
    public static int scoutDistance(Point observer, Point rival) {
        return Math.max(Math.abs(rival.x - observer.x), Math.abs(rival.y - observer.y));
    }

    /** Spawns special pickups whose respawn delays have expired. */
    private void spawnItems() {
        List<ArenaItem> ready = items.readyToSpawn();
        if (ready.isEmpty()) {
            return;
        }
        List<Point> free = freePickupCells();
        for (ArenaItem item : ready) {
            if (free.isEmpty()) {
                break;
            }
            items.place(item, free.remove(random.nextInt(free.size())));
        }
    }

    /**
     * Locates an item for drawing.
     * @param item pickup type
     * @return a copy of its position, or null during its respawn delay
     */
    public Point getItemPosition(ArenaItem item) {
        return items.position(item);
    }

    /**
     * Checks the destination against the wall and snake bodies before moves are applied.
     * @param index participant moving
     * @param cell proposed destination
     * @return whether the participant can enter the cell
     */
    private boolean canEnter(int index, Point cell) {
        return !isWall(cell) && !opponentOccupies(index, cell) && !snakes.get(index).occupies(cell);
    }

    /**
     * Checks whether a cell is outside the playable field or contains a wall.
     * @param cell cell to check
     * @return whether the cell is blocked by a wall or boundary
     */
    private boolean isWall(Point cell) {
        return cell.x < 0 || cell.y < 0 || cell.x >= SIZE || cell.y >= SIZE || walls.contains(cell);
    }

    /**
     * Checks whether a shielded snake may enter a cell occupied by a rival's body.
     * @param index moving participant
     * @param cell proposed destination
     * @return whether there is a rival body and no head, wall or self-collision
     */
    private boolean canCrossRivalBody(int index, Point cell) {
        if (isWall(cell) || snakes.get(index).occupies(cell)) {
            return false;
        }
        boolean overlapsRival = false;
        for (int i = 0; i < snakes.size(); i++) {
            Snake rival = snakes.get(i);
            if (i != index && alive[i] && rival.occupies(cell)) {
                if (rival.getHead().equals(cell)) {
                    return false;
                }
                overlapsRival = true;
            }
        }
        return overlapsRival;
    }

    /**
     * Checks whether a living participant is inside its helmet protection window.
     * @param index participant index
     * @return whether the snake has active helmet protection
     */
    public boolean helmetActive(int index) {
        return helmet.heldBy(index);
    }

    /**
     * Reads the direction the player is currently facing.
     * @return the direction of the player's most recent successful move
     */
    public char playerHeading() {
        return headings[0];
    }

    /**
     * Checks whether one of the other living snakes occupies a cell.
     * @param index participant excluded from the check
     * @param cell cell to check
     * @return whether any other living snake occupies the cell
     */
    private boolean opponentOccupies(int index, Point cell) {
        for (int i = 0; i < snakes.size(); i++) {
            if (i != index && alive[i] && snakes.get(i).occupies(cell)) {
                return true;
            }
        }
        return false;
    }

    /** Replenishes ordinary coins from free cells up to the starting target. */
    private void refillCoins() {
        if (coins.size() >= coinTarget || getResult() != Result.PLAYING) {
            return;
        }
        List<Point> free = freePickupCells();
        while (coins.size() < coinTarget && !free.isEmpty()) {
            coins.add(free.remove(random.nextInt(free.size())));
        }
    }

    /**
     * Lists cells available for random pickups.
     * @return free cells in field order
     */
    private List<Point> freePickupCells() {
        Set<Point> occupied = new HashSet<>(coins);
        occupied.addAll(walls.getObstacles());
        occupied.add(magnetOnBoard);
        for (ArenaItem item : ArenaItem.values()) {
            occupied.add(items.position(item));
        }
        for (int i = 0; i < snakes.size(); i++) {
            occupied.addAll(getCells(i));
        }
        List<Point> free = new ArrayList<>();
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                Point cell = new Point(x, y);
                if (!occupied.contains(cell)) {
                    free.add(cell);
                }
            }
        }
        return free;
    }

    /** Counts down the magnet respawn and places one when a cell is available. */
    private void spawnMagnetWhenReady() {
        if (getResult() != Result.PLAYING || magnetOnBoard != null || magnet.owner() >= 0) {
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

    /** Consumes coins in front of the magnet holder and grows the snake for each coin. */
    private void collectMagnetCoins() {
        int owner = magnet.owner();
        Snake holder = snakes.get(owner);
        Point head = holder.getHead();
        char heading = headings[owner];
        int before = coins.size();
        coins.removeIf(coin -> inMagnetRange(head, heading, coin));
        holder.growBy(before - coins.size());
    }

    /**
     * Checks the magnet area relative to the direction the snake faces.
     * @param head magnet holder head cell
     * @param heading magnet holder direction
     * @param coin coin cell to check
     * @return whether the coin is up to three cells forward and three cells to either side
     */
    private static boolean inMagnetRange(Point head, char heading, Point coin) {
        int dx = coin.x - head.x;
        int dy = coin.y - head.y;
        // Measure forward and sideways from the head so the area turns with the snake.
        int forward = switch (heading) {
            case 'U' -> -dy;
            case 'D' -> dy;
            case 'L' -> -dx;
            default -> dx;
        };
        int sideways = heading == 'U' || heading == 'D' ? dx : dy;
        return forward >= 0 && forward <= MAGNET_RANGE && Math.abs(sideways) <= MAGNET_RANGE;
    }

    /**
     * Checks whether a dropped coin can be placed on a cell.
     * @param cell proposed drop cell
     * @return whether the cell is inside the field and unoccupied
     */
    private boolean canReceiveCoin(Point cell) {
        return cell.x >= 0 && cell.y >= 0 && cell.x < SIZE && cell.y < SIZE
                && !walls.contains(cell) && !coins.contains(cell) && !cell.equals(magnetOnBoard)
                && items.at(cell) == null && !isOccupied(cell);
    }

    /**
     * Measures the number of horizontal and vertical steps between two cells.
     * @param first first cell
     * @param second second cell
     * @return sum of the horizontal and vertical gaps
     */
    private static int distanceBetween(Point first, Point second) {
        return Math.abs(first.x - second.x) + Math.abs(first.y - second.y);
    }

    /**
     * Locates the uncollected magnet for drawing.
     * @return the magnet's cell while it can be collected, or null
     */
    public Point getMagnet() {
        return magnetOnBoard == null ? null : new Point(magnetOnBoard);
    }

    /**
     * Identifies the current magnet holder.
     * @return the participant with an active magnet, or -1 while it is inactive
     */
    public int getMagnetOwner() {
        return magnet.owner();
    }

    /**
     * Checks for a living snake on a cell.
     * @param cell cell to check
     * @return whether that cell contains a head or body segment
     */
    private boolean isOccupied(Point cell) {
        for (int i = 0; i < snakes.size(); i++) {
            if (alive[i] && snakes.get(i).occupies(cell)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Provides the configured interior wall positions.
     * @return copies of the fixed wall cells for drawing
     */
    public List<Point> getWalls() {
        return walls.getObstacles();
    }

    /**
     * Provides the current positions of all ordinary coins.
     * @return independent copies of the currently available coin positions
     */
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

    /**
     * Provides the camera focus even after the player is eliminated.
     * @return a copy of the player's head, including its last position after a loss
     */
    public Point getPlayerHead() {
        return snakes.getFirst().getHead();
    }

    /**
     * Provides the match size for the survivor display.
     * @return the initial participant count, including the player
     */
    public int getParticipantCount() {
        return snakes.size();
    }

    /**
     * Counts the remaining participants.
     * @return the number of snakes still on the board
     */
    public int getSurvivors() {
        return survivors;
    }

    /**
     * Determines the match outcome from the player and survivor states.
     * @return a win if only the player survives, a loss if only rivals survive,
     *         a draw if nobody survives, or playing while the player and a rival remain
     */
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
