package com.aditya.multithreading.alternativeprint;

public class Print1To100Alternate {

    // this is the object on which we do synchronization.
    private static final Object monitor = new Object();

    private static int counter = 1;
    private static final int LIMIT = 100;

    public static void main(String[] args) {
        Thread oddThread = new Thread(new NumberPrinter(true), "Odd");
        Thread evenThread = new Thread(new NumberPrinter(false), "Even");

        oddThread.start();
        evenThread.start();
    }

    static class NumberPrinter implements Runnable {
        private final boolean isOddThread;

        NumberPrinter(boolean isOddThread) {
            this.isOddThread = isOddThread;
        }

        @Override
        public void run() {
            while (true) {
                synchronized (monitor) {
                    while (counter <= LIMIT && (counter%2 == 1) != isOddThread) {
                        try {
                            monitor.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    if (counter > LIMIT) {
                        monitor.notifyAll();
                        return;
                    }

                    System.out.println(Thread.currentThread().getName() + " -> " + counter);

                    // just for watching and feeling this thing.
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    counter++;
                    monitor.notifyAll();
                }
            }
        }
    }
}
