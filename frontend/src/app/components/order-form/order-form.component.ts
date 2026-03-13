import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { OrderService } from '../../services/order.service';
import { Product } from '../../models/product.model';
import { OrderItemRequest, PlaceOrderRequest } from '../../models/order.model';

@Component({
  selector: 'app-order-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="container">
      <h2>Place New Order</h2>

      <div *ngIf="errorMessage" class="alert alert-error">
        {{ errorMessage }}
      </div>

      <form (ngSubmit)="submitOrder()" #orderForm="ngForm">
        <div class="form-group">
          <label for="numeClient">Client Name *</label>
          <input
            type="text"
            id="numeClient"
            [(ngModel)]="numeClient"
            name="numeClient"
            required
            minlength="2"
            maxlength="150"
            placeholder="Enter client name"
            class="form-control"
            #clientName="ngModel"
          />
          <div *ngIf="clientName.invalid && clientName.touched" class="error-text">
            Name must be at least 2 characters.
          </div>
        </div>

        <h3>Order Items</h3>

        <div *ngFor="let item of orderItems; let i = index" class="order-item">
          <div class="item-row">
            <div class="form-group flex-2">
              <label>Product</label>
              <select [(ngModel)]="item.productId" [name]="'product_' + i" required class="form-control">
                <option [ngValue]="0" disabled>-- Select product --</option>
                <option *ngFor="let product of availableProducts" [ngValue]="product.id">
                  {{ product.nume }} — {{ product.pret | number:'1.2-2' }} RON (stock: {{ product.stoc }})
                </option>
              </select>
            </div>
            <div class="form-group flex-1">
              <label>Quantity</label>
              <input
                type="number"
                [(ngModel)]="item.cantitate"
                [name]="'cantitate_' + i"
                required
                min="1"
                class="form-control"
                placeholder="1"
              />
            </div>
            <button type="button" class="btn btn-remove" (click)="removeItem(i)" *ngIf="orderItems.length > 1">
              X
            </button>
          </div>
        </div>

        <button type="button" class="btn btn-secondary" (click)="addItem()">
          + Add Product
        </button>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary" [disabled]="orderForm.invalid || isSubmitting">
            {{ isSubmitting ? 'Processing...' : 'Place Order' }}
          </button>
        </div>
      </form>
    </div>
  `,
  styles: [`
    .container { max-width: 720px; margin: 2rem auto; padding: 0 1rem; }
    h2 { color: #fff; margin-bottom: 1.5rem; font-size: 1.75rem; }
    h3 { color: #b3b3b3; margin: 1.5rem 0 1rem; border-bottom: 1px solid #282828; padding-bottom: 0.5rem; }
    .form-group { margin-bottom: 1rem; }
    .form-group label { display: block; font-weight: 600; margin-bottom: 0.35rem; color: #b3b3b3; font-size: 0.9rem; }
    .form-control { width: 100%; padding: 0.6rem 0.8rem; border: 1px solid #535353; border-radius: 6px; font-size: 0.95rem; box-sizing: border-box; background: #282828; color: #e1e1e1; }
    .form-control:focus { outline: none; border-color: #1DB954; box-shadow: 0 0 0 2px rgba(29,185,84,0.2); }
    .error-text { color: #ef5350; font-size: 0.85rem; margin-top: 0.25rem; }
    .order-item { background: #181818; border-radius: 8px; padding: 1rem; margin-bottom: 0.75rem; border: 1px solid #282828; }
    .item-row { display: flex; gap: 1rem; align-items: flex-end; }
    .flex-2 { flex: 2; }
    .flex-1 { flex: 1; }
    .btn { padding: 0.6rem 1.2rem; border: none; border-radius: 20px; cursor: pointer; font-size: 0.95rem; font-weight: 600; transition: all 0.2s; }
    .btn-primary { background: #1DB954; color: #000; }
    .btn-primary:hover:not(:disabled) { background: #1ed760; transform: scale(1.02); }
    .btn-primary:disabled { opacity: 0.4; cursor: not-allowed; }
    .btn-secondary { background: transparent; color: #b3b3b3; border: 1px solid #535353; margin-top: 0.5rem; }
    .btn-secondary:hover { color: #fff; border-color: #fff; }
    .btn-remove { background: transparent; color: #ef5350; border: 1px solid #ef5350; padding: 0.6rem 0.8rem; margin-bottom: 1rem; border-radius: 20px; }
    .btn-remove:hover { background: rgba(239,83,80,0.15); }
    .form-actions { margin-top: 2rem; text-align: right; }
    .alert { padding: 1rem; border-radius: 8px; margin-bottom: 1rem; font-weight: 500; }
    .alert-error { background: rgba(239,83,80,0.15); color: #ef5350; border: 1px solid rgba(239,83,80,0.3); }
  `]
})
export class OrderFormComponent implements OnInit {
  numeClient = '';
  orderItems: OrderItemRequest[] = [{ productId: 0, cantitate: 1 }];
  availableProducts: Product[] = [];
  isSubmitting = false;
  errorMessage = '';

  constructor(
    private productService: ProductService,
    private orderService: OrderService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.productService.getAllProducts().subscribe({
      next: (data) => this.availableProducts = data.filter(p => p.stoc > 0),
      error: (err) => console.error('Error loading products:', err)
    });
  }

  addItem(): void {
    this.orderItems.push({ productId: 0, cantitate: 1 });
  }

  removeItem(index: number): void {
    this.orderItems.splice(index, 1);
  }

  submitOrder(): void {
    this.errorMessage = '';
    this.isSubmitting = true;

    const order: PlaceOrderRequest = {
      numeClient: this.numeClient,
      items: this.orderItems.filter(item => item.productId > 0 && item.cantitate > 0)
    };

    if (order.items.length === 0) {
      this.errorMessage = 'Select at least one product with a valid quantity.';
      this.isSubmitting = false;
      return;
    }

    this.orderService.placeOrder(order).subscribe({
      next: (savedOrder) => {
        this.router.navigate(['/orders'], {
          queryParams: { success: savedOrder.id }
        });
      },
      error: (err) => {
        this.isSubmitting = false;
        this.errorMessage = err.error?.message || 'An error occurred while placing the order.';
      }
    });
  }
}
