package net.enset.test;

import net.enset.model.AccountStatus;
import net.enset.model.AccountType;
import net.enset.model.BankAccount;
import net.enset.model.BankDirector;
import net.enset.model.Customer;

public class CustomerCloneTest {
    public static void main(String[] args) throws CloneNotSupportedException {
        Customer customer = new Customer(1L, "Mohamed");
        BankAccount original = BankDirector.accountBuilder().accountId(1L).balance(10000)
                .currency("MAD").type(AccountType.SAVING_ACCOUNT).status(AccountStatus.CREATED)
                .customer(customer).build();
        BankAccount clone = original.clone();
        System.out.println("=== Clonage profond d'un compte compose ===");
        System.out.println("Avant - original : " + original);
        System.out.println("Avant - clone    : " + clone);
        original.getCustomer().setName("Hassan");
        System.out.println("Apres modification du nom dans le compte original :");
        System.out.println("Original : " + original);
        System.out.println("Clone    : " + clone);
        System.out.println("original == clone : " + (original == clone));
        System.out.println("original.customer == clone.customer : " + (original.getCustomer() == clone.getCustomer()));
        if (original == clone || original.getCustomer() == clone.getCustomer()
                || original.getCustomer() != customer
                || !"Hassan".equals(original.getCustomer().getName())
                || !"Mohamed".equals(clone.getCustomer().getName())
                || !clone.getCustomer().getId().equals(original.getCustomer().getId())
                || clone.getBalance() != original.getBalance()) {
            throw new AssertionError("Le clonage profond doit copier le Customer");
        }
        clone.getCustomer().setId(2L);
        if (original.getCustomer().getId() != 1L) {
            throw new AssertionError("Clients encore lies");
        }
        BankAccount withoutCustomer = new BankAccount();
        BankAccount withoutCustomerClone = withoutCustomer.clone();
        if (withoutCustomer == withoutCustomerClone || withoutCustomerClone.getCustomer() != null) {
            throw new AssertionError("Le clonage sans Customer doit fonctionner");
        }
        System.out.println("OK : Customer independants ; original=Hassan, clone=Mohamed ; client absent accepte.");
    }
}
