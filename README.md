# Snake Game

## GitHub

[Conway-Deng/COMP2042-Snake-Game](https://github.com/Conway-Deng/COMP2042-Snake-Game). Maintained from the [COMP2042 starter game](https://github.com/kooitt/CW2026).

## Compilation Instructions

1. Install a **64-bit JDK 25**. On Windows, set `JAVA_HOME` to the JDK folder containing `bin` and add `%JAVA_HOME%\bin` to your user `Path`. Open a new PowerShell window and check `Test-Path "$env:JAVA_HOME\bin\javac.exe"` returns `True`. Check `java -version` and `javac -version` in a terminal. The Windows build was tested with JDK 25.0.2, Maven Wrapper 3.9.9 and JavaFX 25.0.1. The compiler release is 21. Use JDK 25 to reproduce this build and run its JavaFX libraries.
2. Unzip the project and open the **snake-game** folder containing `pom.xml` in IntelliJ IDEA. Select JDK 25 as the project SDK and Maven runner JDK. The wrapper downloads Maven and any missing dependencies on the first build.
3. In that folder run `.\mvnw.cmd clean test` in PowerShell. This compiles the sources and runs the JUnit tests. On macOS or Linux use `sh ./mvnw clean test`.
4. Start the game with `.\mvnw.cmd javafx:run` on Windows or `sh ./mvnw javafx:run` on macOS or Linux. In IntelliJ the same goal is under **Maven → Plugins → javafx → javafx:run**. Select Start to begin Level 1.
5. To regenerate the linked class and method documentation, run `.\mvnw.cmd javadoc:javadoc` and open `Javadoc/apidocs/index.html` in the project. The submission's standalone documentation starts at `Javadoc/index.html`.

## Implemented and Working Properly

| What to try | What happens |
|---|---|
| Level 1: Classic | Classic Snake on a 20 × 20 board. Left, Up or Down (A, W or S) starts movement from the initial position. Collect coins for points and avoid walls, obstacles and your body. Gold gives extra points, rainbow increases speed temporarily, blue permits a temporary border crossing, and silver creates obstacles. |
| Level 2: Arena | Enter an open 40 × 40 field. The 21 × 21 camera keeps P at its centre and fills the area outside the map with black. Only the outer border is a wall. Steer P against four robots. Arena uses the original green snake and coin artwork on the same cream board as Classic. A blue P marks the player and red numbers mark the rivals. Coins grow the snake. Any snake can use its body to cut off any rival. Two heads entering the same cell both crash. Eliminated snakes drop coins that any survivor can collect. Each pickup activates when a snake collects it. Survive as the last snake to win. |
| Controls | Arrow keys and WASD steer and reject a direct reversal. P shows a pause message, a valid direction key resumes, Tab retries the current round and Esc returns to the menu. Drag an edge to resize the square game window. Maximize the window or use plus and minus to switch full screen on or off. The board stays centred with square cells. |
| Coin sound | Set Volume in the menu before starting. Classic pickups play the supplied clip at the chosen level. Zero mutes it. |
| Classic restart and placement | A restart clears old corners and obstacles, restores the current target, and rebuilds the map. A pickup spawns on a free cell. Random obstacles occupy distinct free cells inside the board. |

Level 1 presents the original coin colours one at a time, in this order: red, gold, blue, rainbow and silver. Each coin appears in a random free cell. Silver comes last so you can try the other colours before walls appear. Collect all five in one run to reveal **Next Level**. The board keeps moving and returns to random coins, so you can keep playing Classic or click through to Arena. The unlock remains available after Tab in the same session. Returning to the menu and selecting Start begins a new session.

In Arena, the robots look for nearby pickups and prefer a safe route to the magnet. They give longer rivals more space and try to cross in front of shorter rivals when they can safely cut off a route. At equal lengths, robots 1 and 3 are more likely to try an interception, and robots 2 and 4 give an immediate coin higher priority.

Arena ends in a win if P is the only survivor, a loss if P crashes while any robot survives, or a draw if all remaining snakes crash in the same step. The result appears above the board. Press Tab to start another match.

Before chasing a pickup, a robot looks up to three moves ahead for an escape. Near an outside wall it can turn left or right. When two routes are equally safe, it avoids cells it has repeatedly visited, helping it break out of short loops. A snake with no legal way out is eliminated under the usual collision rules.

The JUnit suite covers score, turn rules, borders, tail rotation, board capacity, coin selection, camera tracking and Arena collisions and steering. The pull request workflow compiles the project, runs tests and generates Javadoc on Windows and Ubuntu.

A diamond adds two segments to the snake that collects it. The Arena legend shows the same five pickup icons as the board. Special pickups spawn on free cells and return after a short delay.

A helmet pickup immediately adds a transparent shield for 12 turns, about two seconds of play. It protects against repeated collisions with the outer wall and lets the snake cross rival bodies. The border still stops movement. If the shield runs out while the head still overlaps a rival or the snake is still trying to move into the wall, the snake crashes. Head-on crashes and self-collisions still count. Pausing freezes the shield timer.

Speed boots take effect immediately for the next nine moves. Only the collector speeds up, moving one cell every 130 ms instead of 170 ms (about 1.31 times as fast for 1.17 seconds). The snake can steer between moves, and every move checks walls, snakes and pickups. Pausing freezes the movement clock.

The magnet starts on pickup and lasts about three seconds of play. Each turn it instantly collects every coin up to three cells ahead and three cells to either side of the snake's head. Coins directly to the side count, and each collected coin adds one segment. The range rotates as the snake turns. Players and robots use the same rule.

Pick up the scout stone to reveal every living rival outside your view for 18 turns (about three seconds). Each arrow above the board points from your head towards that rival's current head. The distance uses the larger of the horizontal and vertical gaps. An arrow disappears as its rival enters view or is eliminated. Player and robots use the same 21 × 21 normal view and get the same information from the stone. Robots may move toward the nearest revealed rival when the route is safe. Robots 2 and 4 favour food they can already see.

## Implemented but Not Working Properly

No reproducible fault was observed in the routes above. Audio clip loading was checked programmatically. Audible output depends on the playback device. If audio is unavailable, play can continue without the pickup sound.

## Features Not Implemented

There is no difficulty selector in the menu. Classic uses the starter's normal setting.  Volume is kept while the menu is open and resets to its default when the application is relaunched.

## New Java Classes

Production paths below start at `src/main/java/com/comp2042/`. Test paths start at `src/test/java/com/comp2042/`.

| Class or test file | Purpose |
|---|---|
| `model/Arena.java` | Moves participants together, resolves crashes and places coins. |
| `controller/ArenaController.java` | Starts and retries matches and handles keyboard input. |
| `view/ArenaView.java` | Draws the area around the player, the world boundary, pickups and match controls. |
| `view/SnakeSprites.java` | Shares the starter artwork and sprite drawing across both game views. |
| `view/BoardPane.java` | Fits the Classic and Arena canvases to the available space. |
| `model/ArenaTest.java` | Checks safe starts, collisions, competition between robots, steering priorities, dropped coins and magnet use. |
| `model/CoinFactory.java` | Selects and constructs the next coin. It places the five training colours in order, then resumes the existing random selection. |
| `view/GameAudio.java` | Loads the existing WAV on first use and plays it at the selected volume. |
| `controller/GameControllerTest.java` | Checks reverse keys and a sequence of key presses between moves, including holding a key before turning. |
| `model/LevelProgressTest.java` | Checks the five training colours, the unlock and retry behaviour. |
| `model/GameTest.java` | Checks adding points and resetting them. |
| `view/BoardPaneTest.java` | Checks that cells stay square as the window changes shape. |
| `view/ArenaViewTest.java` | Checks camera following and keeping the player centred at map edges. |
| `view/SnakeSpritesTest.java` | Checks the four rotations of the starter corner sprite. |
| `view/GameViewTest.java` | Checks the tail sprite angle for each direction, both inside the board and across an edge. |
| `model/SnakeTest.java` | Checks border behaviour, growth after a pickup, self-collision and entry into a departing tail cell. |
| `model/BoardTest.java` | Checks near-full placement and restoration of the win target. |
| `model/CoinFactoryTest.java` | Checks selection, points, movement bonuses and silver obstacle requests. |

## Modified Java Classes

| File under the production path above | Change and reason |
|---|---|
| `Main.java`, `view/ViewManager.java` | Updated references after moving the classes into packages and documented the entry point and the two windows. The menu is still loaded from FXML. |
| `controller/MainMenuController.java` | Starts Level 1, switches the same window to Arena on request and returns to the existing menu when the window closes. |
| `controller/GameController.java` | Keeps input private, rejects reversals, delegates coin creation and advances a round one tick at a time. Retry resets the snake, obstacles and target. |
| `view/GameView.java` | Owns sprites, board drawing, overlays and status. Each frame reads the body positions once and rotates the canvas around the centre of each cell to draw its sprite. This avoids creating a new image for every segment on each move. Score and controls sit above the board. |
| `model/Snake.java` | Calculates movement and collisions without loading JavaFX images. Position accessors return copies so outside code cannot move the snake by changing a returned point. |
| `model/Game.java` | Tracks pickups and points, adjusts the Classic win target for obstacles and remembers when Level 2 is unlocked. |
| `model/Obstacle.java` | Chooses in-bounds, unoccupied cells for random obstacles. |
| `model/Coin.java` | Chooses from available cells and provides a sprite path for the view. This avoids repeated random guesses on a crowded board. |
| `model/BlueCoin.java`, `model/GoldCoin.java`, `model/RainbowCoin.java`, `model/SilverCoin.java` | Each identifies its sprite and overrides the reward that makes it special. The controller reads the reward from the coin, applies it and clears temporary bonuses on the next pickup. |

`src/main/resources/resources/views/MainMenu.fxml` and `styling.css` provide the new menu controls. `pom.xml` defines testing, packaging and documentation. The workflow lives under `.github/workflows/`.

## Unexpected Problems

- The starter wrapper pointed to a Maven distribution named only `3`. Specifying the full `3.9.9` release in `.mvn/wrapper/maven-wrapper.properties` lets a clean checkout obtain Maven.
- Running `Main` directly as an ordinary IntelliJ Java application could report missing JavaFX runtime components. The Maven JavaFX goal starts the game with the JavaFX libraries declared in `pom.xml`.
- Random coin selection made a duplicated condition easy to miss during play. Factory tests use known rolls to check gold and rainbow independently.
- Walls could occupy an invalid cell or make random placement retry indefinitely on a crowded board. Scanning valid cells bounds the work. A 4 × 4 regression test requests more obstacles than can fit.
- When the longer snake crossed a border after a blue pickup, the tail could point right while moving up, down or left. The view now recognises neighbouring body cells on opposite edges when rotating the tail.
- Holding the current arrow used to consume the turn for that tick. The controller now reserves it for a direction change. An opposite arrow is ignored while waiting to start or resume.
- A Windows-generated source ZIP gave the Unix wrapper Windows line endings. The shell rejected the script before Maven started. Git now exports the Unix script and wrapper properties with LF and the Windows command file with CRLF.
- The drawing method now rotates the canvas and draws each sprite directly, avoiding a separate image snapshot for each segment.
- A robot could chase a coin into a corner with no way out two moves later, or keep circling the same cells. Three-move lookahead and recent head positions address those cases. Fixed-board tests verify turns at all four edges, leaving a dead end early and breaking a repeated route.
