package com.aditya.multithreading.waitnotify;

import java.util.LinkedList;
import java.util.Queue;

/**
 * So actually we are manually creating a queue.
 *
 * synchronised means only one thread at a time can execute that method on the same SharedBuffer object.
 * Without synchronized, one thread could modify the queue while another is reading/modifying it at the same time.
 * synchronized protects shared data and gives the lock needed for wait/notify.
 *
 * wait() pauses a thread and releases the lock
 *
 * notifyAll() wakes all waiting threads on that object
 * notify() wakes one waiting thread
 *
 * in producer-consumer code, notifyAll() is usually safer than notify()
 *
 *
 * So basically notify/notifyAll works with the wait!
 */
public class SharedBuffer {

    private Queue<Integer> queue = new LinkedList<>();
    private int capacity = 5;


    /**
     * This is shorthand for this
     * public void produce(int value) {
     *     synchronized (this) {
     *         ...
     *     }
     * }
     * It is using "this" for the synchronised, it has to be synchronised on some object.
     * Basically it needs something to be synchronised on.
     * But using separate object for the synchronization is better approach, because other unrelated synchronized methods on this won’t interfere
     *
     * and it calls this.wait(), this.notify() or this.notifyAll() internally.
     */
    public synchronized void produce(int value) throws InterruptedException {
        while (queue.size() == capacity) {
            wait();
        }

        queue.add(value);
        System.out.println("Produced: " + value);

        notifyAll(); // what does notifyAll do? difference between notify and notifyAll
    }

    // returns the value that has to be consumed.
    public synchronized int consume() throws InterruptedException {
        while(queue.isEmpty()) {
            wait();
        }

        int value = queue.poll();
        System.out.println("Consumed: " + value);

        notifyAll();
        return value;
    }

}
