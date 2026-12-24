final class House {
    final String id;
    final int size;
    int price;
    long order;
    long version = 1;
    boolean active = true;
    House next;

    House(String id, int price, int size, long order) {
        this.id = id;
        this.price = price;
        this.size = size;
        this.order = order;
    }
}
