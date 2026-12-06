package net.enset;

import net.enset.builder.BankDirector;
import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;
import net.enset.repository.AccountRepository;
import net.enset.repository.AccountRepositoryImpl;
import net.enset.util.JsonSerializer;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        AccountRepositoryImpl repository = AccountRepositoryImpl.getInstance();
        AccountRepository sameRepository = AccountRepositoryImpl.getInstance();
        System.out.println("Meme instance du Repository : " + (repository == sameRepository));
        if (repository != sameRepository) {
            throw new AssertionError("Une seule instance du Repository est attendue");
        }

        repository.populateData();
        JsonSerializer<BankAccount> serializer = new JsonSerializer<>();
        JsonSerializer<List<BankAccount>> listSerializer = new JsonSerializer<>();
        System.out.println("=== Liste des comptes en JSON ===");
        System.out.println(listSerializer.toJson(repository.findAll()));

        System.out.println("=== Recherche par identifiant ===");
        BankAccount account = repository.findById(1L).orElseThrow();
        System.out.println(serializer.toJson(account));
        System.out.println("Compte inexistant : " + repository.findById(999L));

        System.out.println("=== Comptes courants actives en MAD ===");
        List<BankAccount> results = repository.search(a -> a.getType() == AccountType.CURRENT_ACCOUNT
                && a.getStatus() == AccountStatus.ACTIVATED && "MAD".equals(a.getCurrency()));
        System.out.println(listSerializer.toJson(results));

        BankAccount saved = repository.save(BankDirector.accountBuilder().balance(10000).currency("MAD")
                .type(AccountType.CURRENT_ACCOUNT).status(AccountStatus.ACTIVATED).build());
        System.out.println("Compte cree : " + saved.getAccountId());
        saved.setBalance(88888);
        repository.update(saved);
        if (repository.findById(saved.getAccountId()).orElseThrow().getBalance() != 88888) {
            throw new AssertionError("La modification n'a pas ete enregistree");
        }
        System.out.println("Solde apres modification : " + saved.getBalance());
        repository.deleteById(saved.getAccountId());
        System.out.println("Recherche apres suppression : " + repository.findById(saved.getAccountId()));
        if (repository.findById(saved.getAccountId()).isPresent() || repository.findAll().size() != 10) {
            throw new AssertionError("La suppression a echoue");
        }
        System.out.println("OK : Singleton, JSON, recherche, creation, modification et suppression verifies.");
    }
}
