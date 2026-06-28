package ma.rafik.ebankingbackend.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.rafik.ebankingbackend.dtos.*;
import ma.rafik.ebankingbackend.entities.*;
import ma.rafik.ebankingbackend.enums.AccountStatus;
import ma.rafik.ebankingbackend.enums.OperationType;
import ma.rafik.ebankingbackend.exceptions.BalanceNotSufficientException;
import ma.rafik.ebankingbackend.exceptions.BankAccountNotFoundException;
import ma.rafik.ebankingbackend.exceptions.CustomerNotFoundException;
import ma.rafik.ebankingbackend.mappers.BankAccountMapperImpl;
import ma.rafik.ebankingbackend.repositories.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class BankAccountServiceImpl implements BankAccountService {

    private CustomerRepository customerRepository;
    private BankAccountRepository bankAccountRepository;
    private AccountOperationRepository accountOperationRepository;
    private BankAccountMapperImpl dtoMapper;

    @Override
    public CustomerDTO saveCustomer(CustomerDTO customerDTO) {
        log.info("Saving new Customer");
        Customer customer = dtoMapper.fromCustomerDTO(customerDTO);
        Customer savedCustomer = customerRepository.save(customer);
        return dtoMapper.fromCustomer(savedCustomer);
    }

    @Override
    public CurrentBankAccountDTO saveCurrentBankAccount(double initialBalance, double overDraft, Long customerId) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));
        CurrentAccount currentAccount = new CurrentAccount();
        currentAccount.setId(UUID.randomUUID().toString());
        currentAccount.setCreatedAt(new Date());
        currentAccount.setBalance(initialBalance);
        currentAccount.setOverDraft(overDraft);
        currentAccount.setCustomer(customer);
        currentAccount.setStatus(AccountStatus.CREATED);
        CurrentAccount savedBankAccount = (CurrentAccount) bankAccountRepository.save(currentAccount);
        return dtoMapper.fromCurrentBankAccount(savedBankAccount);
    }

    @Override
    public SavingBankAccountDTO saveSavingBankAccount(double initialBalance, double interestRate, Long customerId) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));
        SavingAccount savingAccount = new SavingAccount();
        savingAccount.setId(UUID.randomUUID().toString());
        savingAccount.setCreatedAt(new Date());
        savingAccount.setBalance(initialBalance);
        savingAccount.setInterestRate(interestRate);
        savingAccount.setCustomer(customer);
        savingAccount.setStatus(AccountStatus.CREATED);
        SavingAccount savedBankAccount = (SavingAccount) bankAccountRepository.save(savingAccount);
        return dtoMapper.fromSavingBankAccount(savedBankAccount);
    }

    @Override
    public List<CustomerDTO> listCustomers() {
        List<Customer> customers = customerRepository.findAll();
        return customers.stream()
                .map(dtoMapper::fromCustomer)
                .collect(Collectors.toList());
    }

    @Override
    public BankAccountDTO getBankAccount(String accountId) throws BankAccountNotFoundException {
        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found"));
        if (bankAccount instanceof SavingAccount savingAccount) {
            return dtoMapper.fromSavingBankAccount(savingAccount);
        } else {
            CurrentAccount currentAccount = (CurrentAccount) bankAccount;
            return dtoMapper.fromCurrentBankAccount(currentAccount);
        }
    }

    @Override
    public void debit(String accountId, double amount, String description) throws BankAccountNotFoundException, BalanceNotSufficientException {
        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found"));
        if (bankAccount.getBalance() < amount)
            throw new BalanceNotSufficientException("Balance not sufficient");
        AccountOperation accountOperation = new AccountOperation();
        accountOperation.setType(OperationType.DEBIT);
        accountOperation.setAmount(amount);
        accountOperation.setDescription(description);
        accountOperation.setOperationDate(new Date());
        accountOperation.setBankAccount(bankAccount);
        accountOperationRepository.save(accountOperation);
        bankAccount.setBalance(bankAccount.getBalance() - amount);
        bankAccountRepository.save(bankAccount);
    }

    @Override
    public void credit(String accountId, double amount, String description) throws BankAccountNotFoundException {
        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found"));
        AccountOperation accountOperation = new AccountOperation();
        accountOperation.setType(OperationType.CREDIT);
        accountOperation.setAmount(amount);
        accountOperation.setDescription(description);
        accountOperation.setOperationDate(new Date());
        accountOperation.setBankAccount(bankAccount);
        accountOperationRepository.save(accountOperation);
        bankAccount.setBalance(bankAccount.getBalance() + amount);
        bankAccountRepository.save(bankAccount);
    }

    @Override
    public void transfer(String accountIdSource, String accountIdDestination, double amount) throws BankAccountNotFoundException, BalanceNotSufficientException {
        debit(accountIdSource, amount, "Transfer to " + accountIdDestination);
        credit(accountIdDestination, amount, "Transfer from " + accountIdSource);
    }

    @Override
    public List<BankAccountDTO> bankAccountList(Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElse(null);
        if (customer == null) return Collections.emptyList();
        List<BankAccount> bankAccounts = bankAccountRepository.findByCustomer(customer);
        return bankAccounts.stream().map(account -> {
            if (account instanceof SavingAccount sa) return dtoMapper.fromSavingBankAccount(sa);
            else return dtoMapper.fromCurrentBankAccount((CurrentAccount) account);
        }).collect(Collectors.toList());
    }

    @Override
    public CustomerDTO getCustomer(Long customerId) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer Not found"));
        return dtoMapper.fromCustomer(customer);
    }

    @Override
    public CustomerDTO updateCustomer(CustomerDTO customerDTO) {
        log.info("Updating Customer");
        Customer customer = dtoMapper.fromCustomerDTO(customerDTO);
        Customer savedCustomer = customerRepository.save(customer);
        return dtoMapper.fromCustomer(savedCustomer);
    }

    @Override
    public void deleteCustomer(Long customerId) {
        customerRepository.findById(customerId).ifPresent(customer -> {
            List<BankAccount> accounts = bankAccountRepository.findByCustomer(customer);
            for (BankAccount account : accounts) {
                accountOperationRepository.deleteAll(
                        accountOperationRepository.findByBankAccountId(account.getId())
                );
            }
            bankAccountRepository.deleteAll(accounts);
        });
        customerRepository.deleteById(customerId);
    }

    @Override
    public List<AccountOperationDTO> accountHistory(String accountId) {
        List<AccountOperation> accountOperations = accountOperationRepository.findByBankAccountId(accountId);
        return accountOperations.stream().map(dtoMapper::fromAccountOperation).collect(Collectors.toList());
    }

    @Override
    public AccountHistoryDTO getAccountHistory(String accountId, int page, int size) throws BankAccountNotFoundException {
        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("Account not found"));
        Page<AccountOperation> accountOperations = accountOperationRepository
                .findByBankAccountIdOrderByOperationDateDesc(accountId, PageRequest.of(page, size));
        AccountHistoryDTO accountHistoryDTO = new AccountHistoryDTO();
        List<AccountOperationDTO> accountOperationDTOs = accountOperations.getContent().stream()
                .map(dtoMapper::fromAccountOperation).collect(Collectors.toList());
        accountHistoryDTO.setAccountOperationDTOS(accountOperationDTOs);
        accountHistoryDTO.setAccountId(bankAccount.getId());
        accountHistoryDTO.setBalance(bankAccount.getBalance());
        accountHistoryDTO.setCurrentPage(page);
        accountHistoryDTO.setPageSize(size);
        accountHistoryDTO.setTotalPages(accountOperations.getTotalPages());
        return accountHistoryDTO;
    }

    @Override
    public List<CustomerDTO> searchCustomers(String keyword) {
        List<Customer> customers = customerRepository.searchCustomer("%" + keyword + "%");
        return customers.stream().map(dtoMapper::fromCustomer).collect(Collectors.toList());
    }

    @Override
    public List<BankAccountDTO> getBankAccountList() {
        return bankAccountRepository.findAll().stream().map(account -> {
            if (account instanceof SavingAccount sa) return (BankAccountDTO) dtoMapper.fromSavingBankAccount(sa);
            else return (BankAccountDTO) dtoMapper.fromCurrentBankAccount((CurrentAccount) account);
        }).collect(Collectors.toList());
    }

    @Override
    public DashboardStatsDTO getDashboardStats() {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        stats.setTotalCustomers(customerRepository.count());
        List<BankAccount> accounts = bankAccountRepository.findAll();
        stats.setTotalAccounts(accounts.size());
        stats.setTotalCurrentAccounts(accounts.stream().filter(a -> a instanceof CurrentAccount).count());
        stats.setTotalSavingAccounts(accounts.stream().filter(a -> a instanceof SavingAccount).count());
        stats.setTotalBalance(accounts.stream().mapToDouble(BankAccount::getBalance).sum());
        stats.setTotalOperations(accountOperationRepository.count());

        Map<String, Double> balanceByType = new HashMap<>();
        balanceByType.put("CurrentAccount", accounts.stream().filter(a -> a instanceof CurrentAccount).mapToDouble(BankAccount::getBalance).sum());
        balanceByType.put("SavingAccount", accounts.stream().filter(a -> a instanceof SavingAccount).mapToDouble(BankAccount::getBalance).sum());
        stats.setBalanceByAccountType(balanceByType);

        List<AccountOperation> recentOps = accountOperationRepository.findAll().stream()
                .sorted(Comparator.comparing(AccountOperation::getOperationDate).reversed())
                .limit(5).collect(Collectors.toList());
        List<Map<String, Object>> recentOpsMaps = recentOps.stream().map(op -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", op.getId());
            m.put("type", op.getType());
            m.put("amount", op.getAmount());
            m.put("date", op.getOperationDate());
            m.put("description", op.getDescription());
            return m;
        }).collect(Collectors.toList());
        stats.setRecentOperations(recentOpsMaps);

        Map<String, Long> opsByType = new HashMap<>();
        opsByType.put("CREDIT", accountOperationRepository.findAll().stream().filter(o -> o.getType() == OperationType.CREDIT).count());
        opsByType.put("DEBIT", accountOperationRepository.findAll().stream().filter(o -> o.getType() == OperationType.DEBIT).count());
        stats.setOperationsByType(opsByType);

        return stats;
    }
}
