import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar">
      <div class="navbar-brand">
        <a routerLink="/" class="brand-link">Inventory Manager</a>
      </div>
      <ul class="navbar-nav">
        <li>
          <a routerLink="/products" routerLinkActive="active" class="nav-link">
            Products
          </a>
        </li>
        <li>
          <a routerLink="/order" routerLinkActive="active" class="nav-link">
            New Order
          </a>
        </li>
        <li>
          <a routerLink="/orders" routerLinkActive="active" class="nav-link">
            Orders
          </a>
        </li>
        <li>
          <a routerLink="/report" routerLinkActive="active" class="nav-link">
            Report
          </a>
        </li>
      </ul>
    </nav>
  `,
  styles: [`
    .navbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      background: #000000;
      padding: 0 2rem;
      height: 64px;
      border-bottom: 1px solid #282828;
    }
    .brand-link {
      color: #fff;
      text-decoration: none;
      font-size: 1.3rem;
      font-weight: 700;
      letter-spacing: 0.5px;
    }
    .brand-link:hover {
      color: #1DB954;
      text-decoration: none;
    }
    .navbar-nav {
      display: flex;
      list-style: none;
      margin: 0;
      padding: 0;
      gap: 0.25rem;
    }
    .nav-link {
      color: #b3b3b3;
      text-decoration: none;
      padding: 0.5rem 1rem;
      border-radius: 20px;
      transition: all 0.2s;
      font-weight: 600;
      font-size: 0.9rem;
    }
    .nav-link:hover {
      color: #fff;
      text-decoration: none;
    }
    .nav-link.active {
      color: #000;
      background: #1DB954;
    }
  `]
})
export class NavbarComponent {}
