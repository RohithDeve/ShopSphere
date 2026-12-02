package com.shopsphere.order.controller;

public class ThreadDemo {

    public static void main(String[] args) {

        Runnable task = () -> {
            System.out.println(
                    "Task executed by: "
                            + Thread.currentThread().getName()
            );
        };

        Thread thread1 = new Thread(task);
        Thread thread2 = new Thread(task);

        thread1.start();
        thread2.start();

        System.out.println("Main thread completed");
    }
}

