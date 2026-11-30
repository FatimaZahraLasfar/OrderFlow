import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatTableModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatSelectModule],
  template: `
<h2>Products</h2>
<mat-card style="margin-bottom:24px"><mat-card-content>
  <form [formGroup]="form" (ngSubmit)="submit()" style="display:flex;gap:12px;flex-wrap:wrap">
    <mat-form-field><mat-label>Name</mat-label><input matInput formControlName="name"></mat-form-field>
    <mat-form-field><mat-label>Price</mat-label><input matInput type="number" formControlName="price"></mat-form-field>
    <mat-form-field><mat-label>Stock</mat-label><input matInput type="number" formControlName="stockQuantity"></mat-form-field>
    <mat-form-field><mat-label>Category</mat-label>
      <mat-select formControlName="categoryId">
        <mat-option *ngFor="let c of categories" [value]="c.id">{{c.name}}</mat-option>
      </mat-select>
    </mat-form-field>
    <button mat-raised-button color="primary" [disabled]="form.invalid">Add</button>
  </form>
</mat-card-content></mat-card>
<table mat-table [dataSource]="products" style="width:100%">
  <ng-container matColumnDef="name"><th mat-header-cell *matHeaderCellDef>Name</th><td mat-cell *matCellDef="let p">{{p.name}}</td></ng-container>
  <ng-container matColumnDef="price"><th mat-header-cell *matHeaderCellDef>Price</th><td mat-cell *matCellDef="let p">{{p.price | currency}}</td></ng-container>
  <ng-container matColumnDef="stock"><th mat-header-cell *matHeaderCellDef>Stock</th><td mat-cell *matCellDef="let p">{{p.stockQuantity}}</td></ng-container>
  <ng-container matColumnDef="status"><th mat-header-cell *matHeaderCellDef>Status</th><td mat-cell *matCellDef="let p">{{p.status}}</td></ng-container>
  <tr mat-header-row *matHeaderRowDef="cols"></tr><tr mat-row *matRowDef="let row; columns: cols"></tr>
</table>`
})
export class ProductsComponent implements OnInit {
  cols = ['name','price','stock','status']; products: any[] = []; categories: any[] = []; form;
  constructor(private api: ApiService, private fb: FormBuilder) {
    this.form = this.fb.group({ name: ['', Validators.required], price: [0, Validators.required], stockQuantity: [0, Validators.required], categoryId: ['', Validators.required] });
  }
  ngOnInit() { this.load(); this.api.listCategories().subscribe(c => this.categories = c); }
  load() { this.api.listProducts().subscribe(v => this.products = v); }
  submit() { if (this.form.invalid) return; this.api.createProduct(this.form.value).subscribe(() => { this.form.reset(); this.load(); }); }
}
