import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../../services/product.service';
import { CategoryService } from '../../services/category.service';
import { Product } from '../../models/product.model';
import { Category } from '../../models/category.model';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="container">
      <h2>Products</h2>

      <div class="filters">
        <label for="categoryFilter">Filter by category:</label>
        <select id="categoryFilter" [(ngModel)]="selectedCategory" (change)="filterProducts()">
          <option value="all">All categories</option>
          <option *ngFor="let cat of categories" [value]="cat.nume">{{ cat.nume }}</option>
        </select>
      </div>

      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Product</th>
              <th>Category</th>
              <th>Price (RON)</th>
              <th>Stock</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let product of filteredProducts" [class.low-stock]="product.stoc <= 5 && product.stoc > 0" [class.no-stock]="product.stoc === 0">
              <td>{{ product.id }}</td>
              <td class="product-name">{{ product.nume }}</td>
              <td><span class="badge category">{{ product.numeCategorie }}</span></td>
              <td class="price">{{ product.pret | number:'1.2-2' }}</td>
              <td class="stock">{{ product.stoc }}</td>
              <td>
                <span class="badge" [class.in-stock]="product.stoc > 5" [class.low]="product.stoc <= 5 && product.stoc > 0" [class.out]="product.stoc === 0">
                  {{ product.stoc === 0 ? 'Out of stock' : product.stoc <= 5 ? 'Low stock' : 'Available' }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div *ngIf="filteredProducts.length === 0" class="empty-state">
        No products found.
      </div>
    </div>
  `,
  styles: [`
    .container { max-width: 960px; margin: 2rem auto; padding: 0 1rem; }
    h2 { color: #fff; margin-bottom: 1.5rem; font-size: 1.75rem; }
    .filters { margin-bottom: 1.5rem; display: flex; align-items: center; gap: 0.75rem; }
    .filters label { font-weight: 600; color: #b3b3b3; }
    .filters select { padding: 0.5rem 1rem; border-radius: 20px; border: 1px solid #535353; background: #282828; color: #e1e1e1; font-size: 0.95rem; }
    .filters select:focus { outline: none; border-color: #1DB954; }
    .table-wrapper { overflow-x: auto; }
    .data-table { width: 100%; border-collapse: collapse; background: #181818; border-radius: 8px; overflow: hidden; }
    .data-table th { background: #282828; color: #b3b3b3; padding: 0.75rem 1rem; text-align: left; font-weight: 600; font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.5px; }
    .data-table td { padding: 0.75rem 1rem; border-bottom: 1px solid #282828; color: #e1e1e1; }
    .data-table tbody tr:hover { background: #282828; }
    .product-name { font-weight: 600; color: #fff; }
    .price { font-family: monospace; font-size: 1rem; }
    .stock { font-weight: 600; text-align: center; }
    .badge { padding: 0.25rem 0.6rem; border-radius: 12px; font-size: 0.8rem; font-weight: 600; }
    .badge.category { background: rgba(29,185,84,0.15); color: #1DB954; }
    .badge.in-stock { background: rgba(29,185,84,0.15); color: #1DB954; }
    .badge.low { background: rgba(255,167,38,0.15); color: #ffa726; }
    .badge.out { background: rgba(239,83,80,0.15); color: #ef5350; }
    .low-stock { background: rgba(255,167,38,0.05); }
    .no-stock { background: rgba(239,83,80,0.05); opacity: 0.6; }
    .empty-state { text-align: center; padding: 3rem; color: #b3b3b3; font-size: 1.1rem; }
  `]
})
export class ProductListComponent implements OnInit {
  products: Product[] = [];
  filteredProducts: Product[] = [];
  categories: Category[] = [];
  selectedCategory = 'all';

  constructor(
    private productService: ProductService,
    private categoryService: CategoryService
  ) {}

  ngOnInit(): void {
    this.loadProducts();
    this.loadCategories();
  }

  loadProducts(): void {
    this.productService.getAllProducts().subscribe({
      next: (data) => {
        this.products = data;
        this.filteredProducts = data;
      },
      error: (err) => console.error('Error loading products:', err)
    });
  }

  loadCategories(): void {
    this.categoryService.getAllCategories().subscribe({
      next: (data) => this.categories = data,
      error: (err) => console.error('Error loading categories:', err)
    });
  }

  filterProducts(): void {
    if (this.selectedCategory === 'all') {
      this.filteredProducts = this.products;
    } else {
      this.filteredProducts = this.products.filter(p => p.numeCategorie === this.selectedCategory);
    }
  }
}
