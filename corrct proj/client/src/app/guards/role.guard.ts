import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, Router } from '@angular/router';

@Injectable({ providedIn: 'root' })
export class RoleGuard implements CanActivate {
  constructor(private router: Router) {}
  canActivate(route: ActivatedRouteSnapshot): boolean {
    const need: string[] = route.data['roles'] || [];
    const have: string[] = JSON.parse(localStorage.getItem('roles') || '[]');
    const haveSet = new Set(have.map(r => r.toUpperCase()));
    const ok = need.length === 0 || need.some(n => haveSet.has(n.toUpperCase()));
    if (!ok) this.router.navigate(['/employees']); // fallback
    return ok;
  }
}
