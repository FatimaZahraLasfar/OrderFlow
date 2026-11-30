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
  selector: 'app-categories',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatTableModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
<h2>Categories</h2>
<mat-card style="margin-bottom:24px"><mat-card-content>
  <form [formGroup]="form" (ngSubmit)="submit()" style="display:flex;gap:12px;flex-wrap:wrap">
    <mat-form-field><mat-label>Name</mat-label><input matInput formControlName="name"></mat-form-field>
    <mat-form-field><mat-label>Description</mat-label><input matInput formControlName="description"></mat-form-field>
    <button mat-raised-button color="primary" [disabled]="form.invalid">Add</button>
  </form>
</mat-card-content></mat-card>
<table mat-table [dataSource]="categories" style="width:100%">
  <ng-container matColumnDef="name"><th mat-header-cell *matHeaderCellDef>Name</th><td mat-cell *matCellDef="let c">{{c.name}}</td></ng-container>
  <ng-container matColumnDef="description"><th mat-header-cell *matHeaderCellDef>Description</th><td mat-cell *matCellDef="let c">{{c.description}}</td></ng-container>
  <tr mat-header-row *matHeaderRowDef="cols"></tr><tr mat-row *matRowDef="let row; columns: cols"></tr>
</table>`
})
export class CategoriesComponent implements OnInit {
  cols = ['name','description']; categories: any[] = []; form;
  constructor(private api: ApiService, private fb: FormBuilder) {
    this.form = this.fb.group({ name: ['', Validators.required], description: ['', Validators.required] });
  }
  ngOnInit() { this.load(); }
  load() { this.api.listCategories().subscribe(v => this.categories = v); }
  submit() { if (this.form.invalid) return; this.api.createCategory(this.form.value).subscribe(() => { this.form.reset(); this.load(); }); }
}
