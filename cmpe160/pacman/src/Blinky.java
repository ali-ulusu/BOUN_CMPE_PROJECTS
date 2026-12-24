// Name: Ali ULUSU
// ID: 2024400312

public class Blinky extends Enemy {

    // Create Blinky with a start position and pathfinder.
    public Blinky(Position pos, BFSPathFinder finder) {
        super(pos, finder);
    }

    // Target the map corner closest to the player.
    @Override
    public Position selectTarget(Player player, MapData mapData) {
        Position[] corners = mapData.getCorners();
        Position playerPos = player.getPos();
        Position closest = null;
        int minDist = Integer.MAX_VALUE;

        for (Position corner : corners) {
            int dist = Math.abs(corner.getRow() - playerPos.getRow())
                     + Math.abs(corner.getCol() - playerPos.getCol());
            if (dist < minDist) {
                minDist = dist;
                closest = corner;
            }
        }

        return closest;
    }
}
