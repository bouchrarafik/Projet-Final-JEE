package ma.rafik.ebankingbackend.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import ma.rafik.ebankingbackend.dtos.*;
import ma.rafik.ebankingbackend.exceptions.BalanceNotSufficientException;
import ma.rafik.ebankingbackend.exceptions.BankAccountNotFoundException;
import ma.rafik.ebankingbackend.exceptions.CustomerNotFoundException;
import ma.rafik.ebankingbackend.services.BankAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@Tag(name = "Bank Accounts", description = "APIs for managing bank accounts and operations")
@SecurityRequirement(name = "bearerAuth")
public class BankAccountRestController {

    private BankAccountService bankAccountService;

    @GetMapping("/accounts/{accountId}")
    @Operation(summary = "Get bank account by ID")
    public ResponseEntity<BankAccountDTO> getBankAccount(@PathVariable String accountId) {
        try {
            return ResponseEntity.ok(bankAccountService.getBankAccount(accountId));
        } catch (BankAccountNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/accounts")
    @Operation(summary = "Get all bank accounts")
    public List<BankAccountDTO> listAccounts() {
        return bankAccountService.getBankAccountList();
    }

    @GetMapping("/customers/{customerId}/accounts")
    @Operation(summary = "Get all accounts of a customer")
    public List<BankAccountDTO> getCustomerAccounts(@PathVariable Long customerId) {
        return bankAccountService.bankAccountList(customerId);
    }

    @PostMapping("/accounts/current")
    @Operation(summary = "Create a current bank account")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CurrentBankAccountDTO> createCurrentAccount(
            @RequestParam double initialBalance,
            @RequestParam double overDraft,
            @RequestParam Long customerId) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(bankAccountService.saveCurrentBankAccount(initialBalance, overDraft, customerId));
        } catch (CustomerNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping("/accounts/saving")
    @Operation(summary = "Create a saving bank account")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SavingBankAccountDTO> createSavingAccount(
            @RequestParam double initialBalance,
            @RequestParam double interestRate,
            @RequestParam Long customerId) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(bankAccountService.saveSavingBankAccount(initialBalance, interestRate, customerId));
        } catch (CustomerNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/accounts/{accountId}/operations")
    @Operation(summary = "Get account operations history")
    public List<AccountOperationDTO> getHistory(@PathVariable String accountId) {
        return bankAccountService.accountHistory(accountId);
    }

    @GetMapping("/accounts/{accountId}/pageOperations")
    @Operation(summary = "Get paginated account operations")
    public ResponseEntity<AccountHistoryDTO> getAccountHistory(
            @PathVariable String accountId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size) {
        try {
            return ResponseEntity.ok(bankAccountService.getAccountHistory(accountId, page, size));
        } catch (BankAccountNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/accounts/debit")
    @Operation(summary = "Debit an account")
    public ResponseEntity<DebitDTO> debit(@RequestBody DebitDTO debitDTO) {
        try {
            bankAccountService.debit(debitDTO.getAccountId(), debitDTO.getAmount(), debitDTO.getDescription());
            return ResponseEntity.ok(debitDTO);
        } catch (BankAccountNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (BalanceNotSufficientException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/accounts/credit")
    @Operation(summary = "Credit an account")
    public ResponseEntity<CreditDTO> credit(@RequestBody CreditDTO creditDTO) {
        try {
            bankAccountService.credit(creditDTO.getAccountId(), creditDTO.getAmount(), creditDTO.getDescription());
            return ResponseEntity.ok(creditDTO);
        } catch (BankAccountNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/accounts/transfer")
    @Operation(summary = "Transfer between accounts")
    public ResponseEntity<Void> transfer(@RequestBody TransferRequestDTO transferRequestDTO) {
        try {
            bankAccountService.transfer(
                    transferRequestDTO.getAccountSource(),
                    transferRequestDTO.getAccountDestination(),
                    transferRequestDTO.getAmount()
            );
            return ResponseEntity.ok().build();
        } catch (BankAccountNotFoundException | BalanceNotSufficientException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
