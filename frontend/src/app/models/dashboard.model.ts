export interface DashboardStats {
  totalCustomers: number;
  totalAccounts: number;
  totalOperations: number;
  totalBalance: number;
  totalCurrentAccounts: number;
  totalSavingAccounts: number;
  balanceByAccountType: { [key: string]: number };
  recentOperations: any[];
  operationsByType: { [key: string]: number };
}
