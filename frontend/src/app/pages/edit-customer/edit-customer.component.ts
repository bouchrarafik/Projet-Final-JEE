import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CustomerService } from '../../services/customer.service';

@Component({
  selector: 'app-edit-customer',
  templateUrl: './edit-customer.component.html',
  styleUrls: ['./edit-customer.component.css']
})
export class EditCustomerComponent implements OnInit {
  customerForm!: FormGroup;
  customerId!: number;
  loading = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private customerService: CustomerService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.customerId = +this.route.snapshot.params['id'];
    this.customerForm = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]]
    });
    this.customerService.getCustomer(this.customerId).subscribe({
      next: (c) => this.customerForm.patchValue({ name: c.name, email: c.email }),
      error: () => this.router.navigate(['/customers'])
    });
  }

  onSubmit(): void {
    if (this.customerForm.invalid) return;
    this.loading = true;
    const updated = { id: this.customerId, ...this.customerForm.value };
    this.customerService.updateCustomer(updated).subscribe({
      next: () => this.router.navigate(['/customers']),
      error: (err) => { this.errorMessage = 'Erreur: ' + err.message; this.loading = false; }
    });
  }
}
