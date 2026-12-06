package net.enset.test;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;
import net.enset.builder.BankDirector;
import net.enset.repository.AccountRepositoryImpl;

public class BankDirectorTest {
    public static void main(String[] args) {
        BankAccount account = BankDirector.accountBuilder().accountId(1L).balance(10000)
                .currency("MAD").type(AccountType.CURRENT_ACCOUNT).status(AccountStatus.ACTIVATED).build();
        System.out.println("=== BankDirector.accountBuilder() ===");
        System.out.println(account);
        if (account.getAccountId() != 1L || account.getBalance() != 10000
                || !"MAD".equals(account.getCurrency())
                || account.getType() != AccountType.CURRENT_ACCOUNT
                || account.getStatus() != AccountStatus.ACTIVATED) {
            throw new AssertionError("Construction incorrecte");
        }
        AccountRepositoryImpl repository = AccountRepositoryImpl.getInstance();
        repository.populateData();
        repository.findAll().forEach(System.out::println);
        if (repository.findAll().size() != 10
                || repository.findAll().stream().anyMatch(a -> a.getStatus() == null)) {
            throw new AssertionError("Erreur dans populateData ou status du Builder");
        }
        System.out.println("OK : compte construit par le Director et 10 comptes generes avec le Builder.");
    }
}
