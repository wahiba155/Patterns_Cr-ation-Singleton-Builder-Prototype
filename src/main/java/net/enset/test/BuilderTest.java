package net.enset.test;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;

public class BuilderTest {
    public static void main(String[] args) {
        BankAccount setters = new BankAccount();
        setters.setAccountId(1L);
        setters.setBalance(10000);
        setters.setCurrency("MAD");
        setters.setType(AccountType.CURRENT_ACCOUNT);
        setters.setStatus(AccountStatus.CREATED);
        BankAccount constructor = new BankAccount(2L, 20000, "USD",
                AccountType.SAVING_ACCOUNT, AccountStatus.ACTIVATED);
        BankAccount.AccountBuilder builder = BankAccount.builder();
        if (builder.accountId(3L) != builder || builder.balance(30000) != builder
                || builder.currency("MAD") != builder
                || builder.type(AccountType.CURRENT_ACCOUNT) != builder
                || builder.status(AccountStatus.ACTIVATED) != builder) {
            throw new AssertionError("Chaque methode doit retourner this");
        }
        BankAccount built = builder.build();
        BankAccount another = BankAccount.builder().accountId(4L).balance(40000)
                .currency("USD").type(AccountType.SAVING_ACCOUNT).status(AccountStatus.SUSPENDED).build();
        if (built.getAccountId() != 3L || built.getBalance() != 30000
                || !"MAD".equals(built.getCurrency())
                || built.getType() != AccountType.CURRENT_ACCOUNT
                || built.getStatus() != AccountStatus.ACTIVATED
                || another == built || another.getAccountId() != 4L
                || another.getBalance() != 40000 || !"USD".equals(another.getCurrency())
                || another.getType() != AccountType.SAVING_ACCOUNT
                || another.getStatus() != AccountStatus.SUSPENDED) {
            throw new AssertionError("Attributs du Builder incorrects");
        }
        System.out.println("=== Trois facons de construire un compte ===");
        System.out.println("Setters      : " + setters);
        System.out.println("Constructeur : " + constructor);
        System.out.println("Builder      : " + built);
        System.out.println("Autre Builder: " + another);
        System.out.println("OK : return this, chainage, build et cinq attributs verifies.");
    }
}
