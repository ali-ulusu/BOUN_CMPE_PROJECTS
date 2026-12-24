//Ali ULUSU
//2024400312

import java.util.ArrayList;
//implemented the Level class to store the information of each level, such as the id, enemies, clue and coins; as stated in the UML diagram
public class Level {
    private int id;
    private ArrayList<Enemy> enemies;
    private String clue;
    private int[][] coins;
    private int[][] customLevelElements;

    // Overloads allow levels with progressively richer content.
    public Level(int id, String clue) {
        this(id, new ArrayList<>(), clue, new int[0][0], new int[0][0]);
    }
    public Level(int id, ArrayList<Enemy> enemies, String clue) {
        this(id, enemies, clue, new int[0][0] , new int[0][0]);
    }

    public Level(int id, ArrayList<Enemy> enemies, String clue, int[][] coins){
        this(id, enemies, clue, coins, new int[0][0]);
    }

    public Level(int id, ArrayList<Enemy> enemies, String clue, int[][] coins, int[][] customLevelElements) {
        this.id = id;
        this.enemies = enemies;
        this.clue = clue;
        this.coins = coins;
        this.customLevelElements = customLevelElements;
    }

    public int getId() {
        return id;
    }

    public ArrayList<Enemy> getEnemies() {
        return enemies;
    }

    public String getClue() {
        return clue;
    }

    public int[][] getCoins() {
        return coins;
    }

    public int[][] getCustomLevelElements() {
        return customLevelElements;
    }
}
