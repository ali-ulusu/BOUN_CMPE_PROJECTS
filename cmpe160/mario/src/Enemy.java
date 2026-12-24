//Ali ULUSU
//2024400312

public class Enemy {
    private int x;
    private int y;
    private int size;
    private int x1;
    private int x2;

    private int speed; // I declared speed variable to control the movement of the enemy, it also controls direction of the movement

    public Enemy(int x, int y, int size, int speed, int x1, int x2) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.x1 = x1;
        this.x2 = x2;
        this.speed = speed;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public int getSize() {
        return size;
    }

    public void move(){
        int nextX = x + speed; // I calculate the next position by adding speed to current position and check the boundary conditions, then I update the position of the enemy
        if (nextX <= x1){
            x = x1;
            speed = -speed;
        }
        else if(nextX >= x2){
            x = x2;
            speed = -speed;
        }
        x = nextX;
    }

    public void draw(){
        StdDraw.picture(x, y, "assets/mushroom.png", size, size);
    }
}
