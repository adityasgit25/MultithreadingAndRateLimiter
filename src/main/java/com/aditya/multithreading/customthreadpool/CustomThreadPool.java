package com.aditya.multithreading.customthreadpool;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * So basically we are implementing ThreadPool here and its methods.
 *
 * taskQueue is the shared inbox of work.
 * workers stores the actual threads that will do the work, because we have extended that to the Thread class.
 *
 * volatile:
 * with volatile, one worker(thread) write thread as isShutdown = true, other threads will see that updated value promptly.
 * the JVM should not cache the variable in a way that lets worker threads keep seeing the stale false
 *
 * - without volatile, one worker might keep looping and not notice shutdown quickly.
 *
 *  BlockingQueue<Runnable> means: "this queue stores units of work that can be executed later."
 * Runnable is that contract, because every Runnable has:
 * void run()
 *
 * If the queue were something else, like BlockingQueue<String> or BlockingQueue<MyTask>, the worker would need extra
 * knowledge about how to execute that object. With Runnable, any task that implements run() can be submitted.
 *
 * Example:
 * threadPool.submit(() -> System.out.println("Hello"));
 * threadPool.submit(() -> doCalculation());
 * threadPool.submit(() -> sendEmail());
 * All of these are different tasks, but they all fit into the queue because they are Runnable.
 * Why not Thread? Because the pool is managing the threads already. The queue should contain work, not threads. A thread pool reuses a small number of worker threads to run many Runnable tasks.
 * So the design is:
 * - Worker threads are the executors
 * - Runnable objects are the jobs
 *
 *
 * These all are out personal design not the java one!!!!
 * Real Java thread pools often use Callable and Future instead of only Runnable.
 *
 */
public class CustomThreadPool {
    private final BlockingQueue<Runnable> taskQueue;
    private final List<Worker> workers;
    private volatile boolean isShutdown = false; // what does this volatile do?

    public CustomThreadPool(int poolSize) {
        this.taskQueue = new LinkedBlockingDeque<>(); // why took LinkedBlockingQueue only?
        this.workers = new ArrayList<>();

        for (int i=0; i<poolSize; i++) {
            Worker worker = new Worker("worker-" + (i+1));
            workers.add(worker);
            worker.start();
        }
    }

    // this adds task to the queue.
    public void submit(Runnable task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }

        if (isShutdown) {
            throw new IllegalStateException("TheadPool is shutdown");
        }

        taskQueue.offer(task);
    }

    /**
     * By shutting down, no new tasks should be accepted.
     *
     * worker.interrupt() does not forcibly kill the thread.
     *
     * It does one of two things:
     * - if the thread is blocked in an interruptible method like sleep(), wait(), or BlockingQueue.take(), that method throws InterruptedException
     * - otherwise, it sets the thread’s interrupted status flag
     *  So interrupt is a cooperative stop signal, not a hard stop.
     * In your worker loop, this matters because take() is interruptible:
     * - if worker is idle and blocked on take(), interrupt wakes it up via InterruptedException
     * - then your catch block checks whether shutdown + empty queue means exit
     *
     *
     * This shutdown() interrupts all workers, including ones currently executing tasks.
     *
     * Standard Java executors separate:
     * - shutdown() = stop accepting new tasks, let running tasks continue
     * - shutdownNow() = attempt interruption
     */
    public void shutdown() {
        isShutdown = true;

        for (Worker worker: workers) {
            worker.interrupt();
        }
    }

    private class Worker extends Thread {

        public Worker(String name) {
            super(name);
        }

        @Override
        public void run() {
            while (true) {
                try {

                    // So this is closer to a graceful shutdown than an immediate shutdown.
                    if (isShutdown && taskQueue.isEmpty()) {
                        break;
                    }

                    Runnable task = taskQueue.take();
                    task.run();

                } catch (InterruptedException e) {
                    if (isShutdown && taskQueue.isEmpty()) {
                        break;
                    }
                } catch (Exception e) {
                    System.out.println(getName() + " encountered error: " + e.getMessage());
                }
            }
        }
    }

}
