package com.aditya.multithreading.deadlock;

/**
 * Two threads acquire locks in opposite order, causing circular waiting.
 * Thread1 → lockA → waiting for lockB
 * Thread2 → lockB → waiting for lockA
 *
 * Neither thread can continue → program freezes.
 *
 * Step1: Thread1 acquires lockA
 * Step2: Thread2 acquires lockB
 * Step3: Thread1 waits for lockB
 * Step4: Thread2 waits for lockA
 *
 * Now:
 * Thread1 → waiting
 * Thread2 → waiting
 *
 *
 */
public class DeadlockExample {
    private static final Object lockA = new Object();
    private static final Object lockB = new Object();

    public static void main(String[] args) {

        // because only one thread can go into the synchronized block at a time.
        Thread thread1 = new Thread(() -> {
            synchronized (lockA) {
                System.out.println("Thread1 acquired lockA");

                /**
                 * Artificial delay to allow Thread2 to acquire lockB.
                 *
                 * Thread.sleep() is used:
                 * This increases the probability that:
                 * - Thread1 gets lockA
                 * - Thread2 gets lockB
                 * before attempting the second lock.
                 * Without sleep, deadlock might not always happen.
                 *
                 */
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ignored) {}

                // Thread1 now tries to acquire lockB.
                synchronized (lockB) {
                    System.out.println("Thread1 acquired lockB");
                }
            }
        });

        // Thread2 acquires lockB first.
        Thread thread2 = new Thread(() -> {
            synchronized (lockB) {
                System.out.println("Thread2 acquired lockB");

                try {
                    Thread.sleep(100);
                } catch (InterruptedException ignored) {}

//                Thread2 attempts to acquire lockA.
                synchronized (lockA) {
                    System.out.println("Thread2 acquired lockA");
                }
            }
        });

        thread1.start();
        thread2.start();

    }
}
