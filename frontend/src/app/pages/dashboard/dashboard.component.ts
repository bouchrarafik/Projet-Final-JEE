import { Component, OnInit } from '@angular/core';
import { DashboardService } from '../../services/dashboard.service';
import { DashboardStats } from '../../models/dashboard.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  stats: DashboardStats | null = null;
  loading = true;
  error = '';

  pieChartLabels: string[] = ['Compte Courant', 'Compte Épargne'];
  pieChartData: any = { datasets: [{ data: [0, 0], backgroundColor: ['#2a5298', '#28a745'] }], labels: [] };
  pieChartType: any = 'pie';

  barChartLabels: string[] = ['CREDIT', 'DEBIT'];
  barChartData: any = { datasets: [{ data: [0, 0], backgroundColor: ['#28a745', '#dc3545'], label: 'Opérations' }], labels: ['CREDIT', 'DEBIT'] };
  barChartType: any = 'bar';

  constructor(private dashboardService: DashboardService) {}

  ngOnInit(): void {
    this.dashboardService.getStats().subscribe({
      next: (stats) => {
        this.stats = stats;
        this.loading = false;
        this.pieChartData = {
          datasets: [{
            data: [stats.totalCurrentAccounts, stats.totalSavingAccounts],
            backgroundColor: ['#2a5298', '#28a745']
          }],
          labels: ['Compte Courant', 'Compte Épargne']
        };
        this.barChartData = {
          datasets: [{
            data: [stats.operationsByType['CREDIT'] || 0, stats.operationsByType['DEBIT'] || 0],
            backgroundColor: ['#28a745', '#dc3545'],
            label: 'Opérations'
          }],
          labels: ['CREDIT', 'DEBIT']
        };
      },
      error: (err) => {
        this.error = 'Erreur de chargement des statistiques';
        this.loading = false;
      }
    });
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD' }).format(amount);
  }
}
