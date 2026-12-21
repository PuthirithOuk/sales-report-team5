
package edu.itc.salesreport.engine;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * A small blocking queue built with wait/notifyAll.
 * Guard: "items" is only used while holding the lock of "this".
 */
public final class BoundedBuffer<T> {

    private final Deque<T> items = new ArrayDeque<>();
    private final int capacity;

    public BoundedBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero"
            );
        }
        this.capacity = capacity;
    }

    public synchronized void put(T item) throws InterruptedException {

        // Wait while the buffer is full.
        while (items.size() == capacity) {
            wait();
        }

        // Add item to the end of the queue.
        items.addLast(item);

        // Notify waiting producers and consumers.
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {

        // Wait while the buffer is empty.
        while (items.isEmpty()) {
            wait();
        }

        // Remove the first item.
        T item = items.removeFirst();

        // Notify waiting producers and consumers.
        notifyAll();

        return item;
    }
}
