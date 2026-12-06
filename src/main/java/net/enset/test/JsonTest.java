package net.enset.test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;
import net.enset.builder.BankDirector;
import net.enset.repository.AccountRepositoryImpl;
import net.enset.util.JsonSerializer;

import java.io.IOException;
import java.util.List;

public class JsonTest {
    public static void main(String[] args) throws IOException {
        ObjectMapper verifier = new ObjectMapper();
        JsonSerializer<List<BankAccount>> listSerializer = new JsonSerializer<>();
        if (args.length > 0 && "populate".equals(args[0])) {
            AccountRepositoryImpl repository = AccountRepositoryImpl.getInstance();
            repository.populateData();
            String json = listSerializer.toJson(repository.findAll());
            System.out.println("=== JSON des dix comptes de populateData() ===");
            System.out.println(json);
            if (verifier.readTree(json).size() != 10) {
                throw new AssertionError("Dix comptes attendus dans le JSON");
            }
            System.out.println("OK : liste JSON de 10 comptes, relue par ObjectMapper.");
            return;
        }
        BankAccount first = BankDirector.accountBuilder().accountId(1L).balance(10000)
                .currency("MAD").type(AccountType.CURRENT_ACCOUNT).status(AccountStatus.CREATED).build();
        BankAccount second = new BankAccount(2L, 20000, "USD",
                AccountType.SAVING_ACCOUNT, AccountStatus.ACTIVATED);
        JsonSerializer<BankAccount> accountSerializer = new JsonSerializer<>();
        String json = accountSerializer.toJson(first);
        System.out.println("=== Un compte en JSON ===");
        System.out.println(json);
        JsonNode node = verifier.readTree(json);
        if (node.get("accountId").asLong() != 1L || node.get("balance").asDouble() != 10000
                || !"MAD".equals(node.get("currency").asText())
                || !"CURRENT_ACCOUNT".equals(node.get("type").asText())
                || !"CREATED".equals(node.get("status").asText())) {
            throw new AssertionError("Valeurs JSON incorrectes");
        }
        String listJson = listSerializer.toJson(List.of(first, second));
        System.out.println("=== Une liste de comptes en JSON ===");
        System.out.println(listJson);
        if (verifier.readTree(listJson).size() != 2 || !json.contains("\n")) {
            throw new AssertionError("Liste ou formatage JSON incorrect");
        }
        System.out.println("OK : objet et liste serialises, JSON formate et valeurs verifies.");
    }
}
