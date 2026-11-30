import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, FormArray } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { Router } from '@angular/router';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-order-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatSelectModule, MatDatepickerModule, MatNativeDateModule],
  template: `
    <h2>Create Order</h2>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <mat-card style="margin-bottom:16px"><mat-card-content>
        <div style="display:flex;gap:16px;flex-wrap:wrap">
          <mat-form-field><mat-label>Customer</mat-label>
            <mat-select formControlName="customerId">
              <mat-option *ngFor="let c of customers" [value]="c.id">{{c.name}}</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field><mat-label>Order Date</mat-label>
            <input matInput [matDatepicker]="od" formControlName="orderDate">
            <mat-datepicker-toggle matIconSuffix [for]="od"></mat-datepicker-toggle>
            <mat-datepicker #od></mat-datepicker>
          </mat-form-field>
          <mat-form-field><mat-label>Delivery Date</mat-label>
            <input matInput [matDatepicker]="dd" formControlName="deliveryDate">
            <mat-datepicker-toggle matIconSuffix [for]="dd"></mat-datepicker-toggle>
            <mat-datepicker #dd></mat-datepicker>
          </mat-form-field>
        </div>
        <mat-form-field style="width:100%"><mat-label>Delivery Address</mat-label><input matInput formControlName="deliveryAddress"></mat-form-field>
      </mat-card-content></mat-card>

      <mat-card><mat-card-title>Order Lines</mat-card-title><mat-card-content>
        <div formArrayName="lines">
          <div *ngFor="let line of lines.controls; let i=index" [formGroupName]="i" style="display:flex;gap:12px;align-items:center;margin-bottom:8px">
            <mat-form-field>
              <mat-label>Product</mat-label>
              <mat-select formControlName="productId" (selectionChange)="onProductSelect($event, i)">
                <mat-option *ngFor="let p of products" [value]="p.id">{{p.name}} ({{p.price | currency}})</mat-option>
              </mat-select>
            </mat-form-field>
            <mat-form-field style="width:100px"><mat-label>Qty</mat-label><input matInput type="number" formControlName="quantity"></mat-form-field>
            <mat-form-field style="width:120px"><mat-label>Unit Price</mat-label><input matInput type="number" formControlName="unitPrice"></mat-form-field>
            <mat-form-field style="width:120px"><mat-label>Discount</mat-label><input matInput type="number" formControlName="discount"></mat-form-field>
            <button mat-button color="warn" type="button" (click)="removeLine(i)">Remove</button>
          </div>
        </div>
        <button mat-button type="button" (click)="addLine()">+ Add line</button>
      </mat-card-content></mat-card>

      <div style="margin-top:16px">
        <button mat-raised-button color="primary" [disabled]="form.invalid">Create Order</button>
        <button mat-button type="button" routerLink="/orders">Cancel</button>
      </div>
    </form>`
})
export class OrderCreateComponent implements OnInit {
  customers: any[] = []; products: any[] = []; form;
  constructor(private api: ApiService, private fb: FormBuilder, private router: Router) {
    this.form = this.fb.group({
      customerId: ['', Validators.required], orderDate: [new Date(), Validators.required],
      deliveryDate: [null], deliveryAddress: ['', Validators.required], lines: this.fb.array([])
    });
    this.addLine();
  }
  get lines(): FormArray { return this.form.get('lines') as FormArray; }
  ngOnInit() { this.api.listCustomers().subscribe(v => this.customers = v); this.api.listProducts().subscribe(v => this.products = v); }

  addLine() { this.lines.push(this.fb.group({ productId: ['', Validators.required], quantity: [1, Validators.required], unitPrice: [0, Validators.required], discount: [0] })); }
  removeLine(i: number) { this.lines.removeAt(i); }

  onProductSelect(event: any, index: number) {
    const product = this.products.find(p => p.id === event.value);
    if (product) this.lines.at(index).patchValue({ unitPrice: product.price });
  }

  submit() {
    if (this.form.invalid) return;
    this.api.createOrder(this.form.value).subscribe(() => this.router.navigate(['/orders']));
  }
}
