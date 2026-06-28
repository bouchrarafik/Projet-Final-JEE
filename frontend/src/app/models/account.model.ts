export interface BankAccount {
  id: string;
  balance: number;
  createdAt: Date;
  status: string;
  customerDTO: CustomerInfo;
  type: string;
  overDraft?: number;
  interestRate?: number;
}

export interface CustomerInfo {
  id: number;
  name: string;
  email: string;
}

export interface AccountOperation {
  id: number;
  operationDate: Date;
  amount: number;
  type: string;
  description: string;
}

export interface AccountHistory {
  accountId: string;
  balance: number;
  currentPage: number;
  totalPages: number;
  pageSize: number;
  accountOperationDTOS: AccountOperation[];
}
