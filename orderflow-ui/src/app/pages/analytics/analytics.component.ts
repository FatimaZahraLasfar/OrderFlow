import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-analytics',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatTableModule],
  template: `
<h2>Real-time Analytics (5s windows)</h2>
<mat-card style="margin-bottom:16px"><mat-card-content>
  <div *ngIf="latest">
    <p><b>Latest window:</b> {{latest.windowStart | date:'mediumTime'}} → {{latest.windowEnd | date:'mediumTime'}}</p>
    <h3>Orders: {{latest.orderCount}} | Total Revenue: {{latest.totalAmount | currency}}</h3>
  </div>
  <div *ngIf="!latest">Waiting for Kafka data...</div>
</mat-card-content></mat-card>

<table mat-table [dataSource]="windows" style="width:100%">
  <ng-container matColumnDef="start"><th mat-header-cell *matHeaderCellDef>Window Start</th><td mat-cell *matCellDef="let w">{{w.windowStart | date:'mediumTime'}}</td></ng-container>
  <ng-container matColumnDef="end"><th mat-header-cell *matHeaderCellDef>Window End</th><td mat-cell *matCellDef="let w">{{w.windowEnd | date:'mediumTime'}}</td></ng-container>
  <ng-container matColumnDef="count"><th mat-header-cell *matHeaderCellDef>Orders</th><td mat-cell *matCellDef="let w">{{w.orderCount}}</td></ng-container>
  <ng-container matColumnDef="total"><th mat-header-cell *matHeaderCellDef>Total Amount</th><td mat-cell *matCellDef="let w">{{w.totalAmount | currency}}</td></ng-container>
  <tr mat-header-row *matHeaderRowDef="cols"></tr>
  <tr mat-row *matRowDef="let row; columns: cols"></tr>
</table>`
})
export class AnalyticsComponent implements OnInit, OnDestroy {
  cols = ['start','end','count','total']; windows: any[] = []; latest: any = null; interval: any;

  constructor(private api: ApiService) {}

  ngOnInit() {
    this.refresh();
    this.interval = setInterval(() => this.refresh(), 2000); // Poll every 2s
  }

  refresh() {
    this.api.analyticsWindows().subscribe(v => this.windows = v);
    this.api.analyticsLatest().subscribe({
      next: v => this.latest = v,
      error: () => this.latest = null
    });
  }

  ngOnDestroy() {
    if (this.interval) clearInterval(this.interval);
  }
}
