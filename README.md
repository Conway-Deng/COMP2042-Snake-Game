# Snake Game

## GitHub

[Conway-Deng/COMP2042-Snake-Game](https://github.com/Conway-Deng/COMP2042-Snake-Game). Maintained from the [COMP2042 starter game](https://github.com/kooitt/CW2026).

## Compilation Instructions

1. Install a **64-bit JDK 25**. On Windows, set `JAVA_HOME` to the JDK folder containing `bin` and add `%JAVA_HOME%\bin` to your user `Path`. Open a new PowerShell window and check `Test-Path "$env:JAVA_HOME\bin\javac.exe"` returns `True`. Check `java -version` and `javac -version` in a terminal. The Windows build was tested with JDK 25.0.2, Maven Wrapper 3.9.9 and JavaFX 25.0.1. The compiler release is 21. Use JDK 25 to reproduce this build and run its JavaFX libraries.
2. Unzip the project and open the **snake-game** folder containing `pom.xml` in IntelliJ IDEA. Select JDK 25 as the project SDK and Maven runner JDK. The wrapper downloads Maven and any missing dependencies on the first build.
3. In that folder run `.\mvnw.cmd clean test` in PowerShell. This compiles the sources and runs the JUnit tests. On macOS or Linux use `sh ./mvnw clean test`.
4. Start the game with `.\mvnw.cmd javafx:run` on Windows or `sh ./mvnw javafx:run` on macOS or Linux. In IntelliJ the same goal is under **Maven → Plugins → javafx → javafx:run**. Choose a difficulty and select **Start** to begin Level 1. Normal is selected by default.
5. To regenerate the linked class and method documentation, run `.\mvnw.cmd javadoc:javadoc` on Windows or `sh ./mvnw javadoc:javadoc` on macOS or Linux and open `Javadoc/apidocs/index.html` in the project. The submission's standalone documentation starts at `Javadoc/index.html`.

## Implemented and Working Properly

### Classic and Arena

Open the difficulty selector above **Start** to choose Easy, Normal or Hard. Normal is selected when the application opens. Easy and Normal move once about every 118 ms. Easy wraps at the edge of the board. Hard moves once about every 77 ms and shares Normal's wall rules. A blue coin temporarily allows wrapping on Normal and Hard. All three difficulties can hit an obstacle or the snake's own body.

| Stage | How to play | Goal |
|---|---|---|
| Level 1 · Classic | On the 20 × 20 board, press Left, Up or Down (A, W or S) to start. Collect red, gold, blue, rainbow and silver in order. Each appears in a random free cell. Gold gives extra points, blue allows wrapping, rainbow speeds up movement and silver places obstacles. | Collect the five colours in one run to unlock **Next Level**. Continue collecting random coins or enter Arena. Filling the playable board wins Classic. |
| Level 2 · Arena | You are the green snake marked with a blue **P**. Four robots, marked in red, compete on the same open 40 × 40 field. The 21 × 21 camera follows your head. Each coin grows a snake by one segment. A snake that crashes leaves coins behind. | Use your body to cut off rivals and survive the other four snakes. Two heads entering the same cell both crash. If the player dies with a surviving rival, it is a loss. If all remaining snakes die on the same step, it is a draw. |

In Classic, silver can appear again through random selection when the board has no obstacles. Tab clears obstacles and points and keeps the selected difficulty. An earned Arena unlock also survives Tab. Esc returns to the menu, where Start begins a fresh session. Classic pickups play the supplied sound at the menu volume.

Both levels support arrows and WASD. P pauses, a valid direction resumes, Tab restarts and Esc returns to the menu. Drag the window to resize it or use plus and minus to enter or leave full screen. Both levels draw the starter sprites, keep cells square and centre the board. In Arena, space beyond the field is shown in black.

### Sound and volume

One quiet track loops from the main menu through Classic and Arena. The **Volume** slider controls both the music and the original Classic pickup sound. Clear **Sound** to mute both while keeping the slider setting. Moving the slider to zero also silences both.

Music credit — “8-Bit Curious Theme” by emanresU, released under CC0. [Source and licence](https://opengameart.org/content/8-bit-curious-theme).

### Arena pickups and opponents

Pickups take effect as soon as a snake reaches them. Players and robots follow the same pickup and collision rules.

| Pickup | Effect |
|---|---|
| Diamond | Adds two segments. |
| Magnet | For about three seconds, collects coins up to three cells ahead and three to either side, including coins directly to either side. Each coin adds a segment. |
| Glass helmet | For about two seconds, it lets a snake cross rival bodies and stops it at the border. When protection expires, a snake still overlapping a rival or pushing against the wall crashes. Self-collisions and head-on crashes still count. |
| Speed boots | The collector moves one cell every 80 ms for 15 moves (about 1.20 s). Other snakes keep their normal 120 ms interval. These intervals are close to Classic Normal (118 ms) and its rainbow-coin boost (74 ms). There is time to turn between moves. |
| Scout stone | For about three seconds, arrows around your head point towards living rivals outside the view. Each number shows the greater of the horizontal and vertical gaps in cells. An arrow disappears when its rival enters view, crashes or the effect ends. |

Robots check up to three moves ahead before chasing a pickup or trying to cut off a rival. They give larger snakes room and prioritise the shortest nearby rival when a safe attack is available. If the shortest rivals are equally long, the closer one takes priority. Each robot chooses from the visible board independently, so two can approach the same rival or even collide while trying. Robots can intercept either the player or another robot. At equal lengths, robots 1 and 3 favour interceptions, while robots 2 and 4 favour nearby food. A scout stone also lets a robot locate off-screen rivals. Pausing freezes the match clock and timed effects.

Arena checks the destination against the grid at the start of the move. An unprotected head that enters an occupied body or tail cell crashes on that move, even if the tail would have moved away. A glass helmet can cross an opponent's body or hold the snake at the outside wall, and it cannot protect against self-collisions or head-on crashes. The view takes its animation time from the movement clock. It draws the connected snake sprites together so turns stay joined and the player's head stays centred. A large WIN, LOSE or DRAW appears when the match ends.

### Refactoring and Design Patterns

The final suite runs 97 JUnit test cases. Each pull request to master runs the build, tests and Javadoc on Windows and Ubuntu.

| Design decision | What changed and why | How it is checked |
|---|---|---|
| MVC-style separation and single responsibility | The starter `Snake` loaded JavaFX images itself. `model/Snake.java` now handles movement and collisions, `view/SnakeSprites.java` and `view/GameView.java` handle drawing, and `controller/GameController.java` coordinates input and updates. Movement rules can be checked without a game window. | `SnakeTest` checks movement, growth, self-collision and wrapping. `GameViewTest` checks the tail direction after wrapping. |
| Simple Factory | The starter controller chose and constructed each coin and repeated the same condition for gold and rainbow. `model/CoinFactory.java` now selects and creates the coin in one place. | `CoinFactoryTest` checks fixed rolls, including gold and rainbow. `LevelProgressTest` checks the five colours and the unlock on all three difficulties. |
| Polymorphism | The starter controller checked coin types to decide rewards. `GameController.applyCoinReward()` now calls methods on `Coin`. Subclasses such as `GoldCoin` and `RainbowCoin` override the reward they supply. | `CoinFactoryTest` checks points, speed, wrapping and the silver wall rule. |
| Robot steering | `model/RobotSteering.java` chooses robot routes separately from scoring and collisions, so tactics can change independently. | `ArenaTest` checks safe wall turns, escaping repeated routes and choosing shorter rivals. |
| Simultaneous movement | `model/Arena.java` checks all snakes due to move against the same board before updating survivors, so the result does not depend on processing order. | `ArenaTest` checks simultaneous crashes and match results. `ArenaItemTest` checks shield expiry, faster movement and tracking live rivals. |

## Implemented but Not Working Properly

No reproducible fault was observed in the routes above. Audio playback depends on the playback device. If audio is unavailable, both modes can still be played.

## Features Not Implemented

Difficulty, master volume and the sound toggle are kept for the current session. Saving preferences to disk was left out because the settings are available in the main menu.

## New Java Classes

Production paths below start at `src/main/java/com/comp2042/`. Test paths start at `src/test/java/com/comp2042/`.

| Class or test file | Purpose |
|---|---|
| `model/ArenaItem.java`, `model/ArenaItems.java` | Identify diamond, helmet, boots and scout pickups and track their positions and respawn delays. Arena manages the magnet position separately. |
| `model/PickupEffect.java` | Tracks the holder and remaining turns of each Arena effect, with `-1` for an inactive effect. |
| `model/ArenaItemTest.java` | Checks pickup effects, competition and timing using fixed starts. |
| `model/PickupEffectTest.java` | Checks effect expiry and independent owners. |
| `model/Arena.java` | Owns the match state, applies directions together, resolves crashes and places coins. |
| `model/RobotSteering.java` | Chooses robot turns from the current board and records each participant's recent route. |
| `controller/ArenaController.java` | Starts and retries matches and handles keyboard input. |
| `view/ArenaView.java` | Draws the area around the player, pickups, scout arrows, match controls and the result over the board. |
| `view/SnakeMotion.java` | Computes one shared offset for each snake and keeps the camera aligned with the player. |
| `view/SnakeSprites.java` | Shares the starter artwork and sprite drawing across both game views. |
| `view/BoardPane.java` | Fits the Classic and Arena canvases to the available space. |
| `model/ArenaTest.java` | Checks safe starts, collisions, competition between robots, steering priorities, dropped coins and magnet use. |
| `model/CoinFactory.java` | Selects and constructs the next coin. It places the five training colours in order, then resumes the existing random selection. |
| `view/GameAudio.java` | Plays the original coin sound and manages one background track, both under shared volume and mute settings. |
| `controller/GameControllerTest.java` | Checks reverse keys and a sequence of key presses between moves, including holding a key before turning. |
| `model/LevelProgressTest.java` | Checks the five training colours, the unlock and retry behaviour. |
| `model/GameTest.java` | Checks adding points and resetting them. |
| `view/BoardPaneTest.java` | Checks that cells stay square as the window changes shape. |
| `view/ArenaViewTest.java` | Checks camera centring, connected turns, early movement updates and scout arrow spacing. |
| `view/SnakeSpritesTest.java` | Checks the four rotations of the starter corner sprite. |
| `view/GameViewTest.java` | Checks the tail sprite angle for each direction, both inside the board and across an edge. |
| `model/SnakeTest.java` | Checks border behaviour, growth after a pickup, self-collision and entry into a departing tail cell. |
| `model/BoardTest.java` | Checks near-full placement and restoration of the win target. |
| `model/CoinFactoryTest.java` | Checks selection, points, movement bonuses and silver obstacle requests. |

## Modified Java Classes

| File under the production path above | Change and reason |
|---|---|
| `Main.java`, `view/ViewManager.java` | Updated references after moving the classes into packages and documented the entry point and the two windows. Main starts one shared audio service and disposes of its music player on exit. |
| `controller/MainMenuController.java` | Starts Level 1 with the chosen original difficulty, switches the same window to Arena on request and returns to the existing menu when the window closes. The menu connects the shared sound switch and volume slider. |
| `controller/GameController.java` | Keeps input private, rejects reversals, delegates coin creation and advances a round one tick at a time. Retry resets the snake, obstacles and target. |
| `view/GameView.java` | Draws the board, overlays and status, using the original images shared through `SnakeSprites`. Each frame reads the body positions once and rotates the canvas around each sprite's centre. This avoids creating a new image for every segment on each move. Score and controls sit above the board. |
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
