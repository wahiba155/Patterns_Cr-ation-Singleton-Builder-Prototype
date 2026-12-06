package net.enset.test;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;

public class ReferenceCopyTest {
    public static void main(String[] args) {
        BankAccount original = new BankAccount();
        original.setAccountId(1L);
        original.setBalance(10000);
        original.setCurrency("MAD");
        original.setType(AccountType.SAVING_ACCOUNT);
        original.setStatus(AccountStatus.CREATED);
        BankAccount reference = original;
        BankAccount manual = new BankAccount();
        manual.setAccountId(original.getAccountId());
        manual.setBalance(original.getBalance());
        manual.setCurrency(original.getCurrency());
        manual.setType(original.getType());
        manual.setStatus(original.getStatus());
        System.out.println("=== Affectation d'une reference et copie manuelle ===");
        System.out.println("Avant modification : " + original);
        original.setBalance(88888);
        System.out.println("Original apres modification : " + original);
        System.out.println("Reference affectee          : " + reference);
        System.out.println("Copie manuelle              : " + manual);
        System.out.println("original == reference : " + (original == reference));
        System.out.println("original == copie manuelle : " + (original == manual));
        if (original != reference || original == manual || reference.getBalance() != 88888
                || manual.getBalance() != 10000
                || !manual.getAccountId().equals(original.getAccountId())
                || !manual.getCurrency().equals(original.getCurrency())
                || manual.getType() != original.getType() || manual.getStatus() != original.getStatus()) {
            throw new AssertionError("Reference ou copie manuelle incorrecte");
        }
        System.out.println("OK : l'affectation partage l'objet ; la copie manuelle conserve son solde.");
    }
}
