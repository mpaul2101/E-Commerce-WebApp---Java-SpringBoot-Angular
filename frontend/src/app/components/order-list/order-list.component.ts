import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { OrderService } from '../../services/order.service';
import { Order } from '../../models/order.model';

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="container">
      <h2>Orders</h2>

      <div *ngIf="successOrderId" class="alert alert-success">
        Order #{{ successOrderId }} was placed successfully!
      </div>

      <div *ngIf="orders.length === 0 && !loading" class="empty-state">
        No orders yet. <a routerLink="/order">Place your first order</a>
      </div>

      <div *ngIf="loading" class="loading">Loading orders...</div>

      <div *ngFor="let order of orders" class="order-card">
        <div class="order-header">
          <div>
            <span class="order-id">#{{ order.id }}</span>
            <span class="client-name">{{ order.numeClient }}</span>
          </div>
          <div class="order-date">{{ order.dataComanda | date:'dd.MM.yyyy HH:mm' }}</div>
        </div>
        <table class="order-items">
          <thead>
            <tr>
              <th>Product</th>
              <th>Quantity</th>
              <th>Unit Price</th>
              <th>Subtotal</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let item of order.items">
              <td>{{ item.productName }}</td>
              <td class="center">{{ item.cantitate }}</td>
              <td class="right">{{ item.pretUnitar | number:'1.2-2' }} RON</td>
              <td class="right bold">{{ item.cantitate * item.pretUnitar | number:'1.2-2' }} RON</td>
            </tr>
          </tbody>
          <tfoot>
            <tr>
              <td colspan="3" class="right bold">Order total:</td>
              <td class="right bold total">{{ getOrderTotal(order) | number:'1.2-2' }} RON</td>
            </tr>
          </tfoot>
        </table>
        <div class="order-actions">
          <button class="btn btn-delete" (click)="deleteOrder(order.id)">Delete</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .container { max-width: 860px; margin: 2rem auto; padding: 0 1rem; }
    h2 { color: #fff; margin-bottom: 1.5rem; font-size: 1.75rem; }
    .alert { padding: 1rem; border-radius: 8px; margin-bottom: 1.5rem; font-weight: 500; }
    .alert-success { background: rgba(29,185,84,0.15); color: #1DB954; border: 1px solid rgba(29,185,84,0.3); }
    .order-card { background: #181818; border-radius: 8px; margin-bottom: 1.5rem; overflow: hidden; border: 1px solid #282828; }
    .order-header { display: flex; justify-content: space-between; align-items: center; background: #282828; padding: 1rem 1.25rem; }
    .order-id { background: #1DB954; color: #000; padding: 0.2rem 0.6rem; border-radius: 4px; font-weight: 700; font-size: 0.9rem; margin-right: 0.75rem; }
    .client-name { font-weight: 600; font-size: 1.05rem; color: #fff; }
    .order-date { color: #b3b3b3; font-size: 0.9rem; }
    .order-items { width: 100%; border-collapse: collapse; }
    .order-items th { background: #181818; padding: 0.6rem 1rem; text-align: left; font-weight: 600; font-size: 0.8rem; color: #b3b3b3; text-transform: uppercase; letter-spacing: 0.5px; border-bottom: 1px solid #282828; }
    .order-items td { padding: 0.6rem 1rem; border-bottom: 1px solid #282828; color: #e1e1e1; }
    .order-items tfoot td { border-top: 1px solid #535353; padding: 0.75rem 1rem; }
    .center { text-align: center; }
    .right { text-align: right; }
    .bold { font-weight: 700; }
    .total { color: #1DB954; font-size: 1.05rem; }
    .order-actions { padding: 0.75rem 1.25rem; text-align: right; border-top: 1px solid #282828; }
    .btn-delete { background: transparent; color: #ef5350; border: 1px solid #ef5350; padding: 0.4rem 0.8rem; border-radius: 20px; cursor: pointer; font-weight: 600; font-size: 0.85rem; transition: all 0.2s; }
    .btn-delete:hover { background: rgba(239,83,80,0.15); }
    .empty-state { text-align: center; padding: 3rem; color: #b3b3b3; font-size: 1.1rem; }
    .empty-state a { color: #1DB954; }
    .loading { text-align: center; padding: 3rem; color: #b3b3b3; }
  `]
})
export class OrderListComponent implements OnInit {
  orders: Order[] = [];
  loading = true;
  successOrderId: number | null = null;

  constructor(
    private orderService: OrderService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      if (params['success']) {
        this.successOrderId = +params['success'];
      }
    });
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading = true;
    this.orderService.getAllOrders().subscribe({
      next: (data) => {
        this.orders = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading orders:', err);
        this.loading = false;
      }
    });
  }

  getOrderTotal(order: Order): number {
    return order.items.reduce((sum, item) => sum + item.cantitate * item.pretUnitar, 0);
  }

  deleteOrder(id: number): void {
    if (confirm('Are you sure you want to delete order #' + id + '?')) {
      this.orderService.deleteOrder(id).subscribe({
        next: () => this.loadOrders(),
        error: (err) => console.error('Error deleting order:', err)
      });
    }
  }
}
