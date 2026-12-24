final class AVLNode {
    House house;
    AVLNode left;
    AVLNode right;
    int height = 1;

    AVLNode(House house) {
        this.house = house;
    }
}
