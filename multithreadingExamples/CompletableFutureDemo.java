package com.shopsphere.order.controller;


import java.util.concurrent.CompletableFuture;

public class CompletableFutureDemo {

    public static void main(String[] args)
            throws Exception {

        CompletableFuture<String> productTask =
                CompletableFuture.supplyAsync(() -> {
                    System.out.println(
                            "Fetching product on: "
                                    + Thread.currentThread().getName()
                    );
                    return "Gaming Laptop";
                });

        CompletableFuture<String> deliveryTask =
                CompletableFuture.supplyAsync(() -> {
                    System.out.println(
                            "Fetching delivery on: "
                                    + Thread.currentThread().getName()
                    );
                    return "Delivery in 3 days";
                });

        CompletableFuture<String> combinedResult =
                productTask.thenCombine(
                        deliveryTask,
                        (product, delivery) ->
                                product + " - " + delivery
                );

        System.out.println(combinedResult.get());
    }
}
