package com.shopsphere.order.controller;


import java.util.concurrent.*;

public class CallableDemo {

    public static void main(String[] args)
            throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        Callable<Integer> task = () -> {
            System.out.println(
                    "Calculating on: "
                            + Thread.currentThread().getName()
            );

            Thread.sleep(2000);

            return 1000 + 2000;
        };

        Future<Integer> future = executor.submit(task);

        System.out.println("Task submitted");

        // Wait for the result
        Integer result = future.get();

        System.out.println("Result: " + result);

        executor.shutdown();
    }
}
