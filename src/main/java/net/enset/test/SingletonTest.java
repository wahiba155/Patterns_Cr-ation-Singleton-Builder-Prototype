package net.enset.test;

import net.enset.model.BankAccount;
import net.enset.repository.AccountRepositoryImpl;

public class SingletonTest {
    public static void main(String[] args) throws ClassNotFoundException {
        Class.forName("net.enset.repository.AccountRepositoryImpl");
        System.out.println("Classe chargee ; premier appel a getInstance() a suivre.");
        System.out.println("=== Recuperation de trois references ===");
        AccountRepositoryImpl first = AccountRepositoryImpl.getInstance();
        AccountRepositoryImpl second = AccountRepositoryImpl.getInstance();
        AccountRepositoryImpl third = AccountRepositoryImpl.getInstance();
        System.out.println("premier == deuxieme : " + (first == second));
        System.out.println("deuxieme == troisieme : " + (second == third));
        first.populateData();
        System.out.println("Tailles partagees : " + first.findAll().size() + ", "
                + second.findAll().size() + ", " + third.findAll().size());
        BankAccount saved = second.save(new BankAccount());
        System.out.println("Ajout par la deuxieme reference, id = " + saved.getAccountId());
        System.out.println("Compte retrouve par la troisieme : " + third.findById(saved.getAccountId()).isPresent());
        if (first != second || second != third || first.findAll().size() != 11
                || third.findById(saved.getAccountId()).orElseThrow() != saved) {
            throw new AssertionError("Instance ou donnees non partagees");
        }
        System.out.println("OK : instance unique, meme collection et une seule instanciation.");
    }
}
