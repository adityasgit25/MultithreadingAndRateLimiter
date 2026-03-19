package com.aditya.multithreading.customthreadpool;

/**
 * In this class:
 * - main thread writes isShutdown = true in shutdown()
 * - worker threads read isShutdown in run()
 *
 * This is exactly the kind of shared flag where volatile is appropriate.
 *
 *
 * Think of each worker like this:
 * start thread
 * loop forever
 *   if shutdown requested and no work left -> exit
 *   wait for next task
 *   run task
 *   if interrupted while waiting:
 *     if shutdown and no work left -> exit
 *     else keep going
 *
 */
public class Main {
    public static void main(String[] args) {
        CustomThreadPool threadPool = new CustomThreadPool(3);

        // If you tried to use i directly in the lambda, Java would reject it because variables captured by lambdas must be effectively final.
        for (int i = 1; i <= 10; i++) {
            int taskId = i;

            // submit add tasks to the queue.
            threadPool.submit(() -> {
                System.out.println(
                        Thread.currentThread().getName() + " is executing task " + taskId
                );

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        threadPool.shutdown();

    }
}
