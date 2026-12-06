package net.enset.test;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;
import net.enset.repository.AccountRepositoryImpl;
import net.enset.util.JsonSerializer;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class SearchTest {
    public static void main(String[] args) {
        AccountRepositoryImpl repository = AccountRepositoryImpl.getInstance();
        repository.populateData();
        List<BankAccount> all = repository.findAll();
        System.out.println("=== Predicate, expressions lambda, AND et OR ===");
        List<BankAccount> current = repository.search(new Predicate<BankAccount>() {
            @Override
            public boolean test(BankAccount account) {
                return account.getType() == AccountType.CURRENT_ACCOUNT;
            }
        });
        Predicate<BankAccount> isCurrent = account -> account.getType() == AccountType.CURRENT_ACCOUNT;
        Predicate<BankAccount> isSaving = account -> account.getType() == AccountType.SAVING_ACCOUNT;
        Predicate<BankAccount> isActivated = account -> account.getStatus() == AccountStatus.ACTIVATED;
        Predicate<BankAccount> isUsd = account -> "USD".equals(account.getCurrency());
        List<BankAccount> saving = repository.search(isSaving);
        List<BankAccount> activated = repository.search(isActivated);
        List<BankAccount> and = repository.search(isCurrent.and(isActivated));
        List<BankAccount> or = repository.search(isActivated.or(isUsd));
        if (!current.equals(repository.search(isCurrent))
                || saving.size() + current.size() != all.size()
                || !and.equals(repository.search(a -> a.getType() == AccountType.CURRENT_ACCOUNT
                        && a.getStatus() == AccountStatus.ACTIVATED))
                || !or.equals(repository.search(a -> a.getStatus() == AccountStatus.ACTIVATED
                        || "USD".equals(a.getCurrency())))
                || !current.equals(all.stream().filter(isCurrent).collect(Collectors.toList()))
                || !saving.equals(all.stream().filter(isSaving).collect(Collectors.toList()))
                || !activated.equals(all.stream().filter(isActivated).collect(Collectors.toList()))
                || !and.equals(all.stream().filter(isCurrent.and(isActivated)).collect(Collectors.toList()))
                || !or.equals(all.stream().filter(isActivated.or(isUsd)).collect(Collectors.toList()))) {
            throw new AssertionError("Resultats de recherche incorrects");
        }
        System.out.println("Total : " + all.size());
        System.out.println("Courants (Predicate anonyme) : " + current.size() + " ; ids=" + ids(current));
        System.out.println("Epargne (lambda) : " + saving.size() + " ; ids=" + ids(saving));
        System.out.println("Actives : " + activated.size() + " ; ids=" + ids(activated));
        System.out.println("Courants AND actives : " + and.size() + " ; ids=" + ids(and));
        System.out.println("Actives OR USD : " + or.size() + " ; ids=" + ids(or));
        System.out.println("Exemple de resultat au format JSON :");
        List<BankAccount> example = activated.isEmpty() ? current : activated;
        if (!example.isEmpty()) {
            System.out.println(new JsonSerializer<BankAccount>().toJson(example.get(0)));
        }
        System.out.println("OK : les cinq recherches correspondent aux criteres ; &&, ||, and et or verifies.");
    }

    private static List<Long> ids(List<BankAccount> accounts) {
        return accounts.stream().map(BankAccount::getAccountId).collect(Collectors.toList());
    }
}
