package com.hmdp.utils;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RedisIdWorkerTest {

    @Autowired
    private RedisIdWorker redisIdWorker;

    private final ExecutorService es = Executors.newFixedThreadPool(500);

    @Test
    public void testDate() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(300);

        Runnable task = () -> {
            for (int i = 0; i < 100; i++) {
                long id = redisIdWorker.nextId("order");
                System.out.println("id = " + id);
            }
            latch.countDown();
        };

        long begin = System.currentTimeMillis();
        for (int i = 0; i < 300; i++) {
            es.submit(task);
        }

        latch.await();

        long end = System.currentTimeMillis();
        System.out.println("time = " + (end - begin));
        es.shutdown();   // 关掉线程池，否则 500 个非守护线程会让 JVM 不退出
    }

    @Test
    public void testIdByte64() {
        long order = redisIdWorker.nextId("order");
        System.out.println("order = " + order);

        long decimal = order; // 十进制数
        String binary = ""; // 存储二进制字符串
        while (decimal != 0) {
            // 把余数放在前面
            binary = decimal % 2 + binary;
            // 把商作为新的被除数
            decimal = decimal / 2;
        }
        System.out.println("binary = " + binary);
    }
}