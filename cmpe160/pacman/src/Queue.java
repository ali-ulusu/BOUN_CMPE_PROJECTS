// Name: Ali ULUSU
// ID: 2024400312

public class Queue<T> {
    // Backing array for circular queue.
    private Object[] list;
    // Index of the current head element.
    private int head;
    // Index where the next element will be inserted.
    private int tail;
    // Number of elements stored.
    private int count;

    // Create an empty queue with initial capacity.
    public Queue() {
        list = new Object[16];
        head = 0;
        tail = 0;
        count = 0;
    }

    // Check if the queue has no elements.
    public boolean isEmpty() {
        return count == 0;
    }

    // Return the number of elements in the queue.
    public int size() {
        return count;
    }

    // Add an item to the tail of the queue.
    public void enqueue(T item) {
        if (count == list.length) {
            resize();
        }
        list[tail] = item;
        tail = (tail + 1) % list.length;
        count++;
    }

    // Remove and return the head item from the queue.
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }
        T item = (T) list[head];
        list[head] = null;
        head = (head + 1) % list.length;
        count--;
        return item;
    }

    // resize method Doubles the backing array size while preserving order.
    private void resize() {
        Object[] newList = new Object[list.length * 2];
        for (int i = 0; i < count; i++) {
            newList[i] = list[(head + i) % list.length];
        }
        list = newList;
        head = 0;
        tail = count;
    }
}
