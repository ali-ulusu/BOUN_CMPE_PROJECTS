// Name: Ali ULUSU
// ID: 2024400312

import java.awt.event.KeyEvent;

public class Game {

    // Game flow states shown in the UI and used by the update loop.
    public enum GameState {
        START_SCREEN,
        READY,
        PLAYING,
        PAUSED,
        WON,
        LOST,
    }

    // Grid movement directions and their row/column deltas.
    public enum Direction {
        UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1), NONE(0, 0);

        // Row delta for one tile step.
        private final int dRow;
        // Column delta for one tile step.
        private final int dCol;

        // Bind direction to its row/column deltas.
        Direction(int dRow, int dCol) {
            this.dRow = dRow;
            this.dCol = dCol;
        }

        // Expose row delta for movement checks.
        public int getDRow() { return dRow; }
        // Expose column delta for movement checks.
        public int getDCol() { return dCol; }
    }

    // Player entity controlled by the user.
    private final Player player;
    // All enemy entities in the level.
    private final Enemy[] enemies;
    // Current game state used by update/render logic.
    private GameState gameState;
    // Map data used for walls, pellets, and spawn points.
    private final MapData mapData;

    // Timer for READY screen countdown.
    private int readyTimer;
    // Fixed duration (frames) for READY state.
    private static final int READY_DURATION = 60;

    // Remaining pellets used for win condition.
    private int pelletCount;
    // Distance threshold for collision detection.
    private static final double COLLISION_THRESHOLD = 0.75;

    // Debounce flag to toggle pause on single key press.
    private boolean pauseKeyDown;

    // Initialize core game state with player, enemies, and map.
    public Game(Player player, Enemy[] enemies, MapData mapData) {
        this.player = player;
        this.enemies = enemies;
        this.mapData = mapData;
        this.gameState = GameState.START_SCREEN;
        this.pauseKeyDown = false;
    }

    // Expose the player instance to other components.
    public Player getPlayer() {
        return player;
    }

    // Expose the enemies array to the renderer.
    public Enemy[] getEnemies() {
        return enemies;
    }

    // Expose current game state for UI logic.
    public GameState getGameState() {
        return gameState;
    }


    // Read keyboard input and update requested actions.
    public void handleInput() {
        // Q — quit from any state
        if (StdDraw.isKeyPressed(KeyEvent.VK_Q)) {
            System.exit(0);
        }

        boolean isPausePressed = StdDraw.isKeyPressed(KeyEvent.VK_P);
        if (isPausePressed && !pauseKeyDown) {
            if (gameState == GameState.PLAYING) {
                gameState = GameState.PAUSED;
            } else if (gameState == GameState.PAUSED) {
                gameState = GameState.PLAYING;
            }
        }
        pauseKeyDown = isPausePressed;

        // SPACE — start game from start screen
        if (StdDraw.isKeyPressed(KeyEvent.VK_SPACE)) {
            if (gameState == GameState.START_SCREEN) {
                startGame();
            }
        }

        // R — restart from LOST or WON
        if (StdDraw.isKeyPressed(KeyEvent.VK_R)) {
            if (gameState == GameState.LOST || gameState == GameState.WON) {
                resetGame();
            }
        }

        // Arrow keys — only in PLAYING state
        if (gameState == GameState.PLAYING) {
            if (StdDraw.isKeyPressed(KeyEvent.VK_UP)) {
                player.setRequestedDirection(Direction.UP);
            } else if (StdDraw.isKeyPressed(KeyEvent.VK_DOWN)) {
                player.setRequestedDirection(Direction.DOWN);
            } else if (StdDraw.isKeyPressed(KeyEvent.VK_LEFT)) {
                player.setRequestedDirection(Direction.LEFT);
            } else if (StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)) {
                player.setRequestedDirection(Direction.RIGHT);
            }
        }
    }

    // Advance the game simulation by one frame.
    public void update() {
        if (gameState == GameState.READY) {
            readyTimer++;
            if (readyTimer >= READY_DURATION) {
                gameState = GameState.PLAYING;
            }
        } else if (gameState == GameState.PLAYING) {
            updatePlayer();
            updateEnemies();
            checkPelletCollection();
            checkCollision();
            checkWinCondition();
        }
        // PAUSED, START_SCREEN, LOST, WON: do nothing
    }

    // Start a new run from the start screen.
    private void startGame() {
        gameState = GameState.READY;
        readyTimer = 0;

        // Reset player
        player.setPos(mapData.getPlayerStart());
        player.setScore(0);
        player.setCurrentDirection(Direction.NONE);
        player.setRequestedDirection(Direction.NONE);
        player.setVisualRow(mapData.getPlayerStart().getRow());
        player.setVisualCol(mapData.getPlayerStart().getCol());
        player.setMoving(false);

        // Reset enemies
        Position[] startPositions = {
            mapData.getPinkyStart(),
            mapData.getInkyStart(),
            mapData.getBlinkyStart()
        };

        for (int i = 0; i < enemies.length; i++) {
            Position startPos = startPositions[i];
            enemies[i].setPos(startPos);
            enemies[i].setDirection(Direction.NONE);
            enemies[i].setVisualRow(startPos.getRow());
            enemies[i].setVisualCol(startPos.getCol());
        }

        // Reset map and count pellets
        mapData.resetMap();
        countPellets();
    }

    // Reset the whole game back to start screen.
    private void resetGame() {
        // Reset player
        player.setPos(mapData.getPlayerStart());
        player.setScore(0);
        player.setCurrentDirection(Direction.NONE);
        player.setRequestedDirection(Direction.NONE);
        player.setVisualRow(mapData.getPlayerStart().getRow());
        player.setVisualCol(mapData.getPlayerStart().getCol());
        player.setMoving(false);

        // Reset enemies
        Position[] startPositions = {
            mapData.getPinkyStart(),
            mapData.getInkyStart(),
            mapData.getBlinkyStart()
        };

        for (int i = 0; i < enemies.length; i++) {
            Position startPos = startPositions[i];
            enemies[i].setPos(startPos);
            enemies[i].setDirection(Direction.NONE);
            enemies[i].setVisualRow(startPos.getRow());
            enemies[i].setVisualCol(startPos.getCol());
        }

        // Reset map and count pellets
        mapData.resetMap();
        countPellets();

        gameState = GameState.START_SCREEN;
    }

    // Count all pellets in the current map state.
    private void countPellets() {
        int count = 0;
        for (int r = 0; r < mapData.getRows(); r++) {
            for (int c = 0; c < mapData.getCols(); c++) {
                if (mapData.hasPellet(r, c)) {
                    count++;
                }
            }
        }
        pelletCount = count;
    }

    // Update player movement based on requested direction and grid alignment.
    private void updatePlayer() {
        double targetRow = player.getPos().getRow();
        double targetCol = player.getPos().getCol();

        // Slide visual coordinates toward logical position
        player.setVisualRow(approach(player.getVisualRow(), targetRow, Player.PLAYER_SPEED));
        player.setVisualCol(approach(player.getVisualCol(), targetCol, Player.PLAYER_SPEED));

        // Only make logical move when grid-aligned
        boolean isAligned = Math.abs(player.getVisualRow() - targetRow) < 0.01
                         && Math.abs(player.getVisualCol() - targetCol) < 0.01;

        if (isAligned) {
            Direction requested = player.getRequestedDirection();
            Direction current = player.getCurrentDirection();
            boolean moved = false;

            // Try requested direction first
            if (requested != Direction.NONE) {
                int newRow = player.getPos().getRow() + requested.getDRow();
                int newCol = player.getPos().getCol() + requested.getDCol();
                if (mapData.isValidMove(newRow, newCol)) {
                    player.setCurrentDirection(requested);
                    player.setPos(new Position(newRow, newCol));
                    player.setMoving(true);
                    moved = true;
                }
            }

            // If requested failed, try current direction
            if (!moved && current != Direction.NONE) {
                int newRow = player.getPos().getRow() + current.getDRow();
                int newCol = player.getPos().getCol() + current.getDCol();
                if (mapData.isValidMove(newRow, newCol)) {
                    player.setPos(new Position(newRow, newCol));
                    player.setMoving(true);
                    moved = true;
                }
            }

            // If neither worked, stop
            if (!moved) {
                player.setMoving(false);
            }
        }
    }

    // Update all enemy positions for this frame.
    private void updateEnemies() {
        for (Enemy enemy : enemies) {
            enemy.move(player, mapData);
        }
    }

    // Consume pellet on the current tile and update score.
    private void checkPelletCollection() {
        double vRow = player.getVisualRow();
        double vCol = player.getVisualCol();
        int row = (int) Math.round(vRow);
        int col = (int) Math.round(vCol);
        boolean isAligned = Math.abs(vRow - row) < 0.01
                && Math.abs(vCol - col) < 0.01;
        if (isAligned && mapData.hasPellet(row, col)) {
            mapData.removePellet(row, col);
            player.addScore(10);
            pelletCount--;
        }
    }

    // Check for collision between player and any enemy.
    private void checkCollision() {
        for (Enemy enemy : enemies) {
            double dr = player.getVisualRow() - enemy.getVisualRow();
            double dc = player.getVisualCol() - enemy.getVisualCol();
            double dist = Math.sqrt(dr * dr + dc * dc);
            if (dist < COLLISION_THRESHOLD) {
                gameState = GameState.LOST;
                return;
            }
        }
    }

    // End the game if all pellets are collected.
    private void checkWinCondition() {
        if (pelletCount <= 0) {
            gameState = GameState.WON;
        }
    }


    // approach is a helper method that I built which moves a value toward a target by at most speed
    private double approach(double current, double target, double speed) {
        if (Math.abs(current - target) <= speed) {
            return target;
        } else if (current < target) {
            return current + speed;
        } else {
            return current - speed;
        }
    }
}
