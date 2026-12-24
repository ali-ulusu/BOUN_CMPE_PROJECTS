//Ali ULUSU
//2024400312

import java.awt.event.KeyEvent;

public class Mario {

    public final int spawnX = 60;
    public final int spawnY = 770;
    public int x;
    public int y;
    public double speedY;
    public double gravity;

    private final int size = 40;
    private int deathCount;
    private boolean isDead;

    // Horizontal movement and animation state.
    public double speedX;
    private String currentState = "standRight";
    private boolean facingRight = true;
    public boolean isTeleporting = false;

    // keyNotReleased prevents repeated jump triggers while W is held down.
    private boolean keyNotReleased = false;

    public Mario(int x, int y) {
        this.x = x;
        this.y = y;
        speedY = 0.0;
        gravity = -3.00;
        deathCount = 0;
        isDead = false;
    }

    public int getSize() {
        return size;
    }

    public int getDeathCount() {
        return deathCount;
    }

    public boolean getIsDead() {
        return isDead;
    }

    public double handleInput(int frame, boolean onGround){
        // Ignore movement input while dead or during portal animation.
        if(isDead){
            speedX = 0.00;
            return speedX;
        }
        if(isTeleporting){
            speedX = 0.0;
            currentState = "crouch";
            return speedX;
        }
        else {
            if (StdDraw.isKeyPressed(KeyEvent.VK_W) && onGround && !keyNotReleased) {
                jump();
                keyNotReleased = true;
            }
            else if (!StdDraw.isKeyPressed(KeyEvent.VK_W)) {
                keyNotReleased = false;
            }

            if (StdDraw.isKeyPressed(KeyEvent.VK_A)) {
                speedX = -5.00;
                facingRight = false;
                if (onGround) {
                    if ((frame / 8) % 2 == 0) {
                        currentState = "walkLeft1";
                    }
                    else {
                        currentState = "walkLeft2";
                    }
                }
                else {
                    currentState = "jumpLeft";
                }
            }

            else if (StdDraw.isKeyPressed(KeyEvent.VK_D)) {
                speedX = 5.00;
                facingRight = true;
                if (onGround) {
                    if (frame / 8 % 2 == 0) {
                        currentState = "walkRight1";
                    }
                    else {
                        currentState = "walkRight2";
                    }
                }
                else {
                    currentState = "jumpRight";
                }
            }

            else {
                speedX = 0.00;
                if (onGround) {
                    if (facingRight) {
                        currentState = "standRight";
                    }
                    else {
                        currentState = "standLeft";
                    }
                }
                else {
                    if (facingRight) {
                        currentState = "jumpRight";
                    }
                    else {
                        currentState = "jumpLeft";
                    }
                }
            }
            return speedX;
        }
    }

    public void jump(){
        // Keep jump sprite direction aligned with last horizontal facing.
        if(facingRight){
            currentState = "jumpRight";
        }
        else{
            currentState = "jumpLeft";
        }
        speedY = 30.00;
    }

    public boolean checkEnemyCollision(Enemy enemy){
        double horizontalDistance = Math.abs(this.x - enemy.getX());
        double verticalDistance = Math.abs(this.y - enemy.getY());
        if(horizontalDistance < (this.size/2.0 + enemy.getSize()/2.0) && verticalDistance < (this.size/2.0 + enemy.getSize()/2.0)){ //I might also store the halfSizes of the enemies in the arrayList so this calculation may change a little
            return true;
        }
        else{
            return false;
        }
    }


    public void die(){
        if(!isDead){
            isDead = true;
            deathCount += 1;
            speedY = 15.00;
        }
    }

    public void respawn(){
        this.x = spawnX;
        this.y = spawnY;
        speedX = 0.0;
        speedY = 0.0;
        gravity = -3.00;
        isDead = false;
    }

    public void resetDeathCount(){
        this.deathCount = 0;
    }

    public void draw(){
        if(isDead){
            StdDraw.picture(x, y, "assets/dead.png", size, size);
        }
        else{
            StdDraw.picture(x, y, "assets/" + currentState + ".png", size, size);
        }
    }
}
