import { Routes } from '@angular/router';
import { AuthGuard, RoleGuard } from './core/auth.guard'; // <--- Capital A and R
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { CustomersComponent } from './pages/customers/customers.component';
import { ProductsComponent } from './pages/products/products.component';
import { CategoriesComponent } from './pages/categories/categories.component';
import { OrdersComponent } from './pages/orders/orders.component';
import { OrderCreateComponent } from './pages/orders/order-create.component';
import { OrderDetailComponent } from './pages/orders/order-detail.component';
import { AnalyticsComponent } from './pages/analytics/analytics.component';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },
  { path: 'customers', component: CustomersComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'CUSTOMER', 'ORDER_MANAGER'] } },
  { path: 'products', component: ProductsComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'INVENTORY_MANAGER'] } },
  { path: 'categories', component: CategoriesComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'INVENTORY_MANAGER'] } },
  { path: 'orders', component: OrdersComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'ORDER_MANAGER', 'CUSTOMER'] } },
  { path: 'orders/new', component: OrderCreateComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'ORDER_MANAGER', 'CUSTOMER'] } },
  { path: 'orders/:id', component: OrderDetailComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'ORDER_MANAGER', 'CUSTOMER'] } },
  { path: 'analytics', component: AnalyticsComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'ORDER_MANAGER'] } },
  { path: '**', redirectTo: 'dashboard' }
];
