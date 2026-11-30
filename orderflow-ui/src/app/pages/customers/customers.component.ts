import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatTableModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
<h2>Customers</h2>
<mat-card style="margin-bottom:24px">
  <mat-card-content>
    <form [formGroup]="form" (ngSubmit)="submit()" style="display:flex;gap:12px;flex-wrap:wrap">
      <mat-form-field><mat-label>Name</mat-label><input matInput formControlName="name"></mat-form-field>
      <mat-form-field><mat-label>Address</mat-label><input matInput formControlName="address"></mat-form-field>
      <mat-form-field><mat-label>Email</mat-label><input matInput formControlName="email"></mat-form-field>
      <mat-form-field><mat-label>Phone</mat-label><input matInput formControlName="phone"></mat-form-field>
      <button mat-raised-button color="primary" [disabled]="form.invalid">Add</button>
    </form>
  </mat-card-content>
</mat-card>
<table mat-table [dataSource]="customers" style="width:100%">
  <ng-container matColumnDef="name"><th mat-header-cell *matHeaderCellDef>Name</th><td mat-cell *matCellDef="let c">{{c.name}}</td></ng-container>
  <ng-container matColumnDef="email"><th mat-header-cell *matHeaderCellDef>Email</th><td mat-cell *matCellDef="let c">{{c.email}}</td></ng-container>
  <ng-container matColumnDef="phone"><th mat-header-cell *matHeaderCellDef>Phone</th><td mat-cell *matCellDef="let c">{{c.phone}}</td></ng-container>
  <ng-container matColumnDef="actions"><th mat-header-cell *matHeaderCellDef></th>
    <td mat-cell *matCellDef="let c"><button mat-button color="warn" (click)="del(c.id)">Delete</button></td>
  </ng-container>
  <tr mat-header-row *matHeaderRowDef="cols"></tr>
  <tr mat-row *matRowDef="let row; columns: cols"></tr>
</table>`
})
export class CustomersComponent implements OnInit {
  cols = ['name','email','phone','actions']; customers: any[] = []; form;
  constructor(private api: ApiService, private fb: FormBuilder) {
    this.form = this.fb.group({ name: ['', Validators.required], address: ['', Validators.required], email: ['', Validators.required], phone: ['', Validators.required] });
  }
  ngOnInit() { this.load(); }
  load() { this.api.listCustomers().subscribe(v => this.customers = v); }
  submit() { if (this.form.invalid) return; this.api.createCustomer(this.form.value).subscribe(() => { this.form.reset(); this.load(); }); }
  del(id: string) { this.api.deleteCustomer(id).subscribe(() => this.load()); }
}
