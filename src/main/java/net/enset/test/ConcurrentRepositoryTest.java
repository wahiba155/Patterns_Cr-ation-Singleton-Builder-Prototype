package net.enset.test;

import net.enset.model.BankAccount;
import net.enset.repository.AccountRepositoryImpl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

public class ConcurrentRepositoryTest {
    public static void main(String[] args) throws InterruptedException {
        boolean observe = args.length > 0 && "observe".equals(args[0]);
        // L'instance est obtenue avant start() pour isoler la concurrence sur les donnees.
        AccountRepositoryImpl repository = AccountRepositoryImpl.getInstance();
        Thread[] threads = new Thread[10];
        Throwable[] errors = new Throwable[10];
        System.out.println("=== Dix threads, dix comptes chacun ; attendu : 100 ===");
        for (int i = 0; i < threads.length; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    repository.populateData();
                } catch (Throwable e) {
                    errors[index] = e;
                }
            }, "Compte-" + (i + 1));
        }
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        for (Throwable error : errors) {
            if (error != null) {
                throw new AssertionError("Erreur dans un thread", error);
            }
        }
        List<BankAccount> accounts = repository.findAll();
        Set<Long> ids = accounts.stream().map(BankAccount::getAccountId).collect(Collectors.toSet());
        Set<Long> expected = LongStream.rangeClosed(1, 100).boxed().collect(Collectors.toSet());
        long counter = repository.getAccountsCount();
        int size = repository.getStoredAccountsCount();
        System.out.println("Apres join() : compteur=" + counter + ", taille HashMap=" + size);
        System.out.println("Comptes parcourus=" + accounts.size() + ", identifiants uniques=" + ids.size());
        boolean correct = counter == 100 && size == 100 && accounts.size() == 100 && ids.equals(expected);
        if (correct) {
            System.out.println("OK : 100 comptes, identifiants uniques de 1 a 100, compteur coherent.");
        } else {
            System.out.println("ANOMALIE : le resultat differe des 100 comptes attendus.");
            if (!observe) {
                throw new AssertionError("Acces concurrent incorrect");
            }
        }
    }
}
