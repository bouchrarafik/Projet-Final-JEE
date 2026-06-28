package ma.rafik.ebankingbackend;

import ma.rafik.ebankingbackend.dtos.CustomerDTO;
import ma.rafik.ebankingbackend.services.BankAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class EbankingBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(EbankingBackendApplication.class, args);
    }

    @Bean
    CommandLineRunner start(BankAccountService bankAccountService) {
        return args -> {
            // Create customers
            CustomerDTO c1 = bankAccountService.saveCustomer(new CustomerDTO(null, "Hassan Youssfi", "hassan@gmail.com"));
            CustomerDTO c2 = bankAccountService.saveCustomer(new CustomerDTO(null, "Mouhamed Ali", "ali@gmail.com"));
            CustomerDTO c3 = bankAccountService.saveCustomer(new CustomerDTO(null, "Samira Rafik", "samira@gmail.com"));
            CustomerDTO c4 = bankAccountService.saveCustomer(new CustomerDTO(null, "Karim Benali", "karim@gmail.com"));
            CustomerDTO c5 = bankAccountService.saveCustomer(new CustomerDTO(null, "Fatima Zahra", "fatima@gmail.com"));

            // Create bank accounts for each customer
            try {
                bankAccountService.saveCurrentBankAccount(50000, 9000, c1.getId());
                bankAccountService.saveSavingBankAccount(120000, 5.5, c1.getId());

                bankAccountService.saveCurrentBankAccount(80000, 8000, c2.getId());
                bankAccountService.saveSavingBankAccount(200000, 4.5, c2.getId());

                bankAccountService.saveCurrentBankAccount(30000, 6000, c3.getId());
                bankAccountService.saveSavingBankAccount(75000, 3.5, c3.getId());

                bankAccountService.saveCurrentBankAccount(100000, 12000, c4.getId());
                bankAccountService.saveSavingBankAccount(300000, 5.0, c4.getId());

                bankAccountService.saveCurrentBankAccount(25000, 5000, c5.getId());
                bankAccountService.saveSavingBankAccount(50000, 6.0, c5.getId());

                // Add some operations
                List<String> accountIds = bankAccountService.getBankAccountList()
                        .stream()
                        .map(acc -> acc.getId())
                        .filter(id -> id != null)
                        .toList();

                for (String accountId : accountIds) {
                    for (int i = 0; i < 10; i++) {
                        try {
                            bankAccountService.credit(accountId, 10000 + Math.random() * 90000, "Credit virement");
                            bankAccountService.debit(accountId, 1000 + Math.random() * 9000, "Retrait guichet");
                        } catch (Exception e) {
                            // Ignore individual operation errors during seeding
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
    }
}
