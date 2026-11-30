import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, MatCardModule],
  template: `
<h2>Dashboard</h2>
<div style="display:grid;grid-template-columns:repeat(3,1fr);gap:16px">
  <mat-card><mat-card-title>Customers</mat-card-title><mat-card-content><h1>{{ customers }}</h1></mat-card-content></mat-card>
  <mat-card><mat-card-title>Products</mat-card-title><mat-card-content><h1>{{ products }}</h1></mat-card-content></mat-card>
  <mat-card><mat-card-title>Orders</mat-card-title><mat-card-content><h1>{{ orders }}</h1></mat-card-content></mat-card>
</div>`
})
export class DashboardComponent implements OnInit {
  customers = 0; products = 0; orders = 0;
  constructor(private api: ApiService) {}
  ngOnInit() {
    this.api.listCustomers().subscribe(v => this.customers = v.length);
    this.api.listProducts().subscribe(v => this.products = v.length);
    this.api.listOrders().subscribe(v => this.orders = v.length);
  }
}
