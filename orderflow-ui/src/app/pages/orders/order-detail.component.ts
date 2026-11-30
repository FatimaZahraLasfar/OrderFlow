import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatButtonModule, MatTableModule],
  template: `
<div *ngIf="order">
  <div style="display:flex;align-items:center;gap:16px;margin-bottom:16px">
    <h2>Order {{order.id}}</h2><span style="flex: 1 1 auto;"></span>
    <button mat-button routerLink="/orders">Back to Orders</button>
  </div>

  <mat-card><mat-card-content>
    <p><b>Customer ID:</b> {{order.customerId}}</p>
    <p><b>Date:</b> {{order.orderDate}}</p>
    <p><b>Status:</b> <strong>{{order.status}}</strong></p>
    <p><b>Total:</b> {{order.totalAmount | currency}}</p>
    <p><b>Address:</b> {{order.deliveryAddress}}</p>

    <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:16px">
      <button mat-raised-button color="primary" *ngIf="order.status==='CREATED'" (click)="act('activate')">Activate</button>
      <button mat-raised-button color="warn" *ngIf="order.status!=='SHIPPED' && order.status!=='DELIVERED' && order.status!=='CANCELLED'" (click)="act('cancel')">Cancel</button>
      <button mat-raised-button color="accent" *ngIf="order.status==='ACTIVATED'" (click)="act('prepare')">Prepare</button>
      <button mat-raised-button color="accent" *ngIf="order.status==='PREPARING'" (click)="act('ship')">Ship</button>
      <button mat-raised-button color="primary" *ngIf="order.status==='SHIPPED'" (click)="act('deliver')">Deliver</button>
    </div>
  </mat-card-content></mat-card>

  <mat-card style="margin-top:16px"><mat-card-title>Lines</mat-card-title><mat-card-content>
    <table mat-table [dataSource]="order.lines" style="width:100%">
      <ng-container matColumnDef="product"><th mat-header-cell *matHeaderCellDef>Product ID</th><td mat-cell *matCellDef="let l">{{l.productId}}</td></ng-container>
      <ng-container matColumnDef="qty"><th mat-header-cell *matHeaderCellDef>Qty</th><td mat-cell *matCellDef="let l">{{l.quantity}}</td></ng-container>
      <ng-container matColumnDef="price"><th mat-header-cell *matHeaderCellDef>Unit Price</th><td mat-cell *matCellDef="let l">{{l.unitPrice | currency}}</td></ng-container>
      <ng-container matColumnDef="discount"><th mat-header-cell *matHeaderCellDef>Discount</th><td mat-cell *matCellDef="let l">{{l.discount | currency}}</td></ng-container>
      <tr mat-header-row *matHeaderRowDef="['product','qty','price','discount']"></tr>
      <tr mat-row *matRowDef="let row; columns: ['product','qty','price','discount']"></tr>
    </table>
  </mat-card-content></mat-card>
</div>`
})
export class OrderDetailComponent implements OnInit {
  order: any; id = '';
  constructor(private api: ApiService, private route: ActivatedRoute) {}

  ngOnInit() {
    this.id = this.route.snapshot.paramMap.get('id')!;
    this.load();
  }

  load() { this.api.getOrder(this.id).subscribe(o => this.order = o); }

  act(action: string) {
    const apiMethod = (this.api as any)[action + 'Order'];
    apiMethod.call(this.api, this.id).subscribe(() => {
      // Small timeout to allow CQRS projection to update the read database
      setTimeout(() => this.load(), 500);
    });
  }
}
