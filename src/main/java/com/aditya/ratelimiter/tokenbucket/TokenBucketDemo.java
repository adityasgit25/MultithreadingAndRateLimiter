package com.aditya.ratelimiter.tokenbucket;

public class TokenBucketDemo {
    public static void main(String[] args) throws InterruptedException {
        TokenBucket tb = new TokenBucket(5, 2.0);

        // rapidly try 8 requests
        for (int i = 0; i <= 8; i++) {
            boolean ok = tb.tryConsume(1);
            System.out.println("Req " + i + " allowed=" + ok + " tokensLeft=" + tb.getAvailableTokens());
            Thread.sleep(200); // why thread.sleep here?
        }
    }
}
