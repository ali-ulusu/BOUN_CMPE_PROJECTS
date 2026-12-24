// Name: Ali ULUSU
// ID: 2024400312


import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class Bonus {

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


        int enemyBulletWidth = CANVAS_WIDTH/30; //declared enemy bullet width, height and speed, created an arrayList to store positions of enemy bullets
        int enemyBulletHeight = CANVAS_HEIGHT/30;
        double enemyBulletSpeed = 200.0;
        ArrayList<double[]> enemyBullets = new ArrayList<>();

        // ############ BONUS PART VARIABLES ############
        // In the bonus part, I added two enemy types: bonusEnemy which rotates around a reference point and shoots always downwards,
        // and bonusEnemy2 which stays still on the reference point and aims at the interceptor
        double[] referencePoint = {200, 400}; // the point around which the bonusEnemies rotate, it is basically the central point of the enemy orbit
        double radius = 80; //the radius of the orbits
        double[] bonusEnemy2 = {referencePoint[0], referencePoint[1], 3}; //bonus enemy2 {x position, y position, health}
        int bonusEnemyWidth = 40; //declared width and height of the bonus enemies
        int bonusEnemyHeight = 60;
        int bonusEnemy2Width = 40;
        int bonusEnemy2Height = 80;
        ArrayList<double[]> bonusBullets = new ArrayList<>(); //added a new type of bullet for bonusEnemy2, we will store {x position, y position, angle with vertical} in the array list. angle information will be used for movement and attitude determination
        int bonusBulletWidth = bonusEnemy2Width/3;
        int bonusBulletHeight = bonusEnemy2Height/3;
        double bonusBulletSpeed = 150.0;
        ArrayList<double[]> bonusEnemies = new ArrayList<>(); //array list for bonus enemies,  stores {x position, y position, rotation direction (1 for clockwise, 2 for counterclockwise), health}
        ArrayList<Double> bonusEnemyAngles = new ArrayList<>();
        bonusEnemies.add(new double[]{referencePoint[0] + radius, referencePoint[1], 1, 2}); //added 6 bonus enemies to the arraylist manually, it can be also done by loops and using sin and cos functions
        bonusEnemies.add(new double[]{referencePoint[0] - radius, referencePoint[1], 1, 2});
        bonusEnemies.add(new double[]{referencePoint[0] + 2*radius, referencePoint[1], 2, 2});
        bonusEnemies.add(new double[]{referencePoint[0] - 2*radius,  referencePoint[1], 2, 2});
        bonusEnemies.add(new double[]{referencePoint[0], referencePoint[1] + 2*radius,2 , 2});
        bonusEnemies.add(new double[]{referencePoint[0], referencePoint[1] - 2*radius, 2, 2});
        for(int i = 0; i < bonusEnemies.size(); i++){
            double angle = Math.atan2(bonusEnemies.get(i)[1] - referencePoint[1], bonusEnemies.get(i)[0] -referencePoint[0]); //calculated the initial angles of the bonus enemies according to their positions
            bonusEnemyAngles.add(angle);                                                                                      //we calculate the vertical distance and horizontal distance and take arctan2 to get the angle,
        }                                                                                                                     //atan2 is a better version of atan:  it gives the correct angle in all quadrants and also when the horizontal distance is 0, it does not give an error
        double rotateAngle = Math.PI / 180 * 1.5 ; // rotation angle for bonus enemies, it is used in the drawBonusEnemyMovement method to change the angles of the enemies equally in each frame, this provides a constant rotational speed, so the linear speed is faster for the outer enemies
                                                  // since we haven't divided it by fps, the speed will be affected by fps changes, but I think there's no problem with that
        // ############ END OF BONUS PART VARIABLES ############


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
                drawBonusEnemyMovement(referencePoint, bonusEnemies, bonusEnemyWidth, bonusEnemyHeight , bonusEnemyAngles, rotateAngle, fps); //call method for drawing bonus enemy movement
                bonusEnemyShoot(bonusEnemies, enemyBullets, bonusEnemyHeight, fps); //call method for bonus enemy shooting

                if(bonusEnemy2[2] > 0){
                    drawBonusEnemy2(bonusEnemy2, bonusEnemy2Width, bonusEnemy2Height, interceptorPosition);
                    bonusEnemy2Shoot(bonusEnemy2,interceptorPosition, bonusEnemy2Height, bonusBullets);
                } //draw bonus enemy2 and make it shoot only if its lives are more than 0


                drawInterceptorBulletMovement(interceptorBullets, interceptorBulletWidth, interceptorBulletHeight, interceptorBulletSpeed, CANVAS_HEIGHT, fps); //call methods for displaying interceptor bullets and enemy bullets and their movements
                drawEnemyBulletMovement(enemyBullets, enemyBulletWidth, enemyBulletHeight, enemyBulletSpeed, CANVAS_HEIGHT, fps); //call methods fpr enemy movements
                drawBonusBulletMovement(bonusBullets, bonusBulletWidth, bonusBulletHeight, bonusBulletSpeed, fps);

                double[] explosionByBulletPosition= bulletBonusEnemyCollision(interceptorBullets, bonusEnemies, bonusEnemyAngles, interceptorBulletWidth, interceptorBulletHeight, bonusEnemyWidth, bonusEnemyHeight);
                double[] explosionByInterceptorPosition = interceptorEnemyCollision(bonusEnemies, bonusEnemyAngles, interceptorPosition, bonusEnemyWidth, bonusEnemyHeight, interceptorWidth, interceptorHeight); //call methods for checking collisions between bullets and enemies OR interceptor and enemies, then return positions of these collisions for explosion animations
                double[] explosionBonusEnemy2 = bonusEnemy2InterceptorCollision(bonusEnemy2, interceptorPosition, bonusEnemy2Width, bonusEnemy2Height, interceptorWidth, interceptorHeight);
                double[] explosionBonusEnemy2ByBullet = bonusEnemy2Hit(bonusEnemy2, interceptorBullets, interceptorBulletWidth, interceptorBulletHeight, bonusEnemy2Width, bonusEnemy2Height);  //call methods specifically for bonusEnemy2 for checking collisions between bullets and enemies OR interceptor and enemies, then return positions of these collisions for explosion animations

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
                    if (lives > 0){
                        lives -= 1;
                        lifeBar.remove(lives);
                    }
                    double explosionXPosition = explosionByInterceptorPosition[0];
                    double explosionYPosition = explosionByInterceptorPosition[1];
                    randomHeartDrop(heartPositions, explosionXPosition, explosionYPosition);
                    long explosionTime = System.currentTimeMillis() - totalPauseDuration; // we need to subtract totalPauseDuration from current time to get the correct time since explosion, otherwise the explosion animation will be messed up after pausing and unpausing the game
                    explosionAnimationValues.add(new double[]{explosionXPosition, explosionYPosition, explosionTime});
                }
                if(explosionBonusEnemy2[0] != -1){ //if the player collides with bonusEnemy2, same logic with other collisions, but since bonusEnemy2 has 3 lives, we only decrease lives and add explosion animation when the collision happens and bonusEnemy2's health is decreased to 0
                    score += 30;
                    int damage = 3;
                    while(damage > 0 && lives > 0){ //used this while loop to show the decrease in lives one by one in the animations and control it according to the damage of the enemy, this prevents sudden decreases and unexpected errors
                        lives -= 1;
                        lifeBar.remove(lives);
                        damage--;
                    }
                    double explosionXPosition = explosionBonusEnemy2[0];
                    double explosionYPosition = explosionBonusEnemy2[1];
                    randomHeartDrop(heartPositions, explosionXPosition, explosionYPosition);
                    long explosionTime = System.currentTimeMillis() - totalPauseDuration; // we need to subtract totalPauseDuration from current time to get the correct time since explosion, otherwise the explosion animation will be messed up after pausing and unpausing the game
                    explosionAnimationValues.add(new double[]{explosionXPosition, explosionYPosition, explosionTime});
                }
                if(explosionBonusEnemy2ByBullet[0] != -1){ //if bonusEnemy2 explodes from a bullet
                    score += 30;
                    double explosionXPosition = explosionBonusEnemy2ByBullet[0];
                    double explosionYPosition = explosionBonusEnemy2ByBullet[1];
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
                    if(lives > 0){
                        lives -= 1;
                        lifeBar.remove(lives); //updating lifeBar after getting hit
                    }
                }
                if(bonusBulletInterceptorCollision(bonusBullets, interceptorPosition, bonusBulletWidth, bonusBulletHeight, interceptorWidth, interceptorHeight)){
                    if(lives > 0){
                        lives -= 1;
                        lifeBar.remove(lives);
                    }
                }

                // Check win condition first: if all enemies are destroyed, player wins regardless of lives
                if(bonusEnemies.isEmpty() && bonusEnemy2[2] <= 0){
                    stage = "victory";
                }
                // Only check game over if we haven't won yet, use <= 0 to prevent unexpected errors
                else if(lives <= 0){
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

                for (int i = 0; i < bonusEnemies.size(); i++){
                    double[] enemyPosition = bonusEnemies.get(i);
                    StdDraw.picture(enemyPosition[0], enemyPosition[1], "assets/bonusEnemy.png", bonusEnemyWidth, bonusEnemyHeight);
                }

                if(bonusEnemy2[2] > 0){ //add bonusEnemy2 to the paused screen only if its health is more than 0
                    drawBonusEnemy2(bonusEnemy2, bonusEnemy2Width, bonusEnemy2Height, interceptorPosition);
                }

                for (int i = 0; i < interceptorBullets.size(); i++) { //for loop to show interceptor bullets
                    StdDraw.picture(interceptorBullets.get(i)[0], interceptorBullets.get(i)[1], "assets/bullet.png", interceptorBulletWidth, interceptorBulletHeight);
                }
                for (int i = 0; i < enemyBullets.size(); i++) { //for loop to show enemy bullets
                    StdDraw.picture(enemyBullets.get(i)[0], enemyBullets.get(i)[1], "assets/enemyBullet.png", enemyBulletWidth, enemyBulletHeight);
                }
                for(int i = 0; i < bonusBullets.size(); i++){
                    StdDraw.picture(bonusBullets.get(i)[0], bonusBullets.get(i)[1], "assets/bonusEnemyBullet1.png", bonusBulletWidth, bonusBulletHeight, Math.toDegrees(bonusBullets.get(i)[2]) + 90);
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
                            bonusEnemies.clear();
                            bonusEnemyAngles.clear();
                            bonusEnemy2[0] = referencePoint[0];
                            bonusEnemy2[1] = referencePoint[1];
                            bonusEnemy2[2] = 3;
                            bonusEnemies.add(new double[]{referencePoint[0] + radius, referencePoint[1], 1, 2});
                            bonusEnemies.add(new double[]{referencePoint[0] - radius, referencePoint[1], 1, 2});
                            bonusEnemies.add(new double[]{referencePoint[0] + 2*radius, referencePoint[1], 2, 2});
                            bonusEnemies.add(new double[]{referencePoint[0] - 2*radius,  referencePoint[1], 2, 2});
                            bonusEnemies.add(new double[]{referencePoint[0], referencePoint[1] + 2*radius,2 , 2});
                            bonusEnemies.add(new double[]{referencePoint[0], referencePoint[1] - 2*radius, 2, 2});
                            for(int i = 0; i < bonusEnemies.size(); i++){
                                double angle = Math.atan2(bonusEnemies.get(i)[1] - referencePoint[1], bonusEnemies.get(i)[0] -referencePoint[0]);
                                bonusEnemyAngles.add(angle);
                            }
                            enemyBullets.clear(); //clear bullet arraylists
                            bonusBullets.clear();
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
    private static double[] bulletBonusEnemyCollision(ArrayList<double[]> interceptorBullets, ArrayList<double[]> bonusEnemies, ArrayList<Double> bonusEnemyAngles, double interceptorBulletWidth, double interceptorBulletHeight, double enemyWidth, double enemyHeight){
        for (int i = 0; i < interceptorBullets.size(); i++) {
            for (int j = 0; j < bonusEnemies.size(); j++) {
                if (checkCollision(interceptorBullets.get(i), bonusEnemies.get(j), interceptorBulletWidth, interceptorBulletHeight, enemyWidth, enemyHeight)) {
                    double explosionXPosition = bonusEnemies.get(j)[0]; // After collision, we get the position of the enemy so that we can use it for animation and heart drop
                    double explosionYPosition = bonusEnemies.get(j)[1];
                    interceptorBullets.remove(i);
                    bonusEnemies.get(j)[3] -= 1;
                    if (bonusEnemies.get(j)[3] <= 0) { // if the enemy's health is 0, we remove it from the array list, otherwise we just decrease its health and do not remove it, this way we can implement enemies that need multiple hits to be destroyed
                        bonusEnemies.remove(j);
                        bonusEnemyAngles.remove(j);
                        return new double[]{explosionXPosition, explosionYPosition};
                    }
                    else{
                        return new double[] {-1,-1};
                    }
                }
            }
        }
        return new double[] {-1,-1}; // return -1,-1 if no explosion, by doing this we can check if there is a collision directly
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
    private static void bonusEnemyShoot(ArrayList<double[]> bonusEnemyPositions, ArrayList<double[]> enemyBullets, int enemyHeight, int fps){
        Random random = new Random();
        for(int i = 0; i < bonusEnemyPositions.size();i++){
            if(random.nextInt(100)  < 1.5) {
                double bulletX = bonusEnemyPositions.get(i)[0];
                double bulletY = bonusEnemyPositions.get(i)[1] - enemyHeight / 2.0; //initial position of an enemyBullet
                double[] bulletPositions = {bulletX, bulletY};
                enemyBullets.add(bulletPositions);
            }
        }
    }

    //Method for drawing enemy bullet movement, used if statements to check if the bullet is out of the screen and remove it from the array list, otherwise change its position according to the speed and draw it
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
    private static double[] interceptorEnemyCollision(ArrayList<double[]> bonusEnemies, ArrayList<Double> bonusEnemyAngles,  double[] interceptorPosition, int enemyWidth, int enemyHeight, int interceptorWidth, int interceptorHeight){
        for (int i = 0; i < bonusEnemies.size(); i++){
            if(checkCollision(bonusEnemies.get(i), interceptorPosition, enemyWidth, enemyHeight, interceptorWidth, interceptorHeight)) {
                double explosionXPosition = bonusEnemies.get(i)[0]; // After collision, we get the position of the enemy so that we can use it for animation and heart drop
                double explosionYPosition = bonusEnemies.get(i)[1];
                bonusEnemies.remove(i);
                bonusEnemyAngles.remove(i);
                return new double[]{explosionXPosition, explosionYPosition};
            }
        }
        return new double[] {-1, -1};
    }

    //Method for rotating an entity around a fixed reference point, used in movement of bonus enemies
    // we calculate the distance of the enemy to the reference point and then change it position using cos and sin of the angle provided
    // be careful that the angle inside sin and cos are in radians
    private static void rotateEntity(double[] referencePoint, double[] entity, double rotateAngle){
        double xC = referencePoint[0];
        double yC = referencePoint[1];
        double x = entity[0];
        double y = entity[1];
        double radius = Math.sqrt(Math.pow(x - xC, 2) + Math.pow(y - yC, 2));
        entity[0] = xC + radius*Math.cos(rotateAngle);
        entity[1] = yC + radius*Math.sin(rotateAngle);
    }

    // Method for drawing bonus enemy movement, used for loops to draw each enemy and change their positions using rotateEntity method
    private static void drawBonusEnemyMovement(double[] referencePoint, ArrayList<double[]> bonusEnemyPositions,  int bonusEnemyWidth, int bonusEnemyHeight,
                                               ArrayList<Double> bonusEnemyAngles, double rotateAngle, int fps){
        for(int i = 0; i < bonusEnemyPositions.size(); i++){
            StdDraw.picture(bonusEnemyPositions.get(i)[0], bonusEnemyPositions.get(i)[1], "assets/bonusEnemy.png", bonusEnemyWidth, bonusEnemyHeight);
            if(bonusEnemyPositions.get(i)[2] == 1){
                bonusEnemyAngles.set(i, bonusEnemyAngles.get(i) - rotateAngle); //if the third value of the enemy's position array is 1, we rotate it in one direction, if it is 2 we rotate it in the other direction, this way we can have enemies rotating in different directions and make the game more dynamic
            }
            else if(bonusEnemyPositions.get(i)[2] == 2){
                bonusEnemyAngles.set(i, bonusEnemyAngles.get(i) + rotateAngle);
            }
            rotateEntity(referencePoint, bonusEnemyPositions.get(i), bonusEnemyAngles.get(i));
        }
    }

    //Method for drawing bonusEnemy2
    //Since bonusEnemy2 chases the player, we calculate the angle between the enmy and the player using atan2, then we rotate the enemy according to this angle
    private static void drawBonusEnemy2(double[] bonusEnemy2, int bonusEnemy2Width, int bonusEnemy2Height, double[] interceptorPosition){
        double chaseAngle = Math.atan2(interceptorPosition[1] - bonusEnemy2[1], interceptorPosition[0] - bonusEnemy2[0]);
        StdDraw.picture(bonusEnemy2[0], bonusEnemy2[1], "assets/bonusEnemy2.png", bonusEnemy2Width, bonusEnemy2Height, Math.toDegrees(chaseAngle + Math.PI / 2)); //we add 90 degrees because the asset is initially facing down (meaning -90 degrees), we add 90 to make it face the positive x direction
    }

    //Method for bonusEnemy2 shooting,
    //similar to drawBonusEnemy2 method, we calculate the angle first, then we use Random class to generate random numbers and if they are less than a limit, bonusEnemy2 shoots and creates bonusBullets
    private static void bonusEnemy2Shoot(double[] bonusEnemy2, double[] interceptorPosition, int bonusEnemy2Height, ArrayList<double[]> bonusBullets){
        double chaseAngle = Math.atan2(interceptorPosition[1] - bonusEnemy2[1], interceptorPosition[0] - bonusEnemy2[0]);
        Random random = new Random();
        if(random.nextInt(100) < 1.5){
            double bulletX = bonusEnemy2[0] + bonusEnemy2Height/2.0 * Math.cos(chaseAngle); // initial position of the bullet is also calculated using os and sin functions to make it look like the bullet is coming out of the front of the enemy
            double bulletY = bonusEnemy2[1] + bonusEnemy2Height/2.0 * Math.sin(chaseAngle);
            double[] newBullet = {bulletX, bulletY, chaseAngle};
            bonusBullets.add(newBullet);
        }
    }

    //Method for drawing bonusEnemy2's bullet movements
    //Checked the boundary conditions, if the bullet is out of the screen, remove it from the array list
    private static void drawBonusBulletMovement(ArrayList<double[]> bonusBullets, int bonusBulletWidth, int bonusBulletHeight, double bonusBulletSpeed, int fps){
        for(int i = bonusBullets.size() - 1 ; i >= 0 ; i--){
            if(bonusBullets.get(i)[0] < 0 || bonusBullets.get(i)[0] > CANVAS_WIDTH || bonusBullets.get(i)[1] < 0 || bonusBullets.get(i)[1] > CANVAS_HEIGHT){
                bonusBullets.remove(i);
            }
            else{
                StdDraw.picture(bonusBullets.get(i)[0], bonusBullets.get(i)[1], "assets/bonusEnemyBullet1.png", bonusBulletWidth, bonusBulletHeight, Math.toDegrees(bonusBullets.get(i)[2] + Math.PI / 2));
                bonusBullets.get(i)[0] += 2 * bonusBulletSpeed / fps * Math.cos(bonusBullets.get(i)[2]); // we use cos and sin of the angles we stored in the bonusBullets array and rotate the bullet according to its angle
                bonusBullets.get(i)[1] += 2 * bonusBulletSpeed / fps * Math.sin(bonusBullets.get(i)[2]); // we also divide the speed to its components in x and y directions using sin and cos
            }                                                                                            // we also divide the speed by fps to prevent movement dependence on fps
        }
    }

    //Method for checking collision between bonusEnemy2's bullets and interceptor, used for loops to check each bullet with the interceptor and if there is a collision, remove the bullet from the array list and return true for decreasing lives and updating lifeBar, if there is no collision return false
    private static boolean bonusBulletInterceptorCollision(ArrayList<double[]> bonusBullets, double[] interceptorPosition, int bonusBulletWidth, int bonusBulletHeight, int interceptorWidth, int interceptorHeight){
        for(int i = 0; i < bonusBullets.size(); i++){
            if(checkCollision(bonusBullets.get(i), interceptorPosition, bonusBulletWidth, bonusBulletHeight, interceptorWidth, interceptorHeight)){
                bonusBullets.remove(i);
                return true;
            }
        }
        return false;
    }

    //Method for checking if the bonusEnemy2 is hit by the interceptor's bullets, used nested for loops to check each bullet with bonusEnemy2 and if there is a collision, remove the bullet from the array list and decrease bonusEnemy2's health by 1, if the health is 0, return the position of the enemy for explosion animation and heart drop, if there is no collision return {-1, -1} as an indicator
    private static double[] bonusEnemy2Hit(double[] bonusEnemy2, ArrayList<double[]> interceptorBullets, int bonusEnemy2Width, int bonusEnemy2Height, int interceptorBulletWidth, int interceptorBulletHeight) {
        if(bonusEnemy2[2] <= 0) return new double[] {-1, -1};
        for(int i = interceptorBullets.size() - 1; i >= 0; i--){
            if(checkCollision(interceptorBullets.get(i), bonusEnemy2, interceptorBulletWidth, interceptorBulletHeight, bonusEnemy2Width, bonusEnemy2Height)){
               interceptorBullets.remove(i);
               bonusEnemy2[2] -= 1;
               if(bonusEnemy2[2] <= 0){
                   double explosionXPosition = bonusEnemy2[0];
                   double explosionYPosition = bonusEnemy2[1];
                   return new double[]{explosionXPosition, explosionYPosition};
               }
               else{
                   return new double[] {-1, -1};
               }
            }
        }
        return new double[] {-1, -1};
    }

    //Method for checking collision between bonusEnemy2 and interceptor, if there is a collision, we set bonusEnemy2's health to 0 to remove it from the game and return the position of the collision for explosion animation and heart drop, if there is no collision return {-1, -1} as an indicator
    private static double[] bonusEnemy2InterceptorCollision(double[] bonusEnemy2, double[] interceptorPosition, int bonusEnemy2Width, int bonusEnemy2Height, int interceptorWidth, int interceptorHeight){
        if(bonusEnemy2[2] > 0 && checkCollision(bonusEnemy2, interceptorPosition, bonusEnemy2Width, bonusEnemy2Height, interceptorWidth, interceptorHeight)){
            double explosionXPosition = bonusEnemy2[0];
            double explosionYPosition = bonusEnemy2[1];
            bonusEnemy2[2] = 0;
            return new double[] {explosionXPosition, explosionYPosition};
        }
        return new double[] {-1, -1};
    }
}


