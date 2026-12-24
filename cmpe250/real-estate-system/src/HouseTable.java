final class HouseTable {
    private House[] buckets = new House[16];
    private int count;

    House get(String id) {
        int index = Hashing.index(id, buckets.length);
        for (House house = buckets[index]; house != null; house = house.next) {
            if (house.id.equals(id)) {
                return house;
            }
        }
        return null;
    }

    // retired ids stay in the table after a sale or removal
    void add(House house) {
        if (count >= buckets.length * 3 / 4) {
            grow();
        }
        int index = Hashing.index(house.id, buckets.length);
        house.next = buckets[index];
        buckets[index] = house;
        count++;
    }

    private void grow() {
        House[] larger = new House[buckets.length * 2];
        for (int i = 0; i < buckets.length; i++) {
            House house = buckets[i];
            while (house != null) {
                House next = house.next;
                int index = Hashing.index(house.id, larger.length);
                house.next = larger[index];
                larger[index] = house;
                house = next;
            }
        }
        buckets = larger;
    }
}
