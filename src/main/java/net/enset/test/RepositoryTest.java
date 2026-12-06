package net.enset.test;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;
import net.enset.repository.AccountRepositoryImpl;

import java.util.List;

public class RepositoryTest {
    public static void main(String[] args) {
        AccountRepositoryImpl repository = AccountRepositoryImpl.getInstance();
        repository.populateData();
        List<BankAccount> accounts = repository.findAll();
        System.out.println("=== Dix comptes generes par populateData() ===");
        accounts.forEach(System.out::println);
        if (accounts.size() != 10 || repository.getAccountsCount() != 10) {
            throw new AssertionError("Dix comptes attendus");
        }
        for (long id = 1; id <= 10; id++) {
            BankAccount account = repository.findById(id).orElseThrow();
            if (account.getAccountId() != id || account.getBalance() < 10000
                    || account.getBalance() >= 20000
                    || !("MAD".equals(account.getCurrency()) || "USD".equals(account.getCurrency()))
                    || account.getType() == null || account.getStatus() == null) {
                throw new AssertionError("Donnees incorrectes pour le compte " + id);
            }
        }
        System.out.println("OK : 10 comptes, identifiants auto-incrementes de 1 a 10.");
        System.out.println("findById(1) : " + repository.findById(1L).orElse(null));
        System.out.println("findById(999) : " + repository.findById(999L));
        if (repository.findById(999L).isPresent()) {
            throw new AssertionError("Optional vide attendu");
        }
        BankAccount replacement = new BankAccount(1L, 88888, "MAD",
                AccountType.CURRENT_ACCOUNT, AccountStatus.ACTIVATED);
        if (repository.update(replacement) != replacement
                || repository.findById(1L).orElseThrow().getBalance() != 88888) {
            throw new AssertionError("Echec update");
        }
        System.out.println("OK : update(1), nouveau solde = 88888.");
        repository.deleteById(1L);
        if (repository.findById(1L).isPresent() || repository.findAll().size() != 9) {
            throw new AssertionError("Echec deleteById");
        }
        System.out.println("OK : deleteById(1), 9 comptes restants ; compteur = " + repository.getAccountsCount());
        BankAccount saved = repository.save(new BankAccount());
        if (saved.getAccountId() != 11L || repository.findById(11L).orElseThrow() != saved) {
            throw new AssertionError("Echec save ou reutilisation incorrecte d'un identifiant");
        }
        System.out.println("OK : save attribue 11 apres suppression, sans reutiliser 1.");
    }
}
