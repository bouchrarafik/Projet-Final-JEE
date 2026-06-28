import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AccountService } from '../../services/account.service';
import { BankAccount, AccountHistory } from '../../models/account.model';

@Component({
  selector: 'app-accounts',
  templateUrl: './accounts.component.html',
  styleUrls: ['./accounts.component.css']
})
export class AccountsComponent implements OnInit {
  accountId!: string;
  account: BankAccount | null = null;
  accountHistory: AccountHistory | null = null;
  loading = false;
  errorMessage = '';
  successMessage = '';
  operationType = 'DEBIT';
  currentPage = 0;
  pageSize = 5;

  operationForm!: FormGroup;
  transferForm!: FormGroup;

  constructor(
    private route: ActivatedRoute,
    private accountService: AccountService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.accountId = this.route.snapshot.params['id'];
    this.operationForm = this.fb.group({
      amount: [0, [Validators.required, Validators.min(1)]],
      description: ['', Validators.required]
    });
    this.transferForm = this.fb.group({
      accountDestination: ['', Validators.required],
      amount: [0, [Validators.required, Validators.min(1)]],
      description: ['Virement']
    });
    this.loadAccountData();
  }

  loadAccountData(): void {
    this.loading = true;
    this.accountService.getAccount(this.accountId).subscribe({
      next: (acc) => { this.account = acc; this.loadHistory(); },
      error: (err) => { this.errorMessage = err.message; this.loading = false; }
    });
  }

  loadHistory(): void {
    this.accountService.getAccountHistory(this.accountId, this.currentPage, this.pageSize).subscribe({
      next: (h) => { this.accountHistory = h; this.loading = false; },
      error: (err) => { this.errorMessage = err.message; this.loading = false; }
    });
  }

  executeOperation(): void {
    if (this.operationForm.invalid) return;
    const { amount, description } = this.operationForm.value;
    const obs = this.operationType === 'DEBIT'
      ? this.accountService.debit(this.accountId, amount, description)
      : this.accountService.credit(this.accountId, amount, description);
    obs.subscribe({
      next: () => { this.successMessage = 'Opération effectuée avec succès!'; this.operationForm.reset({ amount: 0, description: '' }); this.loadAccountData(); setTimeout(() => this.successMessage = '', 3000); },
      error: (err) => { this.errorMessage = 'Erreur: ' + (err.error?.message || err.message); }
    });
  }

  executeTransfer(): void {
    if (this.transferForm.invalid) return;
    const { accountDestination, amount, description } = this.transferForm.value;
    this.accountService.transfer(this.accountId, accountDestination, amount, description).subscribe({
      next: () => { this.successMessage = 'Virement effectué avec succès!'; this.transferForm.reset({ accountDestination: '', amount: 0, description: 'Virement' }); this.loadAccountData(); setTimeout(() => this.successMessage = '', 3000); },
      error: (err) => { this.errorMessage = 'Erreur: ' + (err.error?.message || err.message); }
    });
  }

  goToPage(page: number): void {
    this.currentPage = page;
    this.loadHistory();
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD' }).format(amount);
  }

  getPages(): number[] {
    if (!this.accountHistory) return [];
    return Array.from({ length: this.accountHistory.totalPages }, (_, i) => i);
  }
}
