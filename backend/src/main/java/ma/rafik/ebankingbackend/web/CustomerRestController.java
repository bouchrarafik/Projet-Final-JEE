package ma.rafik.ebankingbackend.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.rafik.ebankingbackend.dtos.CustomerDTO;
import ma.rafik.ebankingbackend.exceptions.CustomerNotFoundException;
import ma.rafik.ebankingbackend.services.BankAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@Slf4j
@Tag(name = "Customer Management", description = "APIs for managing bank customers")
@SecurityRequirement(name = "bearerAuth")
public class CustomerRestController {

    private BankAccountService bankAccountService;

    @GetMapping("/customers")
    @Operation(summary = "Get all customers")
    public List<CustomerDTO> customers() {
        return bankAccountService.listCustomers();
    }

    @GetMapping("/customers/search")
    @Operation(summary = "Search customers by keyword")
    public List<CustomerDTO> searchCustomers(@RequestParam(name = "keyword", defaultValue = "") String keyword) {
        return bankAccountService.searchCustomers(keyword);
    }

    @GetMapping("/customers/{id}")
    @Operation(summary = "Get customer by ID")
    public ResponseEntity<CustomerDTO> getCustomer(@PathVariable Long id) {
        try {
            CustomerDTO customerDTO = bankAccountService.getCustomer(id);
            return ResponseEntity.ok(customerDTO);
        } catch (CustomerNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/customers")
    @Operation(summary = "Create a new customer")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerDTO> saveCustomer(@RequestBody CustomerDTO customerDTO) {
        CustomerDTO savedCustomer = bankAccountService.saveCustomer(customerDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCustomer);
    }

    @PutMapping("/customers/{customerId}")
    @Operation(summary = "Update customer")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long customerId,
                                                       @RequestBody CustomerDTO customerDTO) {
        customerDTO.setId(customerId);
        CustomerDTO updatedCustomer = bankAccountService.updateCustomer(customerDTO);
        return ResponseEntity.ok(updatedCustomer);
    }

    @DeleteMapping("/customers/{id}")
    @Operation(summary = "Delete customer")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        bankAccountService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
