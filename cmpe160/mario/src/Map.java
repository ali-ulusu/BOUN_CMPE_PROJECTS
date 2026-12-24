//Ali ULUSU
//2024400312

public class Map {
    // Rectangles are stored as [x, y, halfWidth, halfHeight].
    private int[][] obstacles;
    private int[][] pipes;
    private int[][] portals;
    private int[][] coins;
    // Custom level schema: [state, x, y, halfWidth, halfHeight].
    private int[][] customLevelElements;
    private boolean portalCooldown = false;

    public Map(int[][] obstacles, int[][] pipes, int[][] portals) {
        this.obstacles = obstacles;
        this.pipes = pipes;
        this.portals = portals;
    }

    public int[][] getObstacles() {
        return obstacles;
    }

    public int[][] getPipes() {
        return pipes;
    }

    public int[][] getPortals() {
        return portals;
    }

    public void setCoins(int[][] coins) {
        this.coins = coins;
    }

    public void setCustomLevelElements(int[][] customLevelElements){
        this.customLevelElements = customLevelElements;
    }


    public int collectCoin(Mario mario){
        // Collected coins are marked by negating x so they can be reused on restart.
        for(int i = 0; i < coins.length; i++){
            int[] collidedCoinData = checkCollision(mario.x + mario.speedX, mario.y + mario.speedY, mario.getSize() / 2.0, coins[i]);
            if (collidedCoinData[0] != -1){
                coins[i][0] *= -1;
                return 1;
            }
        }
        return 0;
    }

    public boolean collectStar(Mario mario){
        if(customLevelElements.length == 0){
            return false;
        }
        // Convert custom element row into a normal collision rectangle.
        int[] starRect = {
                customLevelElements[1][1],
                customLevelElements[1][2],
                customLevelElements[1][3],
                customLevelElements[1][4]
        };
        int[] collidedStarData = checkCollision(mario.x + mario.speedX, mario.y + mario.speedY, mario.getSize() / 2.0, starRect);
        int starState = customLevelElements[1][0];
        if(starState == 1){
            if(collidedStarData[0] != -1){
                return true;
            }
        }
        return false;
    }

    public boolean hitBonusBlockFromBottom(Mario mario){
        if(customLevelElements.length == 0){
            return false;
        }
        int bonusBlockState = customLevelElements[0][0];
        // Convert custom element row into a normal collision rectangle.
        int[] bonusRect = {
                customLevelElements[0][1],
                customLevelElements[0][2],
                customLevelElements[0][3],
                customLevelElements[0][4]
        };
        int[] collidedBonusBlock = checkCollision(mario.x + mario.speedX, mario.y + mario.speedY, mario.getSize() / 2.0, bonusRect);
        if(collidedBonusBlock[0] != -1 && mario.y < collidedBonusBlock[2] && mario.speedY > 0 && bonusBlockState == 1){
            return true;
        }
        return false;
    }

    public void handleTeleport(Mario mario, boolean sPressed){
        if (portals.length < 4) {
            return;
        }

        double halfSize = mario.getSize() / 2.0;
        int[] upperPortalTop = portals[1];
        int[] lowerPortalTop = portals[3];

        if (portalCooldown) {
            if (!isCollidingWithAnyPortal(mario, halfSize)) {
                portalCooldown = false;
            }
            else {
                return;
            }
        }

        // Continue lower-portal entry animation frame-by-frame.
        if (mario.isTeleporting) {
            mario.x = lowerPortalTop[0];
            mario.speedX = 0.0;
            mario.speedY = 0.0;
            mario.y -= 2;

            if (mario.y + halfSize < lowerPortalTop[1] - lowerPortalTop[3]) {
                mario.x = upperPortalTop[0];
                mario.y = (int) (upperPortalTop[1] - upperPortalTop[3] - halfSize - 1);
                mario.speedY = -5.0;
                mario.isTeleporting = false;
                portalCooldown = true;
            }
            return;
        }

        boolean onLowerPortalCap = isStandingOnTopSurface(mario, lowerPortalTop, halfSize, 2.0);
        if (onLowerPortalCap) {
            mario.y = (int) Math.round(lowerPortalTop[1] + lowerPortalTop[3] + halfSize);
            if (mario.speedY < 0) {
                mario.speedY = 0.0;
            }
            if (sPressed) {
                mario.isTeleporting = true;
            }
            return;
        }

        boolean onUpperPortalCap = isStandingOnTopSurface(mario, upperPortalTop, halfSize, 2.0);
        if (onUpperPortalCap && mario.speedY <= 0) {
            mario.x = lowerPortalTop[0];
            mario.y = (int) Math.round(lowerPortalTop[1] + lowerPortalTop[3] + halfSize + 1);
            mario.speedY = 12.0;
            portalCooldown = true;
        }
    }

