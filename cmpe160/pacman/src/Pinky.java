// Name: Ali ULUSU
// ID: 2024400312

public class Pinky extends Enemy {

    // Create Pinky with a start position and pathfinder.
    public Pinky(Position pos, BFSPathFinder finder) {
        super(pos, finder);
    }

    // Always target the player's current position.
    @Override
    public Position selectTarget(Player player, MapData mapData) {
        return player.getPos();
    }
}
