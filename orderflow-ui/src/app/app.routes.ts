import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/auth.guard';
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
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'customers', component: CustomersComponent, canActivate: [authGuard, roleGuard(['ADMIN','CUSTOMER','ORDER_MANAGER'])] },
  { path: 'products', component: ProductsComponent, canActivate: [authGuard, roleGuard(['ADMIN','INVENTORY_MANAGER'])] },
  { path: 'categories', component: CategoriesComponent, canActivate: [authGuard, roleGuard(['ADMIN','INVENTORY_MANAGER'])] },
  { path: 'orders', component: OrdersComponent, canActivate: [authGuard, roleGuard(['ADMIN','ORDER_MANAGER','CUSTOMER'])] },
  { path: 'orders/new', component: OrderCreateComponent, canActivate: [authGuard, roleGuard(['ADMIN','ORDER_MANAGER','CUSTOMER'])] },
  { path: 'orders/:id', component: OrderDetailComponent, canActivate: [authGuard, roleGuard(['ADMIN','ORDER_MANAGER','CUSTOMER'])] },
  { path: 'analytics', component: AnalyticsComponent, canActivate: [authGuard, roleGuard(['ADMIN','ORDER_MANAGER'])] },
  { path: '**', redirectTo: 'dashboard' }
];
