package net.enset.test;

import net.enset.repository.AccountRepositoryImpl;

public class ThreadSafeSingletonTest {
    public static void main(String[] args) throws InterruptedException {
        Thread[] threads = new Thread[10];
        AccountRepositoryImpl[] references = new AccountRepositoryImpl[10];
        Throwable[] errors = new Throwable[10];
        System.out.println("=== Premier appel a getInstance() depuis dix threads ===");
        for (int i = 0; i < threads.length; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    references[index] = AccountRepositoryImpl.getInstance();
                } catch (Throwable e) {
                    errors[index] = e;
                }
            }, "Singleton-" + (i + 1));
        }
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        for (int i = 0; i < references.length; i++) {
            if (errors[i] != null) {
                throw new AssertionError("Erreur de creation du Singleton", errors[i]);
            }
            boolean same = references[i] != null && references[i] == references[0];
            System.out.println(threads[i].getName() + " == premiere reference : " + same);
            if (!same) {
                throw new AssertionError("Plusieurs instances du Singleton");
            }
        }
        System.out.println("OK : dix references identiques, Lazy Singleton thread-safe.");
    }
}
