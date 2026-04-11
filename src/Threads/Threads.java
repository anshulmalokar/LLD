package Threads;

import javax.xml.crypto.dsig.CanonicalizationMethod;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantReadWriteLock;

class BankingSystem{
    private double balance = 1000;
    private final ReentrantReadWriteLock reentrantReadWriteLock = new ReentrantReadWriteLock();

    public void getBalance(String user){
        try{
            reentrantReadWriteLock.readLock().lock();
            System.out.println(user + " checking balance " );
            Thread.sleep(2000);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }finally {
            reentrantReadWriteLock.readLock().unlock();
        }
    }

    public void addAmout(String user, double amount){
        try{
            reentrantReadWriteLock.writeLock().lock();
            System.out.println(user + " adding balance ");
            Thread.sleep(2000);
            balance += amount;
            System.out.println("user "+ " updated balance " + amount);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }finally {
            reentrantReadWriteLock.writeLock().unlock();
        }
    }
}

class ProducerAndConsumer{
    private Queue<Integer> queue = new ArrayDeque<>();
    private int capacity = 1;

    private AtomicInteger integer = new AtomicInteger(0);

    public void produce(){
        try{
            synchronized (this){
                while (true){
                    if(queue.size() == capacity){
                        System.out.println(Thread.currentThread().getName() + " waiting " + " size full ");
                        this.wait();
                    }
                    this.queue.add(integer.incrementAndGet());
                    System.out.println(Thread.currentThread().getName() + " added item " + integer.get());
                    this.notifyAll();
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void consume(){
        try{
            synchronized (this){
                while (true){
                    if(queue.isEmpty()){
                        System.out.println(Thread.currentThread().getName() + " waiting " + " queue empty ");
                        this.wait();
                    }
                    int polled = queue.poll();
                    System.out.println(Thread.currentThread().getName() + " consumed " + polled);
                    this.notifyAll();
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}

class WaitAndNotify{
    private Object lock = new Object();
    private boolean isConditionMet = false;
    public void waitFunction(){
        synchronized (lock){
            try{
                System.out.println(Thread.currentThread().getName() + " started ");
                while (!isConditionMet){
                    System.out.println(Thread.currentThread().getName() + " paused ");
                    lock.wait();
                }
                System.out.println(Thread.currentThread().getName() + " restarted ");
            }catch (Exception e){
                System.out.println(Thread.currentThread().getName() + " interrpted ");
            }
        }
    }
    public void notifyAllFun(){
        synchronized (lock){
            this.isConditionMet = true;
            System.out.println(Thread.currentThread().getName() + " called notifyall ");
            this.lock.notifyAll();
        }
    }
}

class Solution{
    public static void main(String[] args) throws InterruptedException {
        BankingSystem bankingSystem = new BankingSystem();

        CompletableFuture<Integer> completableFuture = CompletableFuture.supplyAsync(() -> {
            try{
                Thread.sleep(2000);
            }catch (Exception e){

            }
           return 1;
        }).thenApply((i) -> {
            System.out.println(i);
            return 0;
        });

        ExecutorService executorService = Executors.newFixedThreadPool(5);
        executorService.submit(() -> bankingSystem.getBalance("User1"));
        executorService.submit(() -> bankingSystem.getBalance("User2"));
        executorService.submit(() -> bankingSystem.addAmout("User1", 1000));
        executorService.submit(() -> bankingSystem.getBalance("User3"));
        executorService.submit(() -> bankingSystem.getBalance("User4"));
        executorService.shutdown();
    }
}


//{
//ProducerAndConsumer consumer = new ProducerAndConsumer();
//
//Thread producerThread = new Thread(() -> {
//    try{
//        consumer.produce();
//    }catch (Exception e){
//
//    }
//}, "Producer");
//
//Thread consumerThread = new Thread(() -> {
//    consumer.consume();
//}, "Consumer");
//
//Thread consumerThread2 = new Thread(() -> {
//    consumer.consume();
//}, "Consumer2");
//
//
//        producerThread.start();
//        Thread.sleep(2000);
//        consumerThread.start();
//        consumerThread2.start();
//
//        try{
//                producerThread.join();
//            consumerThread.join();
//            consumerThread.join();
//        }catch (Exception e ){
//
//        }
//        }