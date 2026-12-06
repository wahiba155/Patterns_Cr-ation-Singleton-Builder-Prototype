package net.enset.test;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;

public class BankAccountTest {
    public static void main(String[] args) {
        BankAccount first = new BankAccount();
        first.setAccountId(1L);
        first.setBalance(10000);
        first.setCurrency("MAD");
        first.setType(AccountType.CURRENT_ACCOUNT);
        first.setStatus(AccountStatus.CREATED);
        BankAccount second = new BankAccount(2L, 25000, "USD",
                AccountType.SAVING_ACCOUNT, AccountStatus.ACTIVATED);
        System.out.println("=== Modele bancaire : setters et constructeur ===");
        System.out.println(first);
        System.out.println(second);
        if (first.getAccountId() != 1L || first.getBalance() != 10000
                || !"MAD".equals(first.getCurrency())
                || first.getType() != AccountType.CURRENT_ACCOUNT
                || first.getStatus() != AccountStatus.CREATED
                || second.getAccountId() != 2L || second.getBalance() != 25000
                || !"USD".equals(second.getCurrency())
                || second.getType() != AccountType.SAVING_ACCOUNT
                || second.getStatus() != AccountStatus.ACTIVATED) {
            throw new AssertionError("Attributs incorrects");
        }
        System.out.println("OK : les deux comptes sont correctement initialises.");
    }
}
