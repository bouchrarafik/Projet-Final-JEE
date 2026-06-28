package ma.rafik.ebankingbackend.repositories;

import ma.rafik.ebankingbackend.entities.BankAccount;
import ma.rafik.ebankingbackend.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BankAccountRepository extends JpaRepository<BankAccount, String> {
    List<BankAccount> findByCustomer(Customer customer);
}
