import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-orders',
  standalone: true,
  imports: [CommonModule, RouterLink, MatTableModule, MatButtonModule],
  template: `
<div style="display:flex;align-items:center;gap:16px;margin-bottom:16px">
  <h2>Orders</h2><span style="flex: 1 1 auto;"></span>
  <button mat-raised-button color="primary" routerLink="/orders/new">Create Order</button>
</div>
<table mat-table [dataSource]="orders" style="width:100%">
  <ng-container matColumnDef="id"><th mat-header-cell *matHeaderCellDef>ID</th><td mat-cell *matCellDef="let o"><a [routerLink]="['/orders', o.id]">{{o.id}}</a></td></ng-container>
  <ng-container matColumnDef="customer"><th mat-header-cell *matHeaderCellDef>Customer</th><td mat-cell *matCellDef="let o">{{o.customerId}}</td></ng-container>
  <ng-container matColumnDef="date"><th mat-header-cell *matHeaderCellDef>Date</th><td mat-cell *matCellDef="let o">{{o.orderDate}}</td></ng-container>
  <ng-container matColumnDef="status"><th mat-header-cell *matHeaderCellDef>Status</th><td mat-cell *matCellDef="let o">{{o.status}}</td></ng-container>
  <ng-container matColumnDef="total"><th mat-header-cell *matHeaderCellDef>Total</th><td mat-cell *matCellDef="let o">{{o.totalAmount | currency}}</td></ng-container>
  <tr mat-header-row *matHeaderRowDef="cols"></tr><tr mat-row *matRowDef="let row; columns: cols"></tr>
</table>`
})
export class OrdersComponent implements OnInit {
  cols = ['id','customer','date','status','total']; orders: any[] = [];
  constructor(private api: ApiService) {}
  ngOnInit() { this.api.listOrders().subscribe(v => this.orders = v); }
}
