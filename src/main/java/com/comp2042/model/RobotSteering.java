package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Chooses a robot's next turn from the current board and its own recent route. */
final class RobotSteering {
    private static final int RIVAL_RANGE = 5;
    private static final int PICKUP_PURSUIT_RANGE = 5;
    private static final int LOOKAHEAD_STEPS = 3;
    private static final int RECENT_MOVE_LIMIT = 16;
    private static final char[] DIRECTIONS = {'U', 'D', 'L', 'R'};
    private final List<List<Point>> recentHeads = new ArrayList<>();

    /**
     * Starts a route history for each participant.
     * @param starts starting head positions in participant order
     */
    RobotSteering(List<Point> starts) {
        for (Point start : starts) {
            recentHeads.add(new ArrayList<>(List.of(new Point(start))));
        }
    }

    /**
     * Records a committed move so the robot can spot repeated routes.
     * @param index participant that moved
     * @param cell new head position
     */
    void rememberMove(int index, Point cell) {
        List<Point> route = recentHeads.get(index);
        route.add(new Point(cell));
        if (route.size() > RECENT_MOVE_LIMIT) {
            route.removeFirst();
        }
    }

    /**
     * Ranks legal turns using the visible board before any snake moves.
     * @param arena current board and match rules
     * @param index participant whose turn is being chosen
     * @return selected direction, or the current direction if every turn is blocked
     */
    char chooseTurn(Arena arena, int index) {
        Point head = arena.headAt(index);
        char heading = arena.headingAt(index);
        int robotLength = arena.lengthOf(index);
        List<Point> rivalNextCells = new ArrayList<>();
        Point smallerTarget = null;
        Point smallerInterception = null;
        int smallestLength = robotLength;
        int smallestDistance = Integer.MAX_VALUE;
        List<Point> largerRivals = new ArrayList<>();
        List<Point> equalInterceptions = new ArrayList<>();
        for (int i = 0; i < arena.getParticipantCount(); i++) {
            if (i == index || !arena.isAlive(i)) {
                continue;
            }
            Point rivalHead = arena.headAt(i);
            if (!Arena.onScreen(head, rivalHead)) {
                continue;
            }
            char rivalHeading = arena.headingAt(i);
            Point next = Snake.nextCell(rivalHead, rivalHeading);
            boolean canContinue = arena.canEnter(i, next);
            if (canContinue) {
                rivalNextCells.add(next);
            }
            int rivalDistance = distanceBetween(head, rivalHead);
            if (rivalDistance > RIVAL_RANGE) {
                continue;
            }
            int rivalLength = arena.lengthOf(i);
            int sizeDifference = rivalLength - robotLength;
            if (sizeDifference > 0) {
                largerRivals.add(canContinue ? next : rivalHead);
                continue;
            }
            Point after = Snake.nextCell(next, rivalHeading);
            boolean canIntercept = canContinue && arena.canEnter(i, after);
            if (sizeDifference < 0 && (rivalLength < smallestLength
                    || rivalLength == smallestLength && rivalDistance < smallestDistance)) {
                smallestLength = rivalLength;
                smallestDistance = rivalDistance;
                smallerTarget = canContinue ? next : rivalHead;
                smallerInterception = canIntercept ? after : null;
            } else if (sizeDifference == 0 && canIntercept) {
                equalInterceptions.add(after);
            }
        }

        char bestDirection = heading;
        int bestSafety = -1;
        int bestRisk = Integer.MAX_VALUE;
        boolean bestRepeats = true;
        int bestTactic = -1;
        int bestDistance = Integer.MAX_VALUE;
        int bestOpenSides = -1;
        List<Point> body = arena.getCells(index);
        // At equal lengths, robots 2 and 4 are more willing to pick up a coin.
        boolean prefersFood = index % 2 == 0;
        Point scoutTarget = nearestScoutHead(arena, index, head);
        List<Point> coins = arena.getCoins();
        for (char direction : DIRECTIONS) {
            if (direction == Snake.opposite(heading)) {
                continue;
            }
            Point next = Snake.nextCell(head, direction);
            if (!arena.canEnter(index, next)) {
                continue;
            }

            int safety = rivalNextCells.contains(next) ? 0
                    : 1 + safeMovesAhead(arena, index, afterMove(arena, body, next), direction,
                            rivalNextCells, LOOKAHEAD_STEPS - 1);
            int risk = largerRivalRisk(next, largerRivals);
            boolean repeats = Collections.frequency(recentHeads.get(index), next) >= 2;
            int tactic = movePriority(arena, head, next, safety >= 2 && next.equals(smallerInterception),
                    safety >= 2 && equalInterceptions.contains(next), smallerTarget, prefersFood);
            int distance = visiblePickupDistance(coins, head, next);
            if (scoutTarget != null && (!prefersFood || distance == Arena.SIZE * 2)) {
                distance = distanceBetween(next, scoutTarget);
            }
            int openSides = openWallSides(arena, next);
            boolean betterSpace = openSides > bestOpenSides
                    || openSides == bestOpenSides && direction == heading;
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
        if (bestSafety < 0 && arena.helmetActive(index)) {
            for (char direction : DIRECTIONS) {
                Point next = Snake.nextCell(head, direction);
                if (direction != Snake.opposite(heading) && !rivalNextCells.contains(next)
                        && arena.canCrossRivalBody(index, next)) {
                    return direction;
                }
            }
        }
        return bestDirection;
    }

    /**
     * Looks for the longest safe route within the remaining search depth. It moves a copy of the snake
     * and estimates rival moves from the current board.
     * @param arena match rules and board positions
     * @param index participant whose route is being checked
     * @param body simulated body ordered from tail to head
     * @param heading heading at the simulated head
     * @param rivalNextCells cells that nearby rivals may enter next
     * @param remaining maximum number of further steps to try
     * @return number of consecutive safe steps found
     */
    private int safeMovesAhead(Arena arena, int index, List<Point> body, char heading,
                               List<Point> rivalNextCells, int remaining) {
        if (remaining == 0) {
            return 0;
        }
        int best = 0;
        for (char direction : DIRECTIONS) {
            if (direction == Snake.opposite(heading)) {
                continue;
            }
            Point next = Snake.nextCell(body.getLast(), direction);
            if (arena.isWall(next) || arena.opponentOccupies(index, next) || rivalNextCells.contains(next)
                    || body.contains(next)) {
                continue;
            }
            int safe = 1 + safeMovesAhead(arena, index, afterMove(arena, body, next), direction,
                    rivalNextCells, remaining - 1);
            if (safe == remaining) {
                return safe;
            }
            best = Math.max(best, safe);
        }
        return best;
    }

    /**
     * Copies the simulated body and updates its head and tail for a candidate move.
     * @param arena match rules and board positions
     * @param body current simulated body from tail to head
     * @param next proposed next head cell
     * @return the simulated body after the move
     */
    private List<Point> afterMove(Arena arena, List<Point> body, Point next) {
        List<Point> moved = new ArrayList<>(body);
        if (arena.itemAt(next) == ArenaItem.DIAMOND) {
            moved.add(0, body.getFirst());
        } else if (!arena.hasCoin(next)) {
            moved.removeFirst();
        }
        moved.add(next);
        return moved;
    }

    /**
     * Counts neighbouring cells that the field boundary leaves open.
     * @param arena match rules and board positions
     * @param cell cell being evaluated
     * @return number of neighbouring cells within the field
     */
    private int openWallSides(Arena arena, Point cell) {
        int open = 0;
        for (char direction : DIRECTIONS) {
            if (!arena.isWall(Snake.nextCell(cell, direction))) {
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
     * @param arena match rules and board positions
     * @param head current head cell
     * @param next candidate head cell
     * @param blocksSmaller whether the move can cut off a smaller rival
     * @param blocksEqual whether the move can cut off an equal-length rival
     * @param smallerTarget estimated position of the shortest nearby rival, or null
     * @param prefersFood whether this robot favours food when evenly matched
     * @return priority score for the candidate, with higher scores preferred
     */
    private int movePriority(Arena arena, Point head, Point next, boolean blocksSmaller, boolean blocksEqual,
                             Point smallerTarget, boolean prefersFood) {
        if (blocksSmaller) {
            return 7;
        }
        if (smallerTarget != null && distanceBetween(next, smallerTarget) < distanceBetween(head, smallerTarget)) {
            return 6;
        }
        Point magnetOnBoard = arena.getMagnet();
        if (magnetOnBoard != null && distanceBetween(head, magnetOnBoard) <= PICKUP_PURSUIT_RANGE
                && distanceBetween(next, magnetOnBoard) < distanceBetween(head, magnetOnBoard)) {
            return 5;
        }
        for (ArenaItem item : ArenaItem.values()) {
            Point cell = arena.getItemPosition(item);
            if (cell != null && distanceBetween(head, cell) <= PICKUP_PURSUIT_RANGE
                    && distanceBetween(next, cell) < distanceBetween(head, cell)) {
                return 4;
            }
        }
        if (blocksEqual && !prefersFood) {
            return 3;
        }
        if (arena.hasCoin(next)) {
            return 2;
        }
        return blocksEqual ? 1 : 0;
    }

    /**
     * Measures the remaining distance to the closest coin the snake can currently see.
     * @param coins current ordinary coin positions
     * @param head current head cell, used to determine visibility
     * @param next candidate head cell, used to measure distance
     * @return fewest grid steps to a visible coin, or twice the field width if no coin is visible
     */
    private int visiblePickupDistance(List<Point> coins, Point head, Point next) {
        int nearest = Arena.SIZE * 2;
        for (Point coin : coins) {
            if (Arena.onScreen(head, coin)) {
                nearest = Math.min(nearest, distanceBetween(next, coin));
            }
        }
        return nearest;
    }

    /**
     * Selects the closest rival head revealed outside the normal view.
     * @param arena match supplying scout information
     * @param index participant using the scout stone
     * @param head current head cell of that participant
     * @return the revealed head position, or null if no rival is revealed
     */
    private Point nearestScoutHead(Arena arena, int index, Point head) {
        Point nearest = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Point other : arena.scoutRivals(index).values()) {
            int distance = Arena.scoutDistance(head, other);
            if (distance < bestDistance) {
                nearest = other;
                bestDistance = distance;
            }
        }
        return nearest;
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
}
