import { Component } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { NgIf } from '@angular/common';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, NgIf],
  template: `
    <!-- Show topbar only after login -->
    <nav *ngIf="auth.isLoggedIn()" class="topbar">
      <div class="brand">
        <a routerLink="/" class="brand-link">EMS</a>
      </div>

      <div class="links">
        <a routerLink="/employees" routerLinkActive="active">Employees</a>
        <a routerLink="/departments" routerLinkActive="active">Departments</a>
      </div>

      <div class="right">
        <span class="user">{{ auth.getUsername() }}</span>
        <button class="btn-plain" (click)="auth.logout()">Logout</button>
      </div>
    </nav>

    <div class="container">
      <router-outlet></router-outlet>
    </div>
  `,
})
export class AppComponent {
  constructor(public auth: AuthService) {}
}



