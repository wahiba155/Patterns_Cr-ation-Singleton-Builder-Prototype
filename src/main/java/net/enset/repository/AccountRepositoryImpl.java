package net.enset.repository;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;
import net.enset.model.BankDirector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AccountRepositoryImpl implements AccountRepository {
    private final Map<Long, BankAccount> bankAccountMap = new HashMap<>();
    private long accountsCount;

    @Override
    public BankAccount save(BankAccount account) {
        Long accountId = ++accountsCount;
        account.setAccountId(accountId);
        bankAccountMap.put(accountId, account);
        return account;
    }

    @Override
    public List<BankAccount> findAll() {
        return bankAccountMap.values().stream().collect(Collectors.toList());
    }

    @Override
    public Optional<BankAccount> findById(Long id) {
        return Optional.ofNullable(bankAccountMap.get(id));
    }

    @Override
    public List<BankAccount> search(Predicate<BankAccount> predicate) {
        return bankAccountMap.values().stream().filter(predicate).collect(Collectors.toList());
    }

    @Override
    public BankAccount update(BankAccount account) {
        bankAccountMap.put(account.getAccountId(), account);
        return account;
    }

    @Override
    public void deleteById(Long id) {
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
    }

    public long getAccountsCount() {
        return accountsCount;
    }
}
