import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';

import { LoginComponent } from './pages/login/login.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { CustomersComponent } from './pages/customers/customers.component';
import { NewCustomerComponent } from './pages/new-customer/new-customer.component';
import { EditCustomerComponent } from './pages/edit-customer/edit-customer.component';
import { CustomerAccountsComponent } from './pages/customer-accounts/customer-accounts.component';
import { AccountsComponent } from './pages/accounts/accounts.component';
import { AdminTemplateComponent } from './pages/admin-template/admin-template.component';
import { NotAuthorizedComponent } from './pages/not-authorized/not-authorized.component';
import { ChatbotComponent } from './shared/chatbot/chatbot.component';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'not-authorized', component: NotAuthorizedComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },
  { path: 'customers', component: CustomersComponent, canActivate: [AuthGuard] },
  { path: 'new-customer', component: NewCustomerComponent, canActivate: [AuthGuard], data: { role: 'ADMIN' } },
  { path: 'edit-customer/:id', component: EditCustomerComponent, canActivate: [AuthGuard], data: { role: 'ADMIN' } },
  { path: 'customer-accounts/:id', component: CustomerAccountsComponent, canActivate: [AuthGuard] },
  { path: 'accounts/:id', component: AccountsComponent, canActivate: [AuthGuard] },
  { path: 'admin', component: AdminTemplateComponent, canActivate: [AuthGuard], data: { role: 'ADMIN' } },
  { path: 'chatbot', component: ChatbotComponent, canActivate: [AuthGuard] },
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: '**', redirectTo: '/dashboard' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}
