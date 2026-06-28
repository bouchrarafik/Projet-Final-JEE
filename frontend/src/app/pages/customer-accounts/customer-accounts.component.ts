import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CustomerService } from '../../services/customer.service';
import { AccountService } from '../../services/account.service';
import { Customer } from '../../models/customer.model';
import { BankAccount } from '../../models/account.model';
import { AuthService } from '../../services/auth.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'app-customer-accounts',
  templateUrl: './customer-accounts.component.html',
  styleUrls: ['./customer-accounts.component.css']
})
export class CustomerAccountsComponent implements OnInit {
  customer!: Customer;
  accounts: BankAccount[] = [];
  loading = false;
  errorMessage = '';
  showCreateForm = false;
  accountType = 'current';
  createForm!: FormGroup;
  createLoading = false;

  constructor(
    private route: ActivatedRoute,
    private customerService: CustomerService,
    private accountService: AccountService,
    public authService: AuthService,
    private router: Router,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    const id = +this.route.snapshot.params['id'];
    this.loading = true;
    this.customerService.getCustomer(id).subscribe({
      next: (c) => { this.customer = c; this.loadAccounts(); },
      error: () => this.router.navigate(['/customers'])
    });
    this.createForm = this.fb.group({
      initialBalance: [0, [Validators.required, Validators.min(0)]],
      overDraft: [5000],
      interestRate: [3.5]
    });
  }

  loadAccounts(): void {
    this.accountService.getCustomerAccounts(this.customer.id).subscribe({
      next: (data) => { this.accounts = data; this.loading = false; },
      error: (err) => { this.errorMessage = err.message; this.loading = false; }
    });
  }

  viewAccount(accountId: string): void {
    this.router.navigate(['/accounts', accountId]);
  }

  createAccount(): void {
    this.createLoading = true;
    const { initialBalance, overDraft, interestRate } = this.createForm.value;
    const obs = this.accountType === 'current'
      ? this.accountService.createCurrentAccount(initialBalance, overDraft, this.customer.id)
      : this.accountService.createSavingAccount(initialBalance, interestRate, this.customer.id);
    obs.subscribe({
      next: () => { this.showCreateForm = false; this.createLoading = false; this.loadAccounts(); },
      error: (err) => { this.errorMessage = err.message; this.createLoading = false; }
    });
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD' }).format(amount);
  }
}
