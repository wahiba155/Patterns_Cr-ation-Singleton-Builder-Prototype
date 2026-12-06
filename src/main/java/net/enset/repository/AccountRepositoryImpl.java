package net.enset.repository;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;
import net.enset.builder.BankDirector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AccountRepositoryImpl implements AccountRepository {
    private static AccountRepositoryImpl instance;

    private final Map<Long, BankAccount> bankAccountMap = new HashMap<>();
    private long accountsCount;

    private AccountRepositoryImpl() {
    }

    public static synchronized AccountRepositoryImpl getInstance() {
        if (instance == null) {
            System.out.println("Instanciation du Singleton (lazy).");
            instance = new AccountRepositoryImpl();
        }
        return instance;
    }

    @Override
    public synchronized BankAccount save(BankAccount account) {
        Long accountId = ++accountsCount;
        account.setAccountId(accountId);
        bankAccountMap.put(accountId, account);
        return account;
    }

    @Override
    public synchronized List<BankAccount> findAll() {
        return bankAccountMap.values().stream().collect(Collectors.toList());
    }

    @Override
    public synchronized Optional<BankAccount> findById(Long id) {
        return Optional.ofNullable(bankAccountMap.get(id));
    }

    @Override
    public synchronized List<BankAccount> search(Predicate<BankAccount> predicate) {
        return bankAccountMap.values().stream().filter(predicate).collect(Collectors.toList());
    }

    @Override
    public synchronized BankAccount update(BankAccount account) {
        bankAccountMap.put(account.getAccountId(), account);
        return account;
    }

    @Override
    public synchronized void deleteById(Long id) {
        bankAccountMap.remove(id);
    }

    public void populateData() {
        for (int i = 0; i < 10; i++) {
            BankAccount account = BankDirector.accountBuilder()
                    .balance(10000 + Math.random() * 10000)
                    .type(Math.random() > 0.5 ? AccountType.SAVING_ACCOUNT : AccountType.CURRENT_ACCOUNT)
                    .status(Math.random() > 0.5 ? AccountStatus.CREATED : AccountStatus.ACTIVATED)
                    .currency(Math.random() > 0.5 ? "MAD" : "USD")
                    .build();
            save(account);
        }
        synchronized (this) {
            System.out.printf("%s : compteur=%d, taille=%d%n",
                    Thread.currentThread().getName(), accountsCount, bankAccountMap.size());
        }
    }

    public synchronized long getAccountsCount() {
        return accountsCount;
    }

    public synchronized int getStoredAccountsCount() {
        return bankAccountMap.size();
    }
}
