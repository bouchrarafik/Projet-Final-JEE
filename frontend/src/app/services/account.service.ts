import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BankAccount, AccountHistory, AccountOperation } from '../models/account.model';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AccountService {
  constructor(private http: HttpClient) {}

  getAccounts(): Observable<BankAccount[]> {
    return this.http.get<BankAccount[]>(`${environment.backendHost}/accounts`);
  }

  getAccount(id: string): Observable<BankAccount> {
    return this.http.get<BankAccount>(`${environment.backendHost}/accounts/${id}`);
  }

  getCustomerAccounts(customerId: number): Observable<BankAccount[]> {
    return this.http.get<BankAccount[]>(`${environment.backendHost}/customers/${customerId}/accounts`);
  }

  getAccountHistory(accountId: string, page: number, size: number): Observable<AccountHistory> {
    return this.http.get<AccountHistory>(
      `${environment.backendHost}/accounts/${accountId}/pageOperations?page=${page}&size=${size}`
    );
  }

  debit(accountId: string, amount: number, description: string): Observable<any> {
    return this.http.post(`${environment.backendHost}/accounts/debit`, { accountId, amount, description });
  }

  credit(accountId: string, amount: number, description: string): Observable<any> {
    return this.http.post(`${environment.backendHost}/accounts/credit`, { accountId, amount, description });
  }

  transfer(accountSource: string, accountDestination: string, amount: number, description: string): Observable<any> {
    return this.http.post(`${environment.backendHost}/accounts/transfer`, {
      accountSource, accountDestination, amount, description
    });
  }

  createCurrentAccount(initialBalance: number, overDraft: number, customerId: number): Observable<BankAccount> {
    return this.http.post<BankAccount>(
      `${environment.backendHost}/accounts/current?initialBalance=${initialBalance}&overDraft=${overDraft}&customerId=${customerId}`,
      {}
    );
  }

  createSavingAccount(initialBalance: number, interestRate: number, customerId: number): Observable<BankAccount> {
    return this.http.post<BankAccount>(
      `${environment.backendHost}/accounts/saving?initialBalance=${initialBalance}&interestRate=${interestRate}&customerId=${customerId}`,
      {}
    );
  }
}
