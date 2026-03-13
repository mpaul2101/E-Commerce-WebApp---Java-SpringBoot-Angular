import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ProductService } from '../../services/product.service';
import { OrderService } from '../../services/order.service';
import { Product } from '../../models/product.model';
import { Order } from '../../models/order.model';

@Component({
  selector: 'app-report',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="container">
      <h2>Inventory & Orders Report</h2>

      <div class="stats-row">
        <div class="stat-card">
          <div class="stat-value">{{ products.length }}</div>
          <div class="stat-label">Products</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ orders.length }}</div>
          <div class="stat-label">Orders</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ getTotalStock() }}</div>
          <div class="stat-label">Total Stock</div>
        </div>
        <div class="stat-card accent">
          <div class="stat-value">{{ getTotalRevenue() | number:'1.2-2' }}</div>
          <div class="stat-label">Revenue (RON)</div>
        </div>
      </div>

      <h3>Current Stock</h3>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>Product</th>
              <th>Category</th>
              <th>Price (RON)</th>
              <th>Stock</th>
              <th>Stock Value (RON)</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let p of products" [class.low-stock]="p.stoc <= 5 && p.stoc > 0" [class.no-stock]="p.stoc === 0">
              <td class="bold">{{ p.nume }}</td>
              <td><span class="badge category">{{ p.numeCategorie }}</span></td>
              <td class="right">{{ p.pret | number:'1.2-2' }}</td>
              <td class="center" [class.danger-text]="p.stoc === 0" [class.warning-text]="p.stoc <= 5 && p.stoc > 0">{{ p.stoc }}</td>
              <td class="right">{{ p.pret * p.stoc | number:'1.2-2' }}</td>
            </tr>
          </tbody>
          <tfoot>
            <tr>
              <td colspan="4" class="right bold">Total inventory value:</td>
              <td class="right bold total">{{ getInventoryValue() | number:'1.2-2' }} RON</td>
            </tr>
          </tfoot>
        </table>
      </div>

      <h3>Recent Orders</h3>
      <div *ngIf="orders.length === 0" class="empty-state">No orders yet.</div>
      <div class="table-wrapper" *ngIf="orders.length > 0">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Client</th>
              <th>Date</th>
              <th>Products</th>
              <th>Total (RON)</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let order of orders">
              <td><span class="badge order-id">#{{ order.id }}</span></td>
              <td class="bold">{{ order.numeClient }}</td>
              <td>{{ order.dataComanda | date:'dd.MM.yyyy HH:mm' }}</td>
              <td>{{ order.items.length }} item{{ order.items.length === 1 ? '' : 's' }}</td>
              <td class="right bold">{{ getOrderTotal(order) | number:'1.2-2' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .container { max-width: 960px; margin: 2rem auto; padding: 0 1rem; }
    h2 { color: #fff; margin-bottom: 1.5rem; font-size: 1.75rem; }
    h3 { color: #b3b3b3; margin: 2rem 0 1rem; border-bottom: 1px solid #282828; padding-bottom: 0.5rem; }
    .stats-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 1rem; margin-bottom: 2rem; }
    .stat-card { background: #181818; border-radius: 8px; padding: 1.5rem; text-align: center; border: 1px solid #282828; transition: background 0.2s; }
    .stat-card:hover { background: #282828; }
    .stat-card.accent .stat-value { color: #1DB954; }
    .stat-value { font-size: 2rem; font-weight: 700; color: #fff; }
    .stat-label { font-size: 0.9rem; color: #b3b3b3; margin-top: 0.25rem; text-transform: uppercase; letter-spacing: 0.5px; font-size: 0.75rem; }
    .table-wrapper { overflow-x: auto; }
    .data-table { width: 100%; border-collapse: collapse; background: #181818; border-radius: 8px; overflow: hidden; }
    .data-table th { background: #282828; color: #b3b3b3; padding: 0.75rem 1rem; text-align: left; font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.5px; }
    .data-table td { padding: 0.75rem 1rem; border-bottom: 1px solid #282828; color: #e1e1e1; }
    .data-table tbody tr:hover { background: #282828; }
    .data-table tfoot td { border-top: 1px solid #535353; }
    .right { text-align: right; }
    .center { text-align: center; }
    .bold { font-weight: 700; color: #fff; }
    .total { color: #1DB954; font-size: 1.05rem; }
    .badge { padding: 0.2rem 0.5rem; border-radius: 4px; font-size: 0.8rem; font-weight: 600; }
    .badge.category { background: rgba(29,185,84,0.15); color: #1DB954; }
    .badge.order-id { background: #1DB954; color: #000; }
    .danger-text { color: #ef5350; font-weight: 700; }
    .warning-text { color: #ffa726; font-weight: 700; }
    .low-stock { background: rgba(255,167,38,0.05); }
    .no-stock { background: rgba(239,83,80,0.05); opacity: 0.6; }
    .empty-state { text-align: center; padding: 2rem; color: #b3b3b3; }
  `]
})
export class ReportComponent implements OnInit {
  products: Product[] = [];
  orders: Order[] = [];

  constructor(
    private productService: ProductService,
    private orderService: OrderService
  ) {}

  ngOnInit(): void {
    this.productService.getAllProducts().subscribe({
      next: (data) => this.products = data,
      error: (err) => console.error('Error:', err)
    });
    this.orderService.getAllOrders().subscribe({
      next: (data) => this.orders = data,
      error: (err) => console.error('Error:', err)
    });
  }

  getTotalStock(): number {
    return this.products.reduce((sum, p) => sum + p.stoc, 0);
  }

  getInventoryValue(): number {
    return this.products.reduce((sum, p) => sum + p.pret * p.stoc, 0);
  }

  getTotalRevenue(): number {
    return this.orders.reduce((sum, o) =>
      sum + o.items.reduce((s, item) => s + item.cantitate * item.pretUnitar, 0), 0);
  }

  getOrderTotal(order: Order): number {
    return order.items.reduce((sum, item) => sum + item.cantitate * item.pretUnitar, 0);
  }
}
