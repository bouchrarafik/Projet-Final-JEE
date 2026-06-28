import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { CustomerService } from '../../services/customer.service';
import { Customer } from '../../models/customer.model';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-customers',
  templateUrl: './customers.component.html',
  styleUrls: ['./customers.component.css']
})
export class CustomersComponent implements OnInit {
  customers: Customer[] = [];
  loading = false;
  errorMessage = '';
  searchFormGroup: FormGroup;

  constructor(
    private customerService: CustomerService,
    private fb: FormBuilder,
    private router: Router,
    public authService: AuthService
  ) {
    this.searchFormGroup = this.fb.group({ keyword: [''] });
  }

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.loading = true;
    this.customerService.getCustomers().subscribe({
      next: (data) => { this.customers = data; this.loading = false; },
      error: (err) => { this.errorMessage = err.message; this.loading = false; }
    });
  }

  handleSearch(): void {
    const kw = this.searchFormGroup.value.keyword;
    this.loading = true;
    this.customerService.searchCustomers(kw).subscribe({
      next: (data) => { this.customers = data; this.loading = false; },
      error: (err) => { this.errorMessage = err.message; this.loading = false; }
    });
  }

  handleDelete(c: Customer): void {
    if (!confirm(`Supprimer le client ${c.name} ?`)) return;
    if (!this.authService.getToken()) {
      this.errorMessage = 'Session expiree ou token manquant. Reconnectez-vous en admin.';
      return;
    }
    this.customerService.deleteCustomer(c.id).subscribe({
      next: () => { this.customers = this.customers.filter(cust => cust.id !== c.id); },
      error: (err) => {
        if (err.status === 401) {
          this.errorMessage = 'Session expiree ou token invalide. Reconnectez-vous en admin.';
          return;
        }
        this.errorMessage = 'Erreur de suppression: ' + err.message;
      }
    });
  }

  handleCustomerAccounts(c: Customer): void {
    this.router.navigate(['/customer-accounts', c.id]);
  }

  handleEditCustomer(c: Customer): void {
    this.router.navigate(['/edit-customer', c.id]);
  }
}
