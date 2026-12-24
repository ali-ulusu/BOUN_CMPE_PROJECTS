// Name: Ali ULUSU
// ID: 2024400312

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {

    // Program entry point: load map, create objects, and run the game loop.
    public static void main(String[] args) {
        try {
            MapData mapData = loadMapData("data/map.txt");

            BFSPathFinder finder = new BFSPathFinder();

            Player player = new Player(mapData.getPlayerStart());

            Enemy[] enemies = new Enemy[]{
                new Pinky(mapData.getPinkyStart(), finder),
                new Inky(mapData.getInkyStart(), finder),
                new Blinky(mapData.getBlinkyStart(), finder)
            };

            Game game = new Game(player, enemies, mapData);
            GameRenderer renderer = new GameRenderer(mapData, game);
            renderer.setupDraw();

            // Game loop — approximately 60 FPS
            while (true) {
                game.handleInput();
                game.update();
                renderer.tickAnimation();
                renderer.drawGame();
                StdDraw.pause(16);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Map file could not be loaded.");
            e.printStackTrace();
        }
    }

    // Load map data and entity spawn points from a text file.
    private static MapData loadMapData(String filePath) throws FileNotFoundException {
        Scanner scanner = new Scanner(new File(filePath));

        int rows = scanner.nextInt();
        int cols = scanner.nextInt();
        scanner.nextLine();

        String[] playerLine = scanner.nextLine().split(" ");
        Position playerStart = new Position(
                Integer.parseInt(playerLine[1]),
                Integer.parseInt(playerLine[2])
        );

        String[] directEnemyLine = scanner.nextLine().split(" ");
        Position directEnemyStart = new Position(
                Integer.parseInt(directEnemyLine[1]),
                Integer.parseInt(directEnemyLine[2])
        );

        String[] randomChaseEnemyLine = scanner.nextLine().split(" ");
        Position randomChaseEnemyStart = new Position(
                Integer.parseInt(randomChaseEnemyLine[1]),
                Integer.parseInt(randomChaseEnemyLine[2])
        );

        String[] closestCornerEnemyLine = scanner.nextLine().split(" ");
        Position closestCornerEnemyStart = new Position(
                Integer.parseInt(closestCornerEnemyLine[1]),
                Integer.parseInt(closestCornerEnemyLine[2])
        );

        String[] cornerHeader = scanner.nextLine().split(" ");
        int cornerCount = Integer.parseInt(cornerHeader[1]);

        Position[] corners = new Position[cornerCount];
        for (int i = 0; i < cornerCount; i++) {
            int r = scanner.nextInt();
            int c = scanner.nextInt();
            scanner.nextLine();
            corners[i] = new Position(r, c);
        }

        char[][] map = new char[rows][cols];
        for (int i = 0; i < rows; i++) {
            String line = scanner.nextLine();
            for (int j = 0; j < cols; j++) {
                map[i][j] = line.charAt(j);
            }
        }

        scanner.close();

        return new MapData(
                map,
                playerStart,
                directEnemyStart,
                randomChaseEnemyStart,
                closestCornerEnemyStart,
                corners
        );
    }
}
