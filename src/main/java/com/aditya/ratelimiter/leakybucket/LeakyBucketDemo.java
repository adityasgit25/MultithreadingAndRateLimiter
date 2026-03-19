package com.aditya.ratelimiter.leakybucket;

public class LeakyBucketDemo {
    public static void main(String[] args) throws InterruptedException {
        LeakyBucket lb = new LeakyBucket(5, 1.0);

        // simulate burst of 6 requests
        for (int i = 1; i <= 6; i++) {
            boolean ok = lb.tryAdd(1);
            System.out.println("Req " + i + " allowed=" + ok + " level=" + lb.getCurrentLevel());
        }

        // wait 3 seconds to leak 3 units
        Thread.sleep(3000);
        System.out.println("After 3s level=" + lb.getCurrentLevel());

        // now new requests
        for (int i = 7; i <= 10; i++) {
            boolean ok = lb.tryAdd(1);
            System.out.println("Req " + i + " allowed=" + ok + " level=" + lb.getCurrentLevel());
        }

    }
}
