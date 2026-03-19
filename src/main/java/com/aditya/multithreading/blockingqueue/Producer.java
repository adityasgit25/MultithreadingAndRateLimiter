package com.aditya.multithreading.blockingqueue;

import java.util.concurrent.BlockingQueue;

/**
 * Because the consumer sleeps longer than the producer, production is faster than consumption, so the queue can fill up.
 * Runnable basically lets you run the logic in the run() method via start() method.
 */
public class Producer implements Runnable{

    private BlockingQueue<Integer> queue;

    public Producer(BlockingQueue<Integer> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            for (int i=1; i<=10; i++) {
                queue.put(i); // puts the element in the queue.
                System.out.println("Produced: " + i);
                Thread.sleep(500); // sleep is all for simulating the queue behavior.
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
