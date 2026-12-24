//Ali ULUSU
//2024400312

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Game {
    // Core game state shared by all levels.
    private ArrayList<Level> levels;
    private Map map;
    private int width;
    private int height;

    // Frame pacing and camera viewport size.
    private int pauseDuration = 25;
    final int cameraModeW = 400;
    final int cameraModeH = 400;

    public Game(ArrayList<Level> levels, Map map, int width, int height) {
        this.levels = levels;
        this.map = map;
        this.width = width;
        this.height = height;
    }

    public void run(){
        //In this method, I should
        //1. Show the start screen and wait for the player to start the game
        //2. In each level, I should
        // 2.1 move player and check for gravity and ground collision, then update the player's position accordingly
        // 2.2 apply teleportation
        // 2.3 check enemy movement,  collision and death animation, respawning
        // 2.4 check coin collection and, update the map
        // 2.5 check camera mode and update map accordingly
        // 2.6 check level completion and show the level banner, then wait for the player to continue
        // 2.8 check restart button
        //3. While doing all these, I should also show the clue, elapsed time and death count on the screen
        //4. After all levels are completed, show the end screen and wait for the player

        //Create a nested architecture for the game loop
        // I will at first just call startScreen and create an outside loop to check exit and restart situations
        // I will then create a loop for level progression, create state variables for each level
        // Inside the level loop, I will create another loop for the game loop of each level, and inside that loop, I will implement the mechanics of the game I described above
        Color skyColor = new Color(146, 144, 255);
        Color marioDarkBlue = new Color(32, 56, 136);
        Color marioRed = new Color(228, 0, 18);
        Color marioGold = new Color(255, 183, 0);
        Mario mario = new Mario(60, 740);
        startScreen(mario);
        boolean appExit = false;
        while(!appExit){
            mario.resetDeathCount();
            boolean restartRequested = false;
            long startingTime = System.currentTimeMillis();
            for (Level level : levels){
                int coinCollected = 0;

                mario.respawn();
                for(int[] coin : level.getCoins()){ // I set the x value of the coins to negative to indicate that they are not collected, and when they are collected, I multiply it by -1 to make it positive again, so I can use the same array to check for collision and update the map
                    if(coin[0] < 0){
                        coin[0] *= -1;
                    }
                }

                for(int i = 0; i < level.getEnemies().size(); i++){
                    if(level.getEnemies().get(i).getX() < 0){
                        level.getEnemies().get(i).setX(-1*level.getEnemies().get(i).getX());
                    }
                }

                map.setCoins(level.getCoins());
                map.setCustomLevelElements(level.getCustomLevelElements());

                boolean levelComplete = false;
                int frame = 0;
                boolean cameraMode = false;
                boolean cWasPressed = false;
                long lastCameraToggleTime = 0;
                boolean starCollected = false;
                if(level.getCustomLevelElements().length > 0){
                    level.getCustomLevelElements()[0][0] = 1;
                    level.getCustomLevelElements()[1][0] = 0;
                }
                while(!levelComplete){
                    if(StdDraw.isKeyPressed(KeyEvent.VK_R)){
                        restartRequested = true;
                        break;
                    }

                    long currentTime = System.currentTimeMillis();
                    boolean cPressed = StdDraw.isKeyPressed(KeyEvent.VK_C);
                    if(cPressed && !cWasPressed && currentTime - lastCameraToggleTime > 200){
                        cameraMode = !cameraMode;
                        lastCameraToggleTime = currentTime;
                    }
                    cWasPressed = cPressed;

                    if(!mario.getIsDead()){
                        // Resolve nearby collisions first, then apply movement decisions.
                        int[] collisionData = map.handleObstacleBoundaries(mario);
                        boolean onGround = collisionData[0] == 1;
                        boolean hitCeiling = collisionData[1] == 1;
                        boolean hitLeftWall = collisionData[2] == 1;
                        boolean hitRightWall = collisionData[3] == 1;

                        boolean starSpawnedThisFrame = false;


                        if(map.hitBonusBlockFromBottom(mario)){
                            level.getCustomLevelElements()[0][0] = 0; // change the state of the bonus block to empty
                            level.getCustomLevelElements()[1][0] = 1; // change the state of the star to visible
                            starSpawnedThisFrame = true;
                        }

                        if(!starSpawnedThisFrame && map.collectStar(mario)){
                            starCollected = true;
                            level.getCustomLevelElements()[1][0] = 0; // change the state of the star to collected
                        }

                        double marioSpeedX = mario.handleInput(frame, onGround);
                        if(hitLeftWall){
                            mario.speedX = 0.0;
                        }
                        else if(hitRightWall){
                            mario.speedX = 0.0;
                        }
                        else{
                            mario.x += (int) marioSpeedX;
                        }

                        if(!onGround){
                            applyGravity(mario);
                            if(hitCeiling){
                                mario.speedY = 0.0;
                            }
                        }
                        else if(mario.speedY < 0.0){
                            mario.speedY = 0.0;
                        }
                        mario.y += (int) mario.speedY;


                        map.checkWorldBoundaries(mario, width, height);



                        coinCollected += map.collectCoin(mario);
                        map.handleTeleport(mario, StdDraw.isKeyPressed(KeyEvent.VK_S));
                        // Star power removes enemies on contact; otherwise Mario dies.
                        for(Enemy enemy : level.getEnemies()){
                            enemy.move();
                            if(mario.checkEnemyCollision(enemy)){
                                if(starCollected){
                                    enemy.setX(-1*enemy.getX());
                                }
                                else{
                                    mario.die();
                                }
                            }
                        }

                        if(map.isAtExit(mario) && coinCollected == level.getCoins().length){
                            String elapsedTime = getTime(startingTime);
                            long waitedTime = levelBanner(level.getId(), level, level.getEnemies(), mario, elapsedTime);
                            startingTime += waitedTime;
                            levelComplete = true;
                        }
                    }
                    else{
                        applyGravity(mario);
                        mario.y += (int) mario.speedY;
                        if(mario.y < -20){
                            mario.respawn();
                        }
                    }

                    if(cameraMode){
                        double halfCameraW = cameraModeW / 2.0;
                        double halfCameraH = cameraModeH / 2.0;
                        double cameraCenterX = Math.max(halfCameraW, Math.min(mario.x, width - halfCameraW));
                        double cameraCenterY = Math.max(halfCameraH, Math.min(mario.y, height - halfCameraH));
                        StdDraw.setXscale(cameraCenterX - halfCameraW, cameraCenterX + halfCameraW);
                        StdDraw.setYscale(cameraCenterY - halfCameraH, cameraCenterY + halfCameraH);
                    }
                    else{
                        StdDraw.setXscale(0, width);
                        StdDraw.setYscale(0, height);
                    }



                    StdDraw.clear(skyColor);
                    for(int i = 0; i < map.getObstacles().length; i++){
                        int obstacleX = map.getObstacles()[i][0];
                        int obstacleY = map.getObstacles()[i][1];
                        int obstacleHalfWidth = map.getObstacles()[i][2];
                        int obstacleHalfHeight = map.getObstacles()[i][3];
                        StdDraw.picture(obstacleX, obstacleY, "assets/block.png", obstacleHalfWidth*2, obstacleHalfHeight*2);
                    }
                    for(int i = 0; i < level.getCoins().length; i++){
                        int coinX = level.getCoins()[i][0];
                        int coinY = level.getCoins()[i][1];
                        int coinHalfWidth = level.getCoins()[i][2];
                        int coinHalfHeight = level.getCoins()[i][3];
                        StdDraw.picture(coinX, coinY, "assets/coin.png", coinHalfWidth*2, coinHalfHeight*2);
                    }

                    for(int i = 0; i < level.getCustomLevelElements().length; i++){
                        if(i == 0){
                            int bonusBlockState = level.getCustomLevelElements()[i][0];
                            int bonusBlockX = level.getCustomLevelElements()[i][1];
                            int bonusBlockY = level.getCustomLevelElements()[i][2];
                            int bonusBlockHalfWidth = level.getCustomLevelElements()[i][3];
                            int bonusBlockHalfHeight = level.getCustomLevelElements()[i][4];
                            if(bonusBlockState == 1){
                                StdDraw.picture(bonusBlockX, bonusBlockY, "assets/bonusBlock.png", bonusBlockHalfWidth*2, bonusBlockHalfHeight*2);
                            }
                            else{
                                StdDraw.picture(bonusBlockX, bonusBlockY, "assets/block.png", bonusBlockHalfWidth*2, bonusBlockHalfHeight*2);
                            }
                        }
                        else{
                            int starState = level.getCustomLevelElements()[i][0];
                            int starX = level.getCustomLevelElements()[i][1];
                            int starY = level.getCustomLevelElements()[i][2];
                            int starHalfWidth = level.getCustomLevelElements()[i][3];
                            int starHalfHeight = level.getCustomLevelElements()[i][4];
                            if(starState == 1){
                                StdDraw.picture(starX, starY, "assets/star.png", starHalfWidth*2, starHalfHeight*2);
                            }
                        }
                    }

                    mario.draw();
                    for(int i = 0; i < map.getPipes().length; i++){
                        int pipeX = map.getPipes()[i][0];
                        int pipeY = map.getPipes()[i][1];
                        int pipeHalfWidth = map.getPipes()[i][2];
                        int pipeHalfHeight = map.getPipes()[i][3];
                        StdDraw.setPenColor(marioGold);
                        StdDraw.filledRectangle(pipeX, pipeY, pipeHalfWidth, pipeHalfHeight);
                    }
                    for(int i = 0; i < map.getPortals().length; i++){
                        int portalX = map.getPortals()[i][0];
                        int portalY = map.getPortals()[i][1];
                        int portalHalfWidth = map.getPortals()[i][2];
                        int portalHalfHeight = map.getPortals()[i][3];
                        StdDraw.setPenColor(marioRed);
                        StdDraw.filledRectangle(portalX, portalY, portalHalfWidth, portalHalfHeight);
                    }

                    for(Enemy enemy : level.getEnemies()){
                        enemy.draw();
                    }



                    StdDraw.setXscale(0, width);
                    StdDraw.setYscale(0, height); // I set the scale back to normal for the HUD, so it will be always in the same place and size, and not affected by the camera mode
                    drawHUD(level, level.getId(), getTime(startingTime), mario);
                    StdDraw.show();
                    StdDraw.pause(pauseDuration);
                    frame += 1;
                }
                if(restartRequested){
                    break;
                }
            }
            if(!restartRequested){
                int choice = endScreen(getTime(startingTime), mario.getDeathCount());
                if (choice == 1){
                    appExit = true;
                }
                else{
                    mario.respawn();
                }
            }
        }
        System.exit(0);
    }





    private void applyGravity(Mario mario){
        mario.speedY += mario.gravity;
    }

    private void startScreen(Mario mario){
        Color skyColor = new Color(146, 144, 255);
        Color mainMenuColor0 = new Color(153, 78, 0);
        Color mainMenuColor1 = new Color(100, 50, 0);
        Color mainMenuColor2 = new Color(255, 204, 197);
        boolean startGame = false;
        long lastFpsChangeTime = 0;
        final int KEY_PRESS_DELAY = 200; // delay in milliseconds between key presses for changing
        int frame = 0;

        int obstacleSize = map.getObstacles()[0][2]*2;
        double groundY = 3*obstacleSize;
        mario.y = (int) groundY + mario.getSize() / 2;

        while(!startGame){
            int fps = 1000 / pauseDuration;

            StdDraw.clear(skyColor);
            for(int i = obstacleSize/2 ; i <= groundY; i+= obstacleSize){
                for(int j = obstacleSize/2; j <= width; j += obstacleSize){
                    StdDraw.picture(j, i , "assets/block.png", obstacleSize, obstacleSize);
                }
            }

            StdDraw.setPenColor(mainMenuColor1);
            StdDraw.filledRectangle(width / 2.0, height * 0.7, 300, 100);
            StdDraw.setPenColor(mainMenuColor0);
            StdDraw.filledRectangle(width / 2.0, height * 0.7, 290, 90);
            StdDraw.setPenColor(mainMenuColor2);
            StdDraw.setFont(new Font("Arial", Font.BOLD, 50));
            StdDraw.text(width / 2.0, height * 0.75, "SUPER");
            StdDraw.setFont(new Font("Arial", Font.BOLD, 60));
            StdDraw.text(width / 2.0, height * 0.65, "MARIO BROS.");
            StdDraw.setPenColor(StdDraw.WHITE);
            StdDraw.setFont(new Font("Arial", Font.PLAIN, 20));
            StdDraw.text(width / 2.0, height * 0.5, "Press [SPACE] to start");
            StdDraw.text(width / 2.0, height * 0.5 - 30, "Move: [A] [D] [W]");
            StdDraw.text(width / 2.0, height * 0.5 - 60, "FPS: ~" + fps + "  Adjust: [←] [→]");

            if(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
                startGame = true;
                break;
            }

            long currentTime = System.currentTimeMillis(); // used current time and compared it with last change times to implement a delay between key presses for arranging fps
            if(currentTime - lastFpsChangeTime > KEY_PRESS_DELAY){
                if(StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)){
                    pauseDuration = Math.max(5, pauseDuration - 5); //used max and min functions to set limits for pause duration and consequently, fps
                    lastFpsChangeTime = currentTime;
                }
                else if(StdDraw.isKeyPressed(KeyEvent.VK_LEFT)){
                    pauseDuration = Math.min(150, pauseDuration + 5);
                    lastFpsChangeTime = currentTime;
                }
            }

            boolean onGround = mario.y <= groundY + mario.getSize() / 2.0;
            double marioSpeedX = mario.handleInput(frame, onGround);


            if(!onGround){
                applyGravity(mario);
            }
            mario.y += (int) mario.speedY;

            if(mario.x + marioSpeedX < mario.getSize() / 2.0){
                mario.x = (int) mario.getSize() / 2;
            }
            else if(mario.x + marioSpeedX > width - mario.getSize() /2.0 ){
                mario.x = width - (int) mario.getSize() / 2;
            }
            else{
                mario.x += (int) marioSpeedX;
            }

            if(mario.y  + mario.speedY < groundY){
                mario.y = (int) groundY + mario.getSize() / 2;
                mario.speedY = 0.0;
            }

            mario.draw();
            StdDraw.show();
            StdDraw.pause(pauseDuration);
            frame += 1;
        }
        while(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
            StdDraw.pause(10);
        }
        mario.respawn();
    }

    private long levelBanner(int id, Level currentLevel, ArrayList<Enemy> currentEnemies, Mario mario, String elapsedTime){
        Color skyColor = new Color(146, 144, 255);
        Color marioDarkBlue = new Color(32, 56, 136);
        Color marioRed = new Color(228, 0, 18);
        Color marioGold = new Color(255, 183, 0);
        boolean spacePressed = false;
        long bannerStartTime = System.currentTimeMillis();
        while(!spacePressed){
            if(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
                spacePressed = true;
                break;
            }

            StdDraw.clear(skyColor);
            for(int i = 0; i < map.getObstacles().length; i++){
                int obstacleX = map.getObstacles()[i][0];
                int obstacleY = map.getObstacles()[i][1];
                int obstacleHalfWidth = map.getObstacles()[i][2];
                int obstacleHalfHeight = map.getObstacles()[i][3];
                StdDraw.picture(obstacleX, obstacleY, "assets/block.png", obstacleHalfWidth*2, obstacleHalfHeight*2);
            }
            for(int i = 0; i < map.getPipes().length; i++){
                int pipeX = map.getPipes()[i][0];
                int pipeY = map.getPipes()[i][1];
                int pipeHalfWidth = map.getPipes()[i][2];
                int pipeHalfHeight = map.getPipes()[i][3];
                StdDraw.setPenColor(marioGold);
                StdDraw.filledRectangle(pipeX, pipeY, pipeHalfWidth, pipeHalfHeight);
            }
            for(int i = 0; i < map.getPortals().length; i++){
                int portalX = map.getPortals()[i][0];
                int portalY = map.getPortals()[i][1];
                int portalHalfWidth = map.getPortals()[i][2];
                int portalHalfHeight = map.getPortals()[i][3];
                StdDraw.setPenColor(marioRed);
                StdDraw.filledRectangle(portalX, portalY, portalHalfWidth, portalHalfHeight);
            }

            mario.draw();
            for(Enemy enemy : currentEnemies){
                enemy.draw();
            }

            drawHUD(currentLevel, id, elapsedTime, mario);

            StdDraw.setPenColor(marioDarkBlue);
            StdDraw.filledRectangle(width / 2.0, height / 2.0, width/2.0,height * 0.1);
            StdDraw.setPenColor(marioGold);
            StdDraw.setFont(new Font("Arial", Font.BOLD, width/20));
            StdDraw.text(width / 2.0, height * 0.55, "Level " + id + " Complete!");
            StdDraw.setPenColor(StdDraw.WHITE);
            StdDraw.setFont(new Font("Arial", Font.PLAIN, width/40));
            StdDraw.text(width / 2.0, height * 0.45, "Press [Space] to Continue");
            
            StdDraw.show();
            StdDraw.pause(pauseDuration);
        }
        
        while(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
            StdDraw.pause(10);
        }
        
        long bannerEndTime = System.currentTimeMillis();
        long bannerElapsedTime = bannerEndTime - bannerStartTime;
        return bannerElapsedTime;
    }

    private int endScreen(String elapsedTime, int deathCount){
        Color marioDarkBlue = new Color(32, 56, 136);
        Color marioGold = new Color(255, 183, 0);
        Color marioLightBlue = new Color(107, 140, 255);
        boolean selectionMade = false;
        int selection = 0;

        while(!selectionMade){
            StdDraw.clear(marioDarkBlue);
            StdDraw.setPenColor(marioGold);
            StdDraw.setFont(new Font("Arial", Font.BOLD, 50));
            StdDraw.text(width / 2.0, height * 0.85, "YOU WON!");
            StdDraw.setPenColor(StdDraw.WHITE);
            StdDraw.setFont(new Font("Arial", Font.PLAIN, 20));
            StdDraw.text(width / 2.0, height * 0.30, "Time: " + elapsedTime);
            StdDraw.text(width /2.0, height*0.25, "Deaths: " + deathCount);

            if(StdDraw.isKeyPressed(KeyEvent.VK_UP)){
                selection = 1;
            }
            else if(StdDraw.isKeyPressed(KeyEvent.VK_DOWN)){
                selection = 0;
            }

            if(selection == 0){
                StdDraw.setPenColor(marioLightBlue);
                StdDraw.setFont(new Font("Arial", Font.PLAIN, 30));
                StdDraw.text(width / 2.0, height * 0.50, "Exit");
                StdDraw.setPenColor(marioGold);
                StdDraw.setFont(new Font("Arial", Font.BOLD, 30));
                StdDraw.text(width / 2.0, height * 0.50 - 40, "> Restart <");
            }
            else{
                StdDraw.setPenColor(marioGold);
                StdDraw.setFont(new Font("Arial", Font.BOLD, 30));
                StdDraw.text(width / 2.0, height * 0.50, "> Exit <");
                StdDraw.setPenColor(marioLightBlue);
                StdDraw.setFont(new Font("Arial", Font.PLAIN, 30));
                StdDraw.text(width / 2.0, height * 0.50 - 40, "Restart");
            }

            if(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
                selectionMade = true;
            }
            StdDraw.show();
            StdDraw.pause(pauseDuration);
        }
        while(StdDraw.isKeyPressed(KeyEvent.VK_SPACE)){
            StdDraw.pause(10);
        }
        return selection;
    }

    private String getTime(long startingTime){
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - startingTime;
        int minutes = (int) elapsedTime / 60000;
        int seconds = (int) (elapsedTime / 1000) % 60;
        int ms = (int) (elapsedTime % 1000) / 10;
        String timeIndicator = String.format("%02d:%02d:%02d", minutes, seconds, ms);
        return timeIndicator;
    }

    private void drawHUD(Level currentLevel, int id, String elapsedTime, Mario mario){
        Color marioDarkBlue = new Color(32, 56, 136);
        Color marioGold = new Color(255, 183, 0);
        StdDraw.setPenColor(marioDarkBlue);
        StdDraw.filledRectangle(width / 2.0, height * 0.1125, width/2.0,height * 0.1125);
        StdDraw.setPenColor(marioGold);
        StdDraw.setFont(new Font("Arial", Font.BOLD, width/40));
        StdDraw.text(width / 2.0, height * 0.1125, currentLevel.getClue());
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.setFont(new Font("Arial", Font.PLAIN, width/40));
        StdDraw.text(width/10.0, height * 0.15, "Move: [A] [D] [W]");
        StdDraw.text(width/10.0, height * 0.15 - 30, "Restart: [R]");
        StdDraw.text(width/10.0, height * 0.15 - 60, "Camera: [C]");
        StdDraw.text(width * 0.85, height * 0.15, "Level " + id);
        StdDraw.text(width * 0.85, height * 0.15 - 30, elapsedTime);
        StdDraw.text(width * 0.85, height * 0.15 - 60, "Deaths: " + mario.getDeathCount());
    }
}
