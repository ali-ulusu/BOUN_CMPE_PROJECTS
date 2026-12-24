// Name: Ali ULUSU
// ID: 2024400312

public class Player {
    // Logical grid position of the player.
    private Position pos;
    // Current score value.
    private int score;

    // Active movement direction in the grid.
    private Game.Direction currentDirection;
    // Requested direction from input.
    private Game.Direction requestedDirection;

    // Visual row used for smooth animation.
    private double visualRow;
    // Visual column used for smooth animation.
    private double visualCol;

    // Whether the player is currently moving.
    private boolean moving;

    // Movement speed in tiles per frame.
    public static final double PLAYER_SPEED = 0.10;

    // construct player with position and default state.
    public Player(Position pos) {
        this.currentDirection = Game.Direction.NONE;
        this.requestedDirection = Game.Direction.NONE;
        this.pos = pos;
        this.score = 0;
        this.visualRow = pos.getRow();
        this.visualCol = pos.getCol();
        this.moving = false;
    }

    // Report whether the player is moving.
    public boolean isMoving() {
        return moving;
    }

    // Update moving flag for animation.
    public void setMoving(boolean moving) {
        this.moving = moving;
    }

    // Get logical grid position.
    public Position getPos() {
        return pos;
    }

    // Set logical grid position.
    public void setPos(Position pos) {
        this.pos = pos;
    }

    // Get active movement direction.
    public Game.Direction getCurrentDirection() {
        return currentDirection;
    }

    // Set active movement direction.
    public void setCurrentDirection(Game.Direction dir) {
        this.currentDirection = dir;
    }

    // Get last requested input direction.
    public Game.Direction getRequestedDirection() {
        return requestedDirection;
    }

    // Store requested input direction.
    public void setRequestedDirection(Game.Direction dir) {
        this.requestedDirection = dir;
    }

    // Get animated row value.
    public double getVisualRow() {
        return visualRow;
    }

    // Set animated row value.
    public void setVisualRow(double r) {
        this.visualRow = r;
    }

    // Get animated column value.
    public double getVisualCol() {
        return visualCol;
    }

    // Set animated column value.
    public void setVisualCol(double c) {
        this.visualCol = c;
    }

    // Get current score.
    public int getScore() {
        return score;
    }

    // Set score to a specific value.
    public void setScore(int score) {
        this.score = score;
    }

    //  addScore method adds points to the current score.
    public void addScore(int points) {
        this.score += points;
    }
}
