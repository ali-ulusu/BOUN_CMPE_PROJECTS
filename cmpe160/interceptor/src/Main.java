// Name: Ali ULUSU
// ID: 2024400312


import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class Main {

    static final int CANVAS_WIDTH = 400;
    static final int CANVAS_HEIGHT = 600;

    public static void main(String[] args){
        final long KEY_PRESS_DELAY = 100; //constant key press delay for changing fps, speed and states
        long lastSpeedChangeTime = 0; // I created these variables to keep track of the last time we changed fps, speed and states so that we can implement a delay between key presses to prevent changing values too fast when the key is held down
        long lastFpsChangeTime = 0;
        long lastEndStateChangeTime = 0;

        int fps = 20; //initial fps value

        double interceptorSpeed = 100.0; //initial interceptor speed
        int interceptorWidth = CANVAS_WIDTH/10; // I calculated interceptor width and height based on canvas sizes so that the game can be scaled up and down easily
        int interceptorHeight = CANVAS_HEIGHT/10;
        double[] interceptorPosition = {CANVAS_WIDTH/2.0, CANVAS_HEIGHT/6.0}; // array to store position of interceptor {x, y}

        int interceptorBulletWidth = interceptorWidth/5; //declared bullet width height, speed, created an array list to store bullet positions
        int interceptorBulletHeight = interceptorHeight/3;
        double interceptorBulletSpeed = 200.0;
        ArrayList<double[]> interceptorBullets = new ArrayList<>();

        int enemyWidth = CANVAS_WIDTH/6; //declared enemy width, height and speed, created an array list to store enemy speeds
        int enemyHeight = CANVAS_HEIGHT/10;
        double enemySpeed = 200.0;
        ArrayList<Double> enemySpeeds = new ArrayList<>();
        int enemyNumber = 8; //declared number of enemies and number of layers so that these values can be arranged easily
        int layerNumber = 2;
        int enemyNumberPerLayer = enemyNumber/layerNumber;

        for(int i = 0; i < layerNumber; i++){
            enemySpeeds.add(enemySpeed);
        }

        ArrayList<ArrayList<double[]>> enemyPositions = new ArrayList<>(); // created an array list storing another array list to store enemy positions in different layers
        double DistanceBetweenEnemies = (double)(CANVAS_WIDTH-enemyWidth*enemyNumberPerLayer)/(enemyNumberPerLayer+1); //calculating the distance between enemies
        double enemyX = enemyWidth/2.0 + DistanceBetweenEnemies; //initial enemy x and y positions
        double enemyY = CANVAS_HEIGHT - enemyHeight/2.0 - 40;

        for(int i = 0; i < layerNumber; i++){ //for loop to add positions of enemies to the array list, if the current layer is done, then create a new arrayList for the next layer and reset x and decrease y to move to the next layer
            ArrayList<double[]> layer = new ArrayList<>();
            for (int j = 0; j < enemyNumberPerLayer; j++){
                double[] enemyPosition = {enemyX, enemyY};
                layer.add(enemyPosition);
                enemyX += enemyWidth + DistanceBetweenEnemies;
            }
            enemyPositions.add(layer);
            enemyX = enemyWidth/2.0 + DistanceBetweenEnemies;
            enemyY -= enemyHeight + 50;
        }

        int enemyBulletWidth = enemyWidth/5; //declared enemy bullet width, height and speed, created an arrayList to store positions of enemy bullets
        int enemyBulletHeight = enemyHeight/3;
        double enemyBulletSpeed = 200.0;
        ArrayList<double[]> enemyBullets = new ArrayList<>();

        int score = 0; //declared score variable, lives variable, heart attributes
        int lives = 3;
        int heartWidth = CANVAS_HEIGHT/21;
        int heartHeight = CANVAS_HEIGHT/21;
        int heartSpeed = 100;
        ArrayList<double[]> heartPositions = new ArrayList<>(); //Array list containing the positions of heart icons
        ArrayList<double[]> lifeBar = new ArrayList<>(); for (int i = 0; i < lives; i++){
            double[] lifePosition = {CANVAS_WIDTH - (i+1)*heartWidth, CANVAS_HEIGHT - heartHeight/2.0 - 20};
            lifeBar.add(lifePosition);
        }// Array list to store the lifebar


        ArrayList<double[]> explosionAnimationValues = new ArrayList<>(); // created an array list to store the positions and starting times of explosions to use for animation
        long lastPauseTime = 0; //declared these variables to keep track of pause and unpause times and total pause duration for animations and pause moments
        long lastUnpauseTime = 0;
        int pauseDelay = 200;
        long totalPauseDuration = 0;

        String stage = "MainMenu"; //Main logic of the game is controlled by stage variables: MainMenu, Gameplay, Pause, Victory, GameOver
        String endState = "Restart"; //Ending logic of the game is controlled by endState variables: Restart and End Game
        Font infoFont = new Font("Arial", Font.PLAIN,  CANVAS_HEIGHT/80); //declared fonts for texts in different parts of the game
        Font startFont = new Font("Arial", Font.BOLD,  CANVAS_HEIGHT/30);
        Font settingsFont = new Font("Arial", Font.PLAIN,  CANVAS_HEIGHT/40);
        Font scoreFont = new Font("Arial", Font.PLAIN, CANVAS_HEIGHT/40);
        Font endScoreFont = new Font ("Arial", Font.PLAIN, CANVAS_HEIGHT/30);
        Font endingFontPlain = new Font("Arial", Font.PLAIN, CANVAS_HEIGHT/30);
        Font endingFontBold = new Font("Arial", Font.BOLD, CANVAS_HEIGHT/30);



        StdDraw.setCanvasSize(CANVAS_WIDTH, CANVAS_HEIGHT); // initialized the main canvas settings for the game
        StdDraw.setXscale(0, CANVAS_WIDTH);
        StdDraw.setYscale(0, CANVAS_HEIGHT);
        StdDraw.setTitle("2042: Interceptor");
        StdDraw.enableDoubleBuffering();
        StdDraw.setPenColor(StdDraw.WHITE);


        while(true) {
            StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT / 2.0, "assets/background.png", CANVAS_WIDTH, CANVAS_HEIGHT); //background is always drawn in the game
            if (stage.equals("MainMenu")) { //MainMenu stage of the game, here we can change fps and interceptor speed settings, see instructions and start the game, I used if statements to check for key presses and change settings and stage accordingly
                StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT / 1.5, "assets/title.png", CANVAS_WIDTH / 2.0, CANVAS_HEIGHT/ 5.0);
                StdDraw.setFont(startFont);
                StdDraw.text(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT / 2.0, "> Start Game <");
                StdDraw.setFont(settingsFont);
                StdDraw.text(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT / 2.0 - CANVAS_HEIGHT/20.0, "FPS: ~" + fps + " Speed: " + interceptorSpeed);
                StdDraw.setFont(infoFont);
                StdDraw.text(CANVAS_WIDTH /2.0, 55, "Move: [←] [↑] [→] [↓]" );
                StdDraw.text(CANVAS_WIDTH/2.0, 40, "Shoot: [SPACE]");
                StdDraw.text(CANVAS_WIDTH/2.0, 25, "Press [ENTER] to start");
                StdDraw.text(CANVAS_WIDTH/2.0, 10, "FPS: A/D Speed: Q/E"); //Main menu settings, instructions and titles using fonts that I declared before

                long currentTime = System.currentTimeMillis(); // used current time and compared it with last change times to implement a delay between key presses for arranging speed and fps variables
                if(currentTime - lastFpsChangeTime > KEY_PRESS_DELAY){
                    if(StdDraw.isKeyPressed(KeyEvent.VK_D)){
                        fps = Math.max(5, fps - 5); //used max and min functions to set limits for fps and speed values
                        lastFpsChangeTime = currentTime;
                    }
                    else if(StdDraw.isKeyPressed(KeyEvent.VK_A)){
                        fps = Math.min(150, fps + 5);
                        lastFpsChangeTime = currentTime;
                    }
                }
                if(currentTime - lastSpeedChangeTime > KEY_PRESS_DELAY){
                    if(StdDraw.isKeyPressed(KeyEvent.VK_E)){
                        interceptorSpeed = Math.max(5, interceptorSpeed-1.0);
                        lastSpeedChangeTime = currentTime;
                    }
                    else if(StdDraw.isKeyPressed(KeyEvent.VK_Q)){
                        interceptorSpeed = Math.min(150, interceptorSpeed+1.0);
                        lastSpeedChangeTime = currentTime;
                    }
                }

                StdDraw.picture(interceptorPosition[0], interceptorPosition[1], "assets/interceptor.png", interceptorWidth, interceptorHeight); //drawing the interceptor
                controlInterceptor(interceptorPosition, interceptorSpeed, fps, CANVAS_WIDTH, CANVAS_HEIGHT, interceptorWidth, interceptorHeight); //used controlInterceptor, InterceptorShoot and drawInterceptorBulletMovement methods to show these elements and change their positions
                interceptorShoot(interceptorPosition, interceptorBullets, interceptorHeight);
                drawInterceptorBulletMovement(interceptorBullets, interceptorBulletWidth, interceptorBulletHeight, interceptorBulletSpeed, CANVAS_HEIGHT, fps);

                if(StdDraw.isKeyPressed(KeyEvent.VK_ENTER)) {
                    interceptorBullets.clear(); // Clear bullets when we start the game to prevent bullets from main menu to be still there when we start the game
                    stage = "Gameplay";
                }
            }

            else if(stage.equals("Gameplay")){ //Gameplay stage of the game, here we can play and see the score and lives, I used if statements to check for key presses and change stage to pause, also used if statements to check for win and lose conditions and change stage accordingly
                StdDraw.setFont(scoreFont);
                StdDraw.text(50, CANVAS_HEIGHT - 30, "Score: " + score);
                for (int i = 0; i < lives; i++){
                    StdDraw.picture(lifeBar.get(i)[0], lifeBar.get(i)[1], "assets/heart.png", heartWidth, heartHeight);  //displaying number of lives left
                }
                StdDraw.picture(interceptorPosition[0], interceptorPosition[1], "assets/interceptor.png", interceptorWidth, interceptorHeight);
                controlInterceptor(interceptorPosition, interceptorSpeed, fps, CANVAS_WIDTH, CANVAS_HEIGHT, interceptorWidth, interceptorHeight);
                interceptorShoot(interceptorPosition, interceptorBullets, interceptorHeight);
                drawEnemyMovement(enemyPositions, enemySpeeds, CANVAS_WIDTH, enemyWidth, enemyHeight, fps); //call drawEnemyMovement and enemyShoot methods for displaying enemies and their shooting
                enemyShoot(enemyPositions, enemyBullets, enemyHeight, fps);

                drawInterceptorBulletMovement(interceptorBullets, interceptorBulletWidth, interceptorBulletHeight, interceptorBulletSpeed, CANVAS_HEIGHT, fps); //call methods for displaying interceptor bullets and enemy bullets and their movements
                drawEnemyBulletMovement(enemyBullets, enemyBulletWidth, enemyBulletHeight, enemyBulletSpeed, CANVAS_HEIGHT, fps);

                double[] explosionByBulletPosition= bulletEnemyCollision(interceptorBullets, enemyPositions, interceptorBulletWidth, interceptorBulletHeight, enemyWidth, enemyHeight);
                double[] explosionByInterceptorPosition = interceptorEnemyCollision(enemyPositions, interceptorPosition, enemyWidth, enemyHeight, interceptorWidth, interceptorHeight); //call methods for checking collisions between bullets and enemies OR interceptor and enemies, then return positions of these collisions for explosion animations
                if(explosionByBulletPosition[0] != -1) { // if there is a collision, increase the total score, add explosion animation values to the array list and call randomHeartDrop method to check if a heart should be dropped and add it to the heart positions array list
                    score += 30;
                    double explosionXPosition = explosionByBulletPosition[0];
                    double explosionYPosition = explosionByBulletPosition[1];
                    randomHeartDrop(heartPositions, explosionXPosition, explosionYPosition);
                    long explosionTime = System.currentTimeMillis() - totalPauseDuration; // we need to subtract totalPauseDuration from current time to get the correct time since explosion, otherwise the explosion animation will be messed up after pausing and unpausing the game
                    explosionAnimationValues.add(new double[]{explosionXPosition, explosionYPosition, explosionTime});
                }
                if(explosionByInterceptorPosition[0] != -1){ //if the player himself collides with an enemy , same logic with bullet collision except this time we also decrease lives
                    score += 30;
                    lives -= 1;
                    double explosionXPosition = explosionByInterceptorPosition[0];
                    double explosionYPosition = explosionByInterceptorPosition[1];
                    randomHeartDrop(heartPositions, explosionXPosition, explosionYPosition);
                    long explosionTime = System.currentTimeMillis() - totalPauseDuration; // we need to subtract totalPauseDuration from current time to get the correct time since explosion, otherwise the explosion animation will be messed up after pausing and unpausing the game
                    explosionAnimationValues.add(new double[]{explosionXPosition, explosionYPosition, explosionTime});
                }

                animateExplosion(explosionAnimationValues, totalPauseDuration); // call methods for explosion animations
                drawHeartMovement(heartPositions, heartWidth, heartHeight, heartSpeed, fps); // call method for heart movement, and heart collection
                if(heartCollected(heartPositions, interceptorPosition, heartWidth, heartHeight, interceptorWidth, interceptorHeight)){
                    lives += 1;
                    double[] lifePosition = {CANVAS_WIDTH - (lives)*heartWidth, CANVAS_HEIGHT -heartHeight/2.0 -20}; //updating lifeBar after collecting lives
                    lifeBar.add(lifePosition); //updating lifebar after collecting lives
                }
                if(bulletInterceptorCollision(  enemyBullets,  interceptorPosition, enemyBulletWidth,  enemyBulletHeight,  interceptorWidth, interceptorHeight)){
                    lives -= 1;
                    lifeBar.remove(lives); //updating lifeBar after getting hit
                }

                // Check win condition first: if all enemies are destroyed, player wins regardless of lives
                if(countRemainingEnemies(enemyPositions) == 0){
                    stage = "victory";
                }
                // Only check game over if we haven't won yet
                else if(lives == 0){
                    stage = "gameOver";
                }

                long currentTime = System.currentTimeMillis(); // used current time and lastPauseTime to implement a delay between pause and unpause key presses to prevent changing stages too fast when the key is held down
                if(currentTime - lastPauseTime > pauseDelay){
                    if(StdDraw.isKeyPressed(KeyEvent.VK_P)) {
                        stage = "Pause";
                        lastPauseTime = currentTime;
                    }
                }
            }
            else if(stage.equals("Pause")) { //Pause stage of the game, here we can see the paused screen and the game is frozen, I used if statements to check for key presses and change stage to gameplay, also used if statements to implement a delay between pause and unpause key presses to prevent changing stages too fast when the key is held down
                StdDraw.setFont(scoreFont);
                StdDraw.text(50, CANVAS_HEIGHT - 30, "Score: " + score); // First we display the score, lives and all the other elements at their last positions before pausing
                for (int i = 0; i < lives; i++) {                                   // We use nested for loops to get all the elements' positions
                    StdDraw.picture(lifeBar.get(i)[0], lifeBar.get(i)[1], "assets/heart.png", heartWidth, heartHeight);
                }
                StdDraw.picture(interceptorPosition[0], interceptorPosition[1], "assets/interceptor.png", interceptorWidth, interceptorHeight); //We do not use movement methods such as controlInterceptor or drawEnemyMovement, we just show the last positions
                for (int i = 0; i < enemyPositions.size(); i++){
                    if(enemyPositions.get(i).isEmpty()){
                        continue;
                    }
                    for (int j = 0; j < enemyPositions.get(i).size(); j++){
                        double[] enemyPosition = enemyPositions.get(i).get(j);
                        StdDraw.picture(enemyPosition[0], enemyPosition[1], "assets/enemyFighter.png", enemyWidth, enemyHeight);
                    }
                }
                for (int i = 0; i < interceptorBullets.size(); i++) { //for loop to show interceptor bullets
                    StdDraw.picture(interceptorBullets.get(i)[0], interceptorBullets.get(i)[1], "assets/bullet.png", interceptorBulletWidth, interceptorBulletHeight);
                }
                for (int i = 0; i < enemyBullets.size(); i++) { //for loop to show enemy bullets
                    StdDraw.picture(enemyBullets.get(i)[0], enemyBullets.get(i)[1], "assets/enemyBullet.png", enemyBulletWidth, enemyBulletHeight);
                }
                for (int i = 0; i < heartPositions.size(); i++) { // for loop to show hearts
                    StdDraw.picture(heartPositions.get(i)[0], heartPositions.get(i)[1], "assets/heart.png", heartWidth, heartHeight);
                }
                for (int a = 0; a < explosionAnimationValues.size(); a++) { //for loop to show explosion animations
                    double timeSinceExplosion = (lastPauseTime - totalPauseDuration - explosionAnimationValues.get(a)[2]); // the varaible used to check which frame we are in, we use lastPauseTime to get the moment we paused, totalPauseDuration to get the real time player waited in pause stages and explosionAnimationValues.get(a)[2] to get the moment of explosion
                    if (timeSinceExplosion < 100) {
                        StdDraw.picture(explosionAnimationValues.get(a)[0], explosionAnimationValues.get(a)[1], "assets/explosionBig.png", 50, 50);
                    }
                    else if (timeSinceExplosion < 200) {
                        StdDraw.picture(explosionAnimationValues.get(a)[0], explosionAnimationValues.get(a)[1], "assets/explosionSmall.png", 30, 30);
                    }
                }

                StdDraw.picture(CANVAS_WIDTH/2.0, CANVAS_HEIGHT/2.0, "assets/paused.png", CANVAS_WIDTH/2.0, CANVAS_HEIGHT/5.0); //show paused screen

                long currentTime = System.currentTimeMillis(); //Update the time variables we use for animations, and key delays
                if(currentTime - lastPauseTime > pauseDelay){
                    if(StdDraw.isKeyPressed(KeyEvent.VK_P)) {
                        lastUnpauseTime = currentTime;
                        totalPauseDuration += lastUnpauseTime - lastPauseTime;
                        stage = "Gameplay";
                        lastPauseTime = currentTime;
                    }
                }

            }

            else if(stage.equals("gameOver") || stage.equals("victory")){ //Ending stage of the game, here we can see the game over or victory screen according to the result, and we can choose to restart the game or end it
                if(stage.equals("victory")){
                    StdDraw.picture(CANVAS_WIDTH/2.0, CANVAS_HEIGHT/2.0 + 75, "assets/victory.png", CANVAS_WIDTH/2.0, CANVAS_HEIGHT/5.0); //show victory asset if the stage is victory
                }
                else{
                    StdDraw.picture(CANVAS_WIDTH/2.0, CANVAS_HEIGHT/2.0 + 75, "assets/gameOver.png", CANVAS_WIDTH/2.0, CANVAS_HEIGHT/5.0); //show game over asset if the stage is game over
                }
                StdDraw.setFont(endScoreFont);
                StdDraw.text(CANVAS_WIDTH/2.0, CANVAS_HEIGHT/2.0 -30, "Score: " + score); //show the total score
                long currentTime = System.currentTimeMillis();
                if(currentTime - lastEndStateChangeTime > KEY_PRESS_DELAY){ // I used endStates for checking if player has chosen restart or end game
                    if(StdDraw.isKeyPressed(KeyEvent.VK_UP)){
                        lastEndStateChangeTime = currentTime;
                        endState = "Restart";
                    }
                    else if(StdDraw.isKeyPressed(KeyEvent.VK_DOWN)){
                        lastEndStateChangeTime = currentTime;
                        endState = "End Game";
                    }
                }
                if(endState.equals("Restart")){ // If player chooses restart, we reset all the variables, arrays, arrayLists etc. to their initial values and start the game again
                    StdDraw.setFont(endingFontBold);
                    StdDraw.text(CANVAS_WIDTH/2.0, CANVAS_HEIGHT/2.0 -80, "> Restart <");
                    StdDraw.setFont(endingFontPlain);
                    StdDraw.text(CANVAS_WIDTH/2.0, CANVAS_HEIGHT/2.0 - 100, "End Game");
                    if((StdDraw.hasNextKeyTyped())){
                        char key = StdDraw.nextKeyTyped();
                        if(key == '\n' || key == '\r'){
                            interceptorPosition[0] = CANVAS_WIDTH/2.0; //reset interceptor position
                            interceptorPosition[1] = CANVAS_HEIGHT/6.0;
                            interceptorBullets.clear(); //reset bullet arrayLists, enemy positions and speeds
                            enemyPositions.clear();
                            enemySpeeds.clear();
                            for(int i = 0; i < layerNumber; i++){
                                enemySpeeds.add(enemySpeed);
                            }
                            enemyX = enemyWidth/2.0 + DistanceBetweenEnemies;
                            enemyY = CANVAS_HEIGHT - enemyHeight/2.0 - 40;
                            for(int i = 0; i < layerNumber; i++){ //same for loop we have in the beginning, we create positions once again
                                ArrayList<double[]> layer = new ArrayList<>();
                                for (int j = 0; j < enemyNumberPerLayer; j++){
                                    double[] enemyPosition = {enemyX, enemyY};
                                    layer.add(enemyPosition);
                                    enemyX += enemyWidth + DistanceBetweenEnemies;
                                }
                                enemyPositions.add(layer);
                                enemyX = enemyWidth/2.0 + DistanceBetweenEnemies;
                                enemyY -= enemyHeight + 50;
                            }
                            enemyBullets.clear();
                            score = 0; //reset score
                            lives = 3; //reset number of lives
                            heartPositions.clear(); //reset heart positions and lifeBar
                            lifeBar.clear();
                            for (int i = 0; i < lives; i++){
                                double[] lifePosition = {CANVAS_WIDTH - (i+1)*heartWidth, CANVAS_HEIGHT - heartHeight/2.0 - 20};
                                lifeBar.add(lifePosition);
                            }

                            explosionAnimationValues.clear(); //reset explosion animation values and pause times
                            lastPauseTime = 0;
                            lastUnpauseTime = 0;
                            totalPauseDuration = 0;
                            lastEndStateChangeTime = 0;
                            endState = "Restart"; //reset also the endState
                            stage = "Gameplay"; // change stage to Gameplay so that in the next loop the game starts again with the initial values
                        }
                    }
                }

                else if(endState.equals("End Game")){ // If player chooses end game, we simply exit the system
                    StdDraw.setFont(endingFontPlain);
                    StdDraw.text(CANVAS_WIDTH/2.0, CANVAS_HEIGHT/2.0 -80, "Restart");
                    StdDraw.setFont(endingFontBold);
                    StdDraw.text(CANVAS_WIDTH/2.0, CANVAS_HEIGHT/2.0 - 100, "> End Game <");
                    if(StdDraw.hasNextKeyTyped()){
                        char key = StdDraw.nextKeyTyped();
                        if(key == '\n'|| key == '\r'){ //If enter is pressed, exit the system
                            System.exit(0);
                        }
                    }
                }
            }

            StdDraw.show(); //Show the offscreen buffer
            StdDraw.pause(1000/fps); //pause according to the fps value
        }

    }

    //Method for controlling interceptor movement, used if statements to check for key presses and change interceptor positions in boundary conditions
    private static void controlInterceptor(double[] interceptorPosition, double interceptorSpeed,int fps, int logicalWidth, int logicalHeight, int interceptorWidth, int interceptorHeight){
        double realSpeed = 2*interceptorSpeed/fps; //realSpeed variable is used to make the movement smoother and get rid of fps effects, the coefficient 2 can be changed to increase the speed, I used /fps on some other local variables in other methods also to prevent movement dependence on fps
        if(interceptorPosition[0] > interceptorWidth/2.0 && StdDraw.isKeyPressed(KeyEvent.VK_LEFT)){
            interceptorPosition[0] -= realSpeed;
        }
        if(interceptorPosition[0] <  logicalWidth - interceptorWidth/2.0 && StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)){
            interceptorPosition[0] += realSpeed;
        }
        if(interceptorPosition[1] > interceptorHeight/2.0 && StdDraw.isKeyPressed(KeyEvent.VK_DOWN)){
            interceptorPosition[1] -= realSpeed;
        }
        if(interceptorPosition[1] < logicalHeight - interceptorHeight/2.0 && StdDraw.isKeyPressed(KeyEvent.VK_UP)){
            interceptorPosition[1] += realSpeed;
        }
    }

    //Method for controlling interceptor shooting and adding bullet positions (creating bullets) to the bullet array list
    private static void interceptorShoot(double[] interceptorPosition, ArrayList<double[]> interceptorBullets, int interceptorHeight){
        if(StdDraw.hasNextKeyTyped()) {
            if (StdDraw.nextKeyTyped() == ' '){ // if space is pressed
                double bulletX = interceptorPosition[0];
                double bulletY = interceptorPosition[1] + interceptorHeight/2.0; //bullet starts from the top of the interceptor, so we add interceptorHeight/2 to y position
                double[] bulletPositions = {bulletX, bulletY};
                interceptorBullets.add(bulletPositions);
            }
        }
    }

    //Method for drawing interceptor bullet movement, used if statements to check if the bullet is out of the screen and remove it from the array list, otherwise change its position according to the speed and draw it
    private static void drawInterceptorBulletMovement(ArrayList<double[]> interceptorBullets, double bulletWidth, double bulletHeight, double bulletSpeed, int logicalHeight, int fps) {
        for (int i = 0; i < interceptorBullets.size(); i++) {
            if (interceptorBullets.get(i)[1] > logicalHeight) {
                interceptorBullets.remove(i);
                i--;
            }
            else {
                StdDraw.picture(interceptorBullets.get(i)[0], interceptorBullets.get(i)[1], "assets/bullet.png", bulletWidth, bulletHeight);
                interceptorBullets.get(i)[1] += 2 * bulletSpeed / fps;
            }
        }
    }

    //Method for drawing enemy movement, used if statements to check for boundary conditions and change the direction of the movement by changing the speed sign, then change enemy positions according to their speeds and draw them
    private static void drawEnemyMovement(ArrayList<ArrayList<double[]>> enemyPositions, ArrayList<Double> enemySpeeds, final int logicalWidth, int enemyWidth, int enemyHeight, int fps){
        for (int i = 0; i < enemyPositions.size(); i++){
            double realSpeed = enemySpeeds.get(i)/fps;
            if(enemyPositions.get(i).isEmpty()){ // continue if there is no enemies left, this is important to prevent index out of bounds error when we try to access the first and last enemy position
                continue;
            }
            if(enemyPositions.get(i).get(0)[0] + realSpeed <= enemyWidth/2.0 || enemyPositions.get(i).get(enemyPositions.get(i).size()-1)[0] + realSpeed >= logicalWidth - enemyWidth/2.0){ //boundary conditions
                realSpeed = -realSpeed;
                enemySpeeds.set(i, realSpeed*fps);
            }
            for (int j = 0; j < enemyPositions.get(i).size(); j++){ //after checking boundary conditions and enemies left, draw the movement
                double[] enemyPosition = enemyPositions.get(i).get(j);
                enemyPosition[0] += realSpeed;
                StdDraw.picture(enemyPosition[0], enemyPosition[1], "assets/enemyFighter.png", enemyWidth, enemyHeight);
            }
        }
    }

    //Basic collision check method using distance and size of the entities, this method is used for checking collisions between two entities
    //Since all entities in the game are rectangular, we can check horizontal and vertical distances separately and compare them with the sum of half widths and half heights of the entities to check if they collide
    private static boolean checkCollision(double[] entity1, double[] entity2, double entity1Width, double entity1Height, double entity2Width, double entity2Height){
        double horizontalDistance = Math.abs(entity1[0] - entity2[0]);
        double verticalDistance = Math.abs(entity1[1] - entity2[1]);
        if(horizontalDistance < (entity1Width/2.0 + entity2Width/2.0) && verticalDistance < (entity1Height/2.0 + entity2Height/2.0)){
            return true;
        }
        else{
            return false;
        }
    }

    // Method for checking bullet enemy collision, used nested for loops to check each bullet with each enemy and if there is a collision, remove the bullet and the enemy from their array lists and return the position of the collision for explosion animation and heart drop, if there is no collision return {-1, -1} as an indicator
    // Used checkCollision method to check if bullet and emies collide
    private static double[] bulletEnemyCollision(ArrayList<double[]> interceptorBullets, ArrayList<ArrayList<double[]>> enemyPositions, double interceptorBulletWidth, double interceptorBulletHeight, double enemyWidth, double enemyHeight){
        for (int i = 0; i < interceptorBullets.size(); i++){
            for(int j = 0; j < enemyPositions.size(); j++){
                for(int k = 0; k < enemyPositions.get(j).size(); k++){
                    if(checkCollision(interceptorBullets.get(i), enemyPositions.get(j).get(k), interceptorBulletWidth, interceptorBulletHeight, enemyWidth, enemyHeight)){
                        double explosionXPosition = enemyPositions.get(j).get(k)[0]; // After collision, we get the position of the enemy so that we can use it for animation and heart drop
                        double explosionYPosition = enemyPositions.get(j).get(k)[1];
                        interceptorBullets.remove(i);
                        enemyPositions.get(j).remove(k);
                        return new double[]{explosionXPosition, explosionYPosition};
                    }
                }
            }
        }
        return new double[] {-1,-1}; // return -1,-1 if no collision, by doing this we can check if there is a collision directly
    }

    //Method for animating explosions using the information we get from the bulletEnemyCollision and interceptorEnemyCollision methods
    // We add the explosion positions and starting times to the explosionAnimationValues array list when there is a collision
    private static void animateExplosion(ArrayList<double[]> explosionAnimationValues , long totalPauseDuration){
        for (int a = 0; a < explosionAnimationValues.size(); a++) {
            long currentTime = System.currentTimeMillis();
            double timeSinceExplosion = (currentTime - totalPauseDuration - explosionAnimationValues.get(a)[2]); // the variable used to check which frame of the animation we should show
            if (timeSinceExplosion < 100) {
                StdDraw.picture(explosionAnimationValues.get(a)[0], explosionAnimationValues.get(a)[1], "assets/explosionBig.png", 50, 50);
            }
            else if (timeSinceExplosion < 200) {
                StdDraw.picture(explosionAnimationValues.get(a)[0], explosionAnimationValues.get(a)[1], "assets/explosionSmall.png", 30, 30);
            }
            else {
                explosionAnimationValues.remove(a);
                a--;
            }
        }
    }

    // Method for random heart drops
    // Used Random class to generate random numbers and if they are less then a limit, there occurs a heart drop
    private static void randomHeartDrop(ArrayList<double[]> heartPositions, double xPosition, double yPosition){
        Random random = new Random();
        if (random.nextInt(100) < 35){
            heartPositions.add(new double[] {xPosition, yPosition}); //adding newly generated heart's positions to the array
        }
    }

    //Method for drawing hear movement, used if statements to check if the heart is out of the screen and remove it from the array list, otherwise change its position according to the speed and draw it
    private static void drawHeartMovement(ArrayList<double[]> heartPositions, double heartWidth, double heartHeight, double heartSpeed, int fps){
        for (int i = 0; i < heartPositions.size(); i++) {
            if (heartPositions.get(i)[1] < 0) {
                heartPositions.remove(i);
                i--;
            }
            else {
                StdDraw.picture(heartPositions.get(i)[0], heartPositions.get(i)[1], "assets/heart.png", heartWidth, heartHeight);
                heartPositions.get(i)[1] -= 2 * heartSpeed / fps;
            }
        }
    }

    // Method for checking heart collection, used for loops to check each heart with the interceptor and if there is a collision, remove the heart from the array list and return true for increasing lives and updating lifeBar, if there is no collision return false
    private static boolean heartCollected(ArrayList<double[]> heartPositions, double[] interceptorPosition , int heartWidth, int heartHeight, int interceptorWidth, int interceptorHeight){
        for(int i = 0; i < heartPositions.size(); i++){
            if(checkCollision(heartPositions.get(i), interceptorPosition, heartWidth, heartHeight, interceptorWidth, interceptorHeight)){
                heartPositions.remove(i);
                return true;
            }
        }
        return false;
    }

    //Method for enemy shooting
    // Used Random class to generate random number and if the number is less than a limit, the enemy shoots, and we add the bullet position to the enemyBullets array list, then we use drawEnemyBulletMovement method to show these bullets and change their positions
    private static void enemyShoot(ArrayList<ArrayList<double[]>> enemyPositions, ArrayList<double[]> enemyBullets, int enemyHeight, int fps){
        Random random = new Random();
        for(int i = 0; i < enemyPositions.size();i++){
            for(int j = 0; j < enemyPositions.get(i).size(); j++){
                if(random.nextInt(100)  < 2.5) {
                    double bulletX = enemyPositions.get(i).get(j)[0];
                    double bulletY = enemyPositions.get(i).get(j)[1] - enemyHeight / 2.0; //initial position of an enemyBullet
                    double[] bulletPositions = {bulletX, bulletY};
                    enemyBullets.add(bulletPositions);
                }
            }
        }
    }

    //Metod for drawing enemy bullet movement, used if statements to check if the bullet is out of the screen and remove it from the array list, otherwise change its position according to the speed and draw it
    private static void drawEnemyBulletMovement(ArrayList<double[]> enemyBullets, double bulletWidth, double bulletHeight, double bulletSpeed, int logicalHeight, int fps) {
        for (int i = 0; i < enemyBullets.size(); i++) {
            if (enemyBullets.get(i)[1] < 0) {
                enemyBullets.remove(i);
                i--;
            }
            else {
                StdDraw.picture(enemyBullets.get(i)[0], enemyBullets.get(i)[1], "assets/enemyBullet.png", bulletWidth, bulletHeight);
                enemyBullets.get(i)[1] -= 2 * bulletSpeed / fps;
            }
        }
    }

    // Method for checking collision between enemy bullets and interceptor
    // Used a for loop to check each enemy bullet with the interceptor and if there is a collision, remove the bullet from the array list and return true for decreasing lives and updating lifeBar, if there is no collision return false
    private static boolean bulletInterceptorCollision(ArrayList<double[]> enemyBullets, double[] interceptorPosition, int enemyBulletWidth, int enemyBulletHeight, int interceptorWidth, int interceptorHeight){
        for(int i = 0; i < enemyBullets.size(); i++){
            if(checkCollision(enemyBullets.get(i), interceptorPosition, enemyBulletWidth, enemyBulletHeight, interceptorWidth, interceptorHeight)){
                enemyBullets.remove(i);
                return true;
            }
        }
        return false;
    }

    //Method for checking collision between interceptor and enemies, used nested for loops to check each enemy with the interceptor and if there is a collision, remove the enemy from the array list and return the position of the collision for explosion animation and heart drop, if there is no collision return {-1, -1} as an indicator
    private static double[] interceptorEnemyCollision(ArrayList<ArrayList<double[]>> enemyPositions, double[] interceptorPosition, int enemyWidth, int enemyHeight, int interceptorWidth, int interceptorHeight){
        for (int i = 0; i < enemyPositions.size(); i++){
            for (int j = 0; j < enemyPositions.get(i).size(); j++){
                if(checkCollision(enemyPositions.get(i).get(j), interceptorPosition, enemyWidth, enemyHeight, interceptorWidth, interceptorHeight)) {
                    double explosionXPosition = enemyPositions.get(i).get(j)[0]; // After collision, we get the position of the enemy so that we can use it for animation and heart drop
                    double explosionYPosition = enemyPositions.get(i).get(j)[1];
                    enemyPositions.get(i).remove(j);
                    return new double[]{explosionXPosition, explosionYPosition};
                }
            }
        }
        return new double[] {-1, -1};
    }

    //Method for counting total number of remaining enemies, used a for loop to count the size of each layer, then return the sum
    private static int countRemainingEnemies(ArrayList<ArrayList<double[]>> enemyPositions){
        int count = 0;
        for(int i = 0; i < enemyPositions.size(); i++){
            count += enemyPositions.get(i).size();
        }
        return count;
    }

}

