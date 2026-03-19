package com.aditya.multithreading.deadlock;

/**
 * This code prevents deadlock using lock ordering.
 * Key Idea: All threads must acquire locks in the same order.
 *
 * Rule:
 * Always lockA → then lockB
 * Never: lockB → lockA
 * This eliminates circular waiting.
 *
 *Deadlock doesn't happens because both the threads follows the same order: lockA → lockB
 *
 */
public class DeadlockPrevention {
    private static final Object lockA = new Object();
    private static final Object lockB = new Object();

    public static void main(String[] args) {
        Thread thread1 = new Thread(() -> doWork());
        Thread thread2 = new Thread(() -> doWork());

        thread1.start();
        thread2.start();
    }

    private static void doWork() {
        synchronized (lockA) {
            System.out.println(Thread.currentThread().getName() + " acquired lockA");

            synchronized (lockB) {
                System.out.println(Thread.currentThread().getName() + " acquired lockB");
            }
        }
    }
}
