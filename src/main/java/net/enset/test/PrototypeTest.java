package net.enset.test;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;
import net.enset.builder.BankDirector;

public class PrototypeTest {
    public static void main(String[] args) throws CloneNotSupportedException {
        BankAccount original = BankDirector.accountBuilder().accountId(1L).balance(10000)
                .currency("MAD").type(AccountType.SAVING_ACCOUNT).status(AccountStatus.CREATED).build();
        BankAccount clone = original.clone();
        System.out.println("=== Prototype : super.clone() ===");
        System.out.println("Original : " + original);
        System.out.println("Clone    : " + clone);
        System.out.println("original == clone : " + (original == clone));
        if (original == clone || !original.getAccountId().equals(clone.getAccountId())
                || original.getBalance() != clone.getBalance()
                || !original.getCurrency().equals(clone.getCurrency())
                || original.getType() != clone.getType() || original.getStatus() != clone.getStatus()) {
            throw new AssertionError("Clone non identique ou reference partagee");
        }
        original.setBalance(88888);
        System.out.println("Apres modification du solde original :");
        System.out.println("Original : " + original);
        System.out.println("Clone    : " + clone);
        if (clone.getBalance() != 10000 || original.getBalance() != 88888) {
            throw new AssertionError("Le clone doit conserver son solde");
        }
        original.setAccountId(2L);
        original.setCurrency("USD");
        if (clone.getAccountId() != 1L || !"MAD".equals(clone.getCurrency())) {
            throw new AssertionError("Reaffectation Long/String non independante");
        }
        System.out.println("OK : objets distincts ; solde, identifiant Long et devise String independants.");
    }
}
