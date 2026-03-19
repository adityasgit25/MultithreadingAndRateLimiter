package com.aditya.multithreading.printabc;

public class PrintABC {

    private static final Object lock = new Object();
    private static int state =0;
    private static final int TIMES = 10;

    public static void main(String[] args) {

        Thread A = new Thread(new Printer("A", 0));
        Thread B = new Thread(new Printer("B", 1));
        Thread C = new Thread(new Printer("C", 2));

        A.start();
        B.start();
        C.start();
    }

    static class Printer implements Runnable {

        private final String letter;
        private final int targetState;

        Printer(String letter, int targetState) {
            this.letter = letter;
            this.targetState = targetState;
        }

        @Override
        public void run() {

            for (int i = 0; i < TIMES; i++) {

                synchronized (lock) {
                    while (state%3 != targetState) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }

                    System.out.print(letter + " ");
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }

                    state++;

                    lock.notifyAll();
                }
            }
        }
    }
}
