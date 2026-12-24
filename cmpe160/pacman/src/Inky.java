// Name: Ali ULUSU
// ID: 2024400312

public class Inky extends Enemy {

    // Probability of directly chasing the player.
    private static final double CHASE_PROBABILITY = 0.60;

    // Create Inky with a start position and pathfinder.
    public Inky(Position pos, BFSPathFinder finder) {
        super(pos, finder);
    }

    // Randomly chase the player or pick a valid neighbor tile.
    @Override
    public Position selectTarget(Player player, MapData mapData) {
        double rand = Math.random();

        if (rand < CHASE_PROBABILITY) {
            return player.getPos();
        } else {
            int[] dRows = {-1, 1, 0, 0};
            int[] dCols = {0, 0, -1, 1};
            java.util.ArrayList<Position> validNeighbors = new java.util.ArrayList<>();

            // Check all four directions for valid tiles
            for (int i = 0; i < 4; i++) {
                int nr = pos.getRow() + dRows[i];
                int nc = pos.getCol() + dCols[i];
                if (mapData.isValidMove(nr, nc)) {
                    validNeighbors.add(new Position(nr, nc));
                }
            }

            if (validNeighbors.isEmpty()) {
                return player.getPos();
            }

            return validNeighbors.get((int)(Math.random() * validNeighbors.size()));
        }
    }
}
