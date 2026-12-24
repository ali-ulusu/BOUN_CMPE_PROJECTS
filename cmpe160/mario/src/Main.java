//Ali ULUSU
//2024400312

import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Fixed world size used by rendering, camera, and collision bounds.
        final int width = 800;
        final int height = 800;

        final int cameraModeW = 400;
        final int cameraModeH = 400;

        StdDraw.setCanvasSize(width, height);
        StdDraw.setXscale(0, width);
        StdDraw.setYscale(0, height);
        StdDraw.setTitle("Super Mario Bros.");
        StdDraw.enableDoubleBuffering();

        // Enemy(x, y, size, speed, movementMinX, movementMaxX)
        Enemy enemy0 = new Enemy(340, 580, 40, 0, 260, 420);
        Enemy enemy1 = new Enemy(440, 300, 40, 1, 380, 500);

        String clue0 = "Go to the exit pipe!";
        String clue1 = "Do not mess with mushrooms!";
        String clue2 = "Do not forget to collect all the coins!";
        String clue3 = "Hit the bonus obstacle to upgrade your power!";

        Color skyColor = new Color(146, 144, 255);
        Color mainMenuColor0 = new Color(153, 78, 0);
        Color mainMenuColor1 = new Color(100, 50, 0);
        Color mainMenuColor2 = new Color(255, 204, 197);
        Color marioDarkBlue = new Color(32, 56, 136);
        Color marioRed = new Color(228, 0, 18);
        Color marioGold = new Color(255, 183, 0);
        Color marioLightBlue = new Color(107, 140, 255);


        int[][] obstacles = readFromFile("data/obstacles.txt");
        int[][] coins = readFromFile("data/coins.txt");
        int[][] pipes = readFromFile("data/pipes.txt");
        int[][] portals = readFromFile("data/portals.txt");
        // Custom level schema: [state, x, y, halfWidth, halfHeight].
        int[][] customLevelElements = {{1, 300, 340, 20, 20} , {0, 300, 390 , 20, 20}};

        Map map = new Map(obstacles, pipes, portals);

        ArrayList<Level> levels = new ArrayList<>();
        levels.add(new Level(1, clue0));
        ArrayList<Enemy> enemies = new ArrayList<>();
        enemies.add(enemy0);
        enemies.add(enemy1);
        levels.add(new Level(2, enemies, clue1));
        levels.add(new Level(3, enemies, clue2, coins));
        levels.add(new Level(4, enemies, clue3, coins, customLevelElements));

        Game game = new Game(levels, map, width, height);
        game.run();
    }

    static int[][] readFromFile(String txtFile){
        try{
            // First pass counts non-empty lines to allocate an exact-size array.
            Scanner scanner = new Scanner(new File(txtFile));
            int i = 0;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if(!line.isEmpty()){
                    i += 1; // count only data rows to avoid creating default 0,0,0,0 elements
                }
            }
            int[][] mapArray = new int[i][4];
            scanner.close();

            // Second pass parses each row as x,y,halfWidth,halfHeight.
            Scanner scanner2 = new Scanner(new File(txtFile));
            int j = 0;
            while (scanner2.hasNextLine()){
                String line = scanner2.nextLine().trim();
                if(line.isEmpty()){
                    continue;
                }
                String[] lineSplit = line.split(",");
                int xPosition = Integer.parseInt(lineSplit[0].trim());
                int yPosition = Integer.parseInt(lineSplit[1].trim());
                int halfWidth = Integer.parseInt(lineSplit[2].trim());
                int halfHeight = Integer.parseInt(lineSplit[3].trim());
                int[] singleElement = {xPosition, yPosition, halfWidth, halfHeight};
                mapArray[j] = singleElement;
                j += 1;
            }
            scanner2.close();

            return mapArray;
        }
        catch (FileNotFoundException e) {
            System.out.println("Error: file " + txtFile + " not found.");
            return new int[0][0];
        }
        catch (Exception e) {
            System.out.println("Error reading file formatting in " + txtFile);
            return new int[0][0];
        }
    }
}
