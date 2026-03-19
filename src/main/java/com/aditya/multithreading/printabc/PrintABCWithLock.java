package com.aditya.multithreading.printabc;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Using ReentrantLock + Condition
 * Actually this is clean for multi-thread coordination.
 * Condition is a waiting queue for threads.
 *
 * In the multithreaded environment, you require both state and condition.
 *
 * “reentrant” means the same thread can acquire it again if needed
 *
 *The ordering is controlled using
 * - ReentrantLock
 * - Condition
 * - a shared integer variable state
 *
 *
 * Important behaviour of await()
 * - await() puts the thread to sleep on its condition queue
 * - it releases the lock while waiting
 * - that allows another thread to acquire the lock and make progress
 * - when signaled, it wakes up and tries to acquire the lock again
 * - once it reacquires the lock, it continues after await()
 *
 *
 * Condition
 * - a wait/signal mechanism used with a Lock
 * - similar in purpose to wait() / notify() with synchronized
 *
 * Critical Section: The part of code that accesses shared state and must not be run by multiple
 * threads simultaneously.
 */
public class PrintABCWithLock {

    private static Lock lock = new ReentrantLock();

    // understand this lock and condA more properly
    /**
     * A Condition is like a waiting room attached to a particular lock.
     * Meaning:
     * CondA is where the A thread waits.
     * CondB is where the B thread waits.
     * CondC is where the C thread waits.
     *
     * await() and signal() on a Condition must happen while holding the same lock.
     * So these conditions are tied to Lock.
     *
     */
    private static Condition condA = lock.newCondition(); // creates a Condition object tied to that lock.
    private static Condition condB = lock.newCondition();
    private static Condition condC = lock.newCondition();

    private static int state=0;
    private static final int TIMES = 10;

    /**
     * print("A", 0, condA, condB)
     *
     * - print "A"
     * - wait until state%3 == 0
     * - If not its turn, wait on condA
     * - after printing, wake up thread B using condB
     *
     */
    public static void main(String[] args) {
        new Thread(() -> print("A", 0, condA, condB)).start();
        new Thread(() -> print("B", 1, condB, condC)).start();
        new Thread(() -> print("C", 2, condC, condA)).start();

    }

    static void print(String letter, int targetState, Condition current, Condition next) {

        for (int i = 0; i < TIMES; i++) {
            lock.lock();

            try {

                /**
                 * Why while, not if:
                 * - after waking up, the thread must re-check the condition
                 * - another thread may have run before it reacquired the lock
                 * - spurious wakeups are possible meaning the thread may wake up automatically without telling it as well, So the wakeup happens spuriously (unexpectedly).
                 * - Java allows this because underlying OS thread implementations may occasionally wake threads without a clear signal.
                 */
                while (state%3 != targetState) {
                    current.await();
                }

                System.out.print(letter + " ");

                // adding this sleep just for the understanding purpose.
                Thread.sleep(300); // its still inside the lock, it does not release the lock.

                state++;

                // not used signalAll because we only want the next one, not all the threads, that's why just used signal.
                next.signal();

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        }
    }
}
