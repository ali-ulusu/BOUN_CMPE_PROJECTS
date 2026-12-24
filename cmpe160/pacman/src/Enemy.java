// Name: Ali ULUSU
// ID: 2024400312

public abstract class Enemy {
    // Logical grid position of the enemy.
    protected Position pos;
    // Current movement direction for animation selection.
    protected Game.Direction direction;
    // Pathfinding helper used to compute shortest paths.
    protected BFSPathFinder finder;

    // Visual row used for smooth animation.
    protected double visualRow;
    // Visual column used for smooth animation.
    protected double visualCol;

    // Movement speed in tiles per frame.
    protected static final double ENEMY_SPEED = 0.067;
    //  EPSILON is the alignment threshold for grid snapping.
    private static final double EPSILON = 0.01;

    // Initialize enemy with position only
    public Enemy(Position pos) {
        this.pos = pos;
        this.direction = Game.Direction.NONE;
        this.visualRow = pos.getRow();
        this.visualCol = pos.getCol();
    }

    // Construct enemy with position and pathfinder
    public Enemy(Position pos, BFSPathFinder finder) {
        this.pos = pos;
        this.finder = finder;
        this.direction = Game.Direction.NONE;
        this.visualRow = pos.getRow();
        this.visualCol = pos.getCol();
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

    // Get logical grid position.
    public Position getPos() {
        return pos;
    }

    // Set logical grid position.
    public void setPos(Position pos) {
        this.pos = pos;
    }

    // Get current direction for rendering.
    public Game.Direction getDirection() {
        return direction;
    }

    // Set current direction for rendering.
    public void setDirection(Game.Direction dir) {
        this.direction = dir;
    }

    // Advance enemy logic and visual position by one frame.
    public void move(Player player, MapData mapData) {
        // Only take a logical step when grid-aligned
        boolean isAligned = Math.abs(visualRow - pos.getRow()) < EPSILON
                         && Math.abs(visualCol - pos.getCol()) < EPSILON;

        if (isAligned) {
            Position target = selectTarget(player, mapData);
            if (target != null) {
                java.util.ArrayList<Position> path = finder.getFullShortestPath(pos, target, mapData);
                if (path != null && path.size() >= 2) {
                    Position nextStep = path.get(1);
                    direction = getDirectionFromPositions(pos, nextStep);
                    pos = nextStep;
                }
            }
        }

        // Always slide visual coordinates toward logical position
        visualRow = approach(visualRow, pos.getRow(), ENEMY_SPEED);
        visualCol = approach(visualCol, pos.getCol(), ENEMY_SPEED);
    }

    // Convert two adjacent positions into a movement direction.
    protected Game.Direction getDirectionFromPositions(Position from, Position to) {
        int dr = to.getRow() - from.getRow();
        int dc = to.getCol() - from.getCol();

        if (dr == -1 && dc == 0) return Game.Direction.UP;
        if (dr == 1  && dc == 0) return Game.Direction.DOWN;
        if (dr == 0  && dc == -1) return Game.Direction.LEFT;
        if (dr == 0  && dc == 1) return Game.Direction.RIGHT;
        return Game.Direction.NONE;
    }

    // Move a value toward a target by at most speed.
    private double approach(double current, double target, double speed) {
        if (Math.abs(current - target) <= speed) {
            return target;
        } else if (current < target) {
            return current + speed;
        } else {
            return current - speed;
        }
    }

    // Choose the next target tile based on enemy strategy.
    public abstract Position selectTarget(Player player, MapData mapData);
}