    private boolean isCollidingWithAnyPortal(Mario mario, double playerHalfSize) {
        for (int[] portal : portals) {
            if (checkCollision(mario.x, mario.y, playerHalfSize, portal)[0] != -1) {
                return true;
            }
        }
        return false;
    }

    private boolean isStandingOnTopSurface(Mario mario, int[] block, double playerHalfSize, double tolerance) {
        double blockTopY = block[1] + block[3];
        double playerBottomY = mario.y - playerHalfSize;
        boolean overlapX = Math.abs(mario.x - block[0]) <= (playerHalfSize + block[2] - 1);
        boolean nearTop = playerBottomY <= blockTopY + tolerance && playerBottomY >= blockTopY - 8;
        return overlapX && nearTop;
    }

    public boolean isAtExit(Mario mario){
        if(checkCollision(mario.x, mario.y, mario.getSize() /2.0, pipes[2])[0] != -1 && mario.x <= pipes[2][0] + pipes[2][2]){
            return true;
        }
        return false;
    }


    public void checkWorldBoundaries(Mario mario, int worldW, int worldH){
        double nextX = mario.x + mario.speedX;
        double nextY = mario.y + mario.speedY;
        if(nextX < mario.getSize() / 2.0){
            mario.x = mario.getSize() / 2;
        }
        else if(nextX > worldW - mario.getSize() / 2.0){
            mario.x = worldW - mario.getSize() / 2;
        }
        if(nextY < mario.getSize() / 2.0 ){
            mario.y = mario.getSize() / 2;
        }
        else if(nextY > worldH - mario.getSize() / 2.0){
            mario.y = worldH - mario.getSize() / 2;
        }
    }


