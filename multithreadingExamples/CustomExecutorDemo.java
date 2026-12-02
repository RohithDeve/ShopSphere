package com.shopsphere.order.controller;

import java.util.concurrent.*;

public class CustomExecutorDemo {

    public static void main(String[] args)
            throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        try {
            CompletableFuture<String> productTask =
                    CompletableFuture.supplyAsync(() -> {
                        System.out.println(
                                "Product task: "
                                        + Thread.currentThread().getName()
                        );
                        return "Gaming Laptop";
                    }, executor);

            CompletableFuture<String> deliveryTask =
                    CompletableFuture.supplyAsync(() -> {
                        System.out.println(
                                "Delivery task: "
                                        + Thread.currentThread().getName()
                        );
                        return "Delivery in 3 days";
                    }, executor);

            CompletableFuture<String> result =
                    productTask.thenCombine(
                            deliveryTask,
                            (product, delivery) ->
                                    product + " - " + delivery
                    );

            System.out.println(result.get());

        } finally {
            executor.shutdown();
        }
    }
}
