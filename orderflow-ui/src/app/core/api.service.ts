import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API = '/api';

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(private http: HttpClient) {}

  // Customers
  listCustomers(): Observable<any[]> { return this.http.get<any[]>(`${API}/customers`); }
  createCustomer(body: any) { return this.http.post<string>(`${API}/customers`, body); }
  deleteCustomer(id: string) { return this.http.delete(`${API}/customers/${id}`); }

  // Categories
  listCategories(): Observable<any[]> { return this.http.get<any[]>(`${API}/categories`); }
  createCategory(body: any) { return this.http.post<string>(`${API}/categories`, body); }

  // Products
  listProducts(): Observable<any[]> { return this.http.get<any[]>(`${API}/products`); }
  createProduct(body: any) { return this.http.post<string>(`${API}/products`, body); }

  // Orders
  listOrders(): Observable<any[]> { return this.http.get<any[]>(`${API}/orders`); }
  getOrder(id: string): Observable<any> { return this.http.get(`${API}/orders/${id}`); }
  createOrder(body: any) { return this.http.post<string>(`${API}/orders`, body); }

  // Order State Machine
  activateOrder(id: string) { return this.http.post(`${API}/orders/${id}/activate`, {}); }
  cancelOrder(id: string) { return this.http.post(`${API}/orders/${id}/cancel`, {}); }
  prepareOrder(id: string) { return this.http.post(`${API}/orders/${id}/prepare`, {}); }
  shipOrder(id: string) { return this.http.post(`${API}/orders/${id}/ship`, {}); }
  deliverOrder(id: string) { return this.http.post(`${API}/orders/${id}/deliver`, {}); }

  // Analytics (These were the missing ones)
  analyticsWindows(): Observable<any[]> { return this.http.get<any[]>(`${API}/analytics/windows`); }
  analyticsLatest(): Observable<any> { return this.http.get(`${API}/analytics/latest`); }
}