    public int[] handleObstacleBoundaries(Mario mario){
        // Return format: [onGround, hitCeiling, hitLeftWall, hitRightWall].
        int onGround = 0;
        int hitCeiling = 0;
        int hitLeftWall = 0;
        int hitRightWall = 0;
        int tolerance = 5;

        for(int i = 0; i < obstacles.length; i++) {
            int[] collisionData = checkCollision(mario.x + mario.speedX, mario.y + mario.speedY, mario.getSize() / 2.0, obstacles[i]);
            int collisionOccur = collisionData[0];
            int obstacleX = collisionData[1];
            int obstacleY = collisionData[2];
            int obstacleHalfWidth = collisionData[3];
            int obstacleHalfHeight = collisionData[4];
            double xOverlap =  Math.min(mario.x + mario.speedX + mario.getSize() /2.0, obstacleX + obstacleHalfWidth) - Math.max(mario.x + mario.speedX - mario.getSize() / 2.0, obstacleX - obstacleHalfWidth);
            double yOverlap = Math.min(mario.y + mario.speedY + mario.getSize() / 2.0, obstacleY + obstacleHalfHeight) - Math.max(mario.y + mario.speedY - mario.getSize() / 2.0, obstacleY - obstacleHalfHeight);

            if(collisionOccur != -1){
                if((mario.x + mario.speedX + mario.getSize() / 2.0 >= obstacleX - obstacleHalfWidth && mario.x < obstacleX) && (obstacleY + obstacleHalfHeight > mario.y + mario.speedY - mario.getSize() / 2.0 && obstacleY  - obstacleHalfHeight < mario.y + mario.speedY + mario.getSize() / 2.0) && mario.speedX >= 0){
                    if(yOverlap >= tolerance){
                        hitRightWall = 1;
                    }
                }
                if((mario.x + mario.speedX - mario.getSize() / 2.0 <= obstacleX + obstacleHalfWidth &&  mario.x > obstacleX) && (obstacleY + obstacleHalfHeight > mario.y + mario.speedY - mario.getSize() / 2.0 && obstacleY  - obstacleHalfHeight < mario.y + mario.speedY + mario.getSize() / 2.0) && mario.speedX <= 0){
                    if(yOverlap >= tolerance){
                        hitLeftWall = 1;
                    }
                }
                if((mario.y + mario.speedY - mario.getSize() / 2.0 <= obstacleY + obstacleHalfHeight && mario.y > obstacleY) && (obstacleX + obstacleHalfWidth > mario.x + mario.speedX - mario.getSize() / 2.0 && obstacleX  - obstacleHalfWidth < mario.x + mario.speedX + mario.getSize() / 2.0) && mario.speedY <= 0){
                    if(xOverlap >= tolerance){
                        onGround = 1;
                    }
                }
                if((mario.y + mario.speedY + mario.getSize() / 2.0 >= obstacleY - obstacleHalfHeight && mario.y < obstacleY) && (obstacleX + obstacleHalfWidth > mario.x + mario.speedX - mario.getSize() / 2.0 && obstacleX  - obstacleHalfWidth < mario.x + mario.speedX + mario.getSize() / 2.0) && mario.speedY >= 0){
                    if(xOverlap >= tolerance){
                        hitCeiling = 1;
                    }
                }
            }
        }
        for(int i = 0; i < portals.length; i++) {
            int[] collisionData = checkCollision(mario.x + mario.speedX, mario.y + mario.speedY, mario.getSize() / 2.0, portals[i]);
            int collisionOccur = collisionData[0];
            int obstacleX = collisionData[1];
            int obstacleY = collisionData[2];
            int obstacleHalfWidth = collisionData[3];
            int obstacleHalfHeight = collisionData[4];
            double xOverlap = Math.min(mario.x + mario.speedX + mario.getSize() /2.0, obstacleX + obstacleHalfWidth) - Math.max(mario.x + mario.speedX - mario.getSize() / 2.0, obstacleX - obstacleHalfWidth);
            double yOverlap = Math.min(mario.y + mario.speedY + mario.getSize() / 2.0, obstacleY + obstacleHalfHeight) - Math.max(mario.y + mario.speedY - mario.getSize() / 2.0, obstacleY - obstacleHalfHeight);

            if (collisionOccur != -1) {
                if((mario.x + mario.speedX + mario.getSize() / 2.0 >= obstacleX - obstacleHalfWidth && mario.x < obstacleX) && (obstacleY + obstacleHalfHeight > mario.y + mario.speedY - mario.getSize() / 2.0 && obstacleY  - obstacleHalfHeight < mario.y + mario.speedY + mario.getSize() / 2.0) && mario.speedX >= 0){
                    if(yOverlap >= tolerance){
                        hitRightWall = 1;
                    }
                }
                if((mario.x + mario.speedX - mario.getSize() / 2.0 <= obstacleX + obstacleHalfWidth &&  mario.x > obstacleX) && (obstacleY + obstacleHalfHeight > mario.y + mario.speedY - mario.getSize() / 2.0 && obstacleY  - obstacleHalfHeight < mario.y + mario.speedY + mario.getSize() / 2.0) && mario.speedX <= 0){
                    if(yOverlap >= tolerance){
                        hitLeftWall = 1;
                    }
                }
                if((mario.y + mario.speedY - mario.getSize() / 2.0 <= obstacleY + obstacleHalfHeight && mario.y > obstacleY) && (obstacleX + obstacleHalfWidth > mario.x + mario.speedX - mario.getSize() / 2.0 && obstacleX  - obstacleHalfWidth < mario.x + mario.speedX + mario.getSize() / 2.0) && mario.speedY <= 0){
                    if(xOverlap >= tolerance){
                        onGround = 1;
                    }
                }
            }
        }
        for(int i = 0; i < pipes.length; i++) {
            int[] collisionData = checkCollision(mario.x + mario.speedX, mario.y + mario.speedY, mario.getSize() / 2.0, pipes[i]);
            int collisionOccur = collisionData[0];
            int obstacleX = collisionData[1];
            int obstacleY = collisionData[2];
            int obstacleHalfWidth = collisionData[3];
            int obstacleHalfHeight = collisionData[4];
            double xOverlap = Math.min(mario.x + mario.speedX + mario.getSize() /2.0, obstacleX + obstacleHalfWidth) - Math.max(mario.x + mario.speedX - mario.getSize() / 2.0, obstacleX - obstacleHalfWidth);
            double yOverlap = Math.min(mario.y + mario.speedY + mario.getSize() / 2.0, obstacleY + obstacleHalfHeight) - Math.max(mario.y + mario.speedY - mario.getSize() / 2.0, obstacleY - obstacleHalfHeight);

            if (collisionOccur != -1) {
                if (i == 0 || i == 1) {
                    if((mario.x + mario.speedX + mario.getSize() / 2.0 >= obstacleX - obstacleHalfWidth && mario.x < obstacleX) && (obstacleY + obstacleHalfHeight > mario.y + mario.speedY - mario.getSize() / 2.0 && obstacleY  - obstacleHalfHeight < mario.y + mario.speedY + mario.getSize() / 2.0) && mario.speedX >= 0){
                        if(yOverlap >= tolerance){
                            hitRightWall = 1;
                        }
                    }
                    if((mario.x + mario.speedX - mario.getSize() / 2.0 <= obstacleX + obstacleHalfWidth &&  mario.x > obstacleX) && (obstacleY + obstacleHalfHeight > mario.y + mario.speedY - mario.getSize() / 2.0 && obstacleY  - obstacleHalfHeight < mario.y + mario.speedY + mario.getSize() / 2.0) && mario.speedX <= 0){
                        if(yOverlap >= tolerance){
                            hitLeftWall = 1;
                        }
                    }
                }
                else {
                    if((mario.y + mario.speedY - mario.getSize() / 2.0 <= obstacleY + obstacleHalfHeight && mario.y > obstacleY) && (obstacleX + obstacleHalfWidth > mario.x + mario.speedX - mario.getSize() / 2.0 && obstacleX  - obstacleHalfWidth < mario.x + mario.speedX + mario.getSize() / 2.0) && mario.speedY <= 0){
                        if(xOverlap >= tolerance){
                            onGround = 1;
                        }
                    }
                }
            }
        }
        if(customLevelElements.length > 0){
            int[] bonusRect = {
                    customLevelElements[0][1],
                    customLevelElements[0][2],
                    customLevelElements[0][3],
                    customLevelElements[0][4]
            };
            int[] collidedBonusBlockData = checkCollision(mario.x + mario.speedX, mario.y + mario.speedY, mario.getSize() / 2.0, bonusRect);
            int bonusCollisionOccur = collidedBonusBlockData[0];
            int bonusObstacleX = collidedBonusBlockData[1];
            int bonusObstacleY = collidedBonusBlockData[2];
            int bonusObstacleHalfWidth = collidedBonusBlockData[3];
            int bonusObstacleHalfHeight = collidedBonusBlockData[4];
            double bonusXOverlap = Math.min(mario.x + mario.speedX + mario.getSize() /2.0, bonusObstacleX + bonusObstacleHalfWidth) - Math.max(mario.x + mario.speedX - mario.getSize() / 2.0, bonusObstacleX - bonusObstacleHalfWidth);
            double bonusYOverlap = Math.min(mario.y + mario.speedY + mario.getSize() / 2.0, bonusObstacleY + bonusObstacleHalfHeight) - Math.max(mario.y + mario.speedY - mario.getSize() / 2.0, bonusObstacleY - bonusObstacleHalfHeight);

            if(bonusCollisionOccur != -1){
                if((mario.x + mario.speedX + mario.getSize() / 2.0 >= bonusObstacleX - bonusObstacleHalfWidth && mario.x < bonusObstacleX) && (bonusObstacleY + bonusObstacleHalfHeight > mario.y + mario.speedY - mario.getSize() / 2.0 && bonusObstacleY  - bonusObstacleHalfHeight < mario.y + mario.speedY + mario.getSize() / 2.0) && mario.speedX >= 0){
                    if(bonusYOverlap >= tolerance){
                        hitRightWall = 1;
                    }
                }
                if((mario.x + mario.speedX - mario.getSize() / 2.0 <= bonusObstacleX + bonusObstacleHalfWidth &&  mario.x > bonusObstacleX) && (bonusObstacleY + bonusObstacleHalfHeight > mario.y + mario.speedY - mario.getSize() / 2.0 && bonusObstacleY  - bonusObstacleHalfHeight < mario.y + mario.speedY + mario.getSize() / 2.0) && mario.speedX <= 0){
                    if(bonusYOverlap >= tolerance){
                        hitLeftWall = 1;
                    }
                }
                if((mario.y + mario.speedY - mario.getSize() / 2.0 <= bonusObstacleY + bonusObstacleHalfHeight && mario.y > bonusObstacleY) && (bonusObstacleX + bonusObstacleHalfWidth > mario.x + mario.speedX - mario.getSize() / 2.0 && bonusObstacleX  - bonusObstacleHalfWidth < mario.x + mario.speedX + mario.getSize() / 2.0) && mario.speedY <= 0){
                    if(bonusXOverlap >= tolerance){
                        onGround = 1;
                    }
                }
                if((mario.y + mario.speedY + mario.getSize() / 2.0 >= bonusObstacleY - bonusObstacleHalfHeight && mario.y < bonusObstacleY) && (bonusObstacleX + bonusObstacleHalfWidth > mario.x + mario.speedX - mario.getSize() / 2.0 && bonusObstacleX  - bonusObstacleHalfWidth < mario.x + mario.speedX + mario.getSize() / 2.0) && mario.speedY >= 0){
                    if(bonusXOverlap >= tolerance){
                        hitCeiling = 1;
                    }
                }
            }
        }
        return new int[]{onGround, hitCeiling, hitLeftWall, hitRightWall};
    }

    private int[] checkCollision(double nextX, double nextY, double playerHalfSize, int[] anyObstacle){
        int obstacleX = anyObstacle[0];
        int obstacleY = anyObstacle[1];
        int obstacleHalfWidth = anyObstacle[2];
        int obstacleHalfHeight = anyObstacle[3];
        int collisionOccur = -1;

        double horizontalDistance = Math.abs(nextX - obstacleX);
        double verticalDistance = Math.abs(nextY - obstacleY);
        if(horizontalDistance <= playerHalfSize + obstacleHalfWidth && verticalDistance <= playerHalfSize + obstacleHalfHeight){
            collisionOccur = 1;
            return new int[] {collisionOccur, obstacleX, obstacleY, obstacleHalfWidth, obstacleHalfHeight};
        }

        return new int[] {collisionOccur, -1, -1, -1, -1};
    }
}
