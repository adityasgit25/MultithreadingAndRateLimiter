package com.aditya.multithreading.blockingqueue;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Explain the whole flow of the program, how all its happening.
 *
 * after starting both the threads, main thread has nothing else to do, so main() finishes quickly.
 * main is not continuously doing work simultaneously like producer/consumer.
 * It starts the other 2 threads, then it ends.
 * The JVM keeps running because the producer and consumer threads are still alive.
 *
 * after producer finishes producing 10 items, that thread ends. The consumer thread does not end because of while(true),
 * so it keeps waiting on queue.take() forever once the queue becomes empty.
 *
 * both the threads communicate through the queue.
 *
 * put() → waits if queue is full
 * take() → waits if queue is empty
 *
 * BlockingQueue handles synchronization on its own internally.
 */
public class BlockingQueueExample {
    public static void main(String[] args) {

        // ArrayBlockingQueue is used for the strict bounded queue, as the capacity is mandatory.
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(5);

        // the same queue has been passed.
        Thread producer = new Thread(new Producer(queue));
        Thread consumer = new Thread(new Consumer(queue));

        // both run concurrently
        producer.start(); // start() creates a thread and run the run() method.
        consumer.start();
    }
}
